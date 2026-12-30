package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.task.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.service.TaskService;
import com.heptanesia.gorealla.util.AppConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskServiceImpl.class);
    
    @Autowired
    private NodeTasksRepository nodeTasksRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private UserRepository userRepository;
    
	@Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    @Autowired
    private MentionedUsersRepository mentionedUsersRepository;
    
    @Override
    public NodeTaskDTO createTask(CreateTaskRequest request) {
        logger.info("Creating new task: {}", request.getTaskName());
        
        // Validate node exists
        TreeNodes node = projectNodesRepository.findById(request.getNodeId())
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getNodeId()));
        
        NodeTasks task = new NodeTasks();
        task.setNode(node);
        task.setTaskName(request.getTaskName());
        task.setTaskDescription(request.getTaskDescription());
        task.setTaskType(request.getTaskType());
        task.setPriority(request.getPriority() != null ? request.getPriority() : AppConstants.PRIORITY_MEDIUM);
        task.setStatus(AppConstants.STATUS_NOT_STARTED);
        task.setStartDate(request.getStartDate());
        task.setDueDate(request.getDueDate());
        task.setEstimatedHours(request.getEstimatedHours());
        task.setTaskOrder(request.getTaskOrder() != null ? request.getTaskOrder() : 0);
        task.setAssigneeType(request.getAssigneeType());
        task.setAssignedTo(request.getAssignedToId());
        // Handle assignment if provided
        // if (request.getAssignedToId() != null) {
        //    assignTaskToUser(task, request.getAssignedToId(), request.getAssigneeType());
        // }
        
        NodeTasks savedTask = nodeTasksRepository.save(task);
        
        // Process mentions if any in task description
        if (request.getTaskDescription() != null) {
            processMentions(savedTask, request.getTaskDescription());
        }
        
        return mapEntityToDto(savedTask);
    }
    
    @Override
    public NodeTaskDTO updateTask(String taskId, NodeTaskDTO taskDTO) {
        logger.info("Updating task: {}", taskId);
        
        NodeTasks task = getTaskEntityById(taskId);
        
        // Map DTO fields to entity
        mapDtoToEntity(taskDTO, task);
        
        logger.info("Updating task: {} with Percentage {}", taskId, taskDTO.getPercentageCompleted());
        // Handle assignee change
        if (taskDTO.getAssignedToId() != null &&
        	!taskDTO.getAssignedToId().equals(task.getAssignedTo() != null ? task.getAssignedTo() : null)) {
            // !taskDTO.getAssignedToId().equals(task.getAssignedTo() != null ? task.getAssignedTo().getRecCode() : null)) {
            assignTaskToUser(task, taskDTO.getAssignedToId(), taskDTO.getAssigneeType());
        }
        
        NodeTasks updatedTask = nodeTasksRepository.save(task);
        return mapEntityToDto(updatedTask);
    }
    
    @Override
    public NodeTaskDTO getTaskById(String taskId) {
        NodeTasks task = getTaskEntityById(taskId);
        return mapEntityToDto(task);
    }
    
    @Override
    public void deleteTask(String taskId) {
        logger.info("Deleting task: {}", taskId);
        
        NodeTasks task = getTaskEntityById(taskId);
        
        if (!canDeleteTask(taskId)) {
            throw new BusinessException("Cannot delete task - it may have dependencies or active mentions");
        }
        
        task.setActiveFlag(false);
        nodeTasksRepository.save(task);
    }
    
    @Override
    public List<NodeTaskDTO> getNodeTasks(String nodeId) {
        return nodeTasksRepository.findByNodeRecCodeAndActiveFlagOrderByTaskOrder(nodeId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<NodeTaskDTO> getUserTasks(String userId, Pageable pageable) {
        return nodeTasksRepository.findActiveTasksForUser(userId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeTaskDTO> getTasksByStatus(String status, Pageable pageable) {
        return nodeTasksRepository.findByStatusAndActiveFlag(status, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeTaskDTO> getTasksByPriority(String priority, Pageable pageable) {
        return nodeTasksRepository.findByPriorityAndActiveFlag(priority, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeTaskDTO> searchTasks(String searchTerm, Pageable pageable) {
        return nodeTasksRepository.searchTasks(searchTerm, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public void updateTaskStatus(String taskId, TaskStatusUpdateRequest request) {
        logger.info("Updating task {} status to {}", taskId, request.getStatus());
        
        NodeTasks task = getTaskEntityById(taskId);
        
        if (!canChangeTaskStatus(taskId, request.getStatus())) {
            throw new BusinessException("Cannot change task status to " + request.getStatus());
        }
        
        task.setStatus(request.getStatus());
        
        if (AppConstants.STATUS_COMPLETED.equals(request.getStatus())) {
            task.setCompletedDate(request.getCompletedDate() != null ? 
                    request.getCompletedDate() : LocalDate.now());
            if (request.getActualHours() != null) {
                task.setActualHours(request.getActualHours());
            }
        }
        
        nodeTasksRepository.save(task);
    }
    
    @Override
    public void assignTask(String taskId, TaskAssignmentRequest request) {
        logger.info("Assigning task {} to {}", taskId, request.getAssignedToId());
        
        NodeTasks task = getTaskEntityById(taskId);
        assignTaskToUser(task, request.getAssignedToId(), request.getAssigneeType());
        nodeTasksRepository.save(task);
    }
    
    @Override
    public void updateTaskProgress(String taskId, Integer progress) {
        if (progress < 0 || progress > 100) {
            throw new ValidationException("Progress must be between 0 and 100");
        }
        
        NodeTasks task = getTaskEntityById(taskId);
        
        // Update status based on progress
        if (progress == 0 && !AppConstants.STATUS_NOT_STARTED.equals(task.getStatus())) {
        	task.setPercentageCompleted(progress);
            task.setStatus(AppConstants.STATUS_NOT_STARTED);
        } else if (progress > 0 && progress < 100 && 
                   !AppConstants.STATUS_IN_PROGRESS.equals(task.getStatus())) {
        	task.setPercentageCompleted(progress);
            task.setStatus(AppConstants.STATUS_IN_PROGRESS);
        } else if (progress == 100 && !AppConstants.STATUS_COMPLETED.equals(task.getStatus())) {
        	task.setPercentageCompleted(progress);
            task.setStatus(AppConstants.STATUS_COMPLETED);
            task.setCompletedDate(LocalDate.now());
        }
        
        nodeTasksRepository.save(task);
    }
    
    @Override
    public List<NodeTaskDTO> getOverdueTasks() {
        return nodeTasksRepository.findOverdueTasks(LocalDate.now(), true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeTaskDTO> getTasksDueToday() {
        LocalDate today = LocalDate.now();
        return nodeTasksRepository.findTasksInDateRange(today, today, true)
                .stream()
                .filter(task -> today.equals(task.getDueDate()))
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeTaskDTO> getTasksDueInDays(int days) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);
        return nodeTasksRepository.findTasksInDateRange(startDate, endDate, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeTaskDTO> getTasksInDateRange(LocalDate startDate, LocalDate endDate) {
        return nodeTasksRepository.findTasksInDateRange(startDate, endDate, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getUserTaskSummary(String userId) {
        Map<String, Object> summary = new HashMap<>();
        
        // Get all user tasks
        List<NodeTasks> userTasks = nodeTasksRepository
                .findByAssignedToAndAssigneeTypeAndActiveFlag(userId, "User", true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        // Calculate statistics
        long totalTasks = userTasks.size();
        long completedTasks = userTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .count();
        long overdueTasks = userTasks.stream()
                .filter(NodeTasks::isOverdue)
                .count();
        long todayTasks = userTasks.stream()
                .filter(t -> LocalDate.now().equals(t.getDueDate()))
                .count();
        
        // Group by status
        Map<String, Long> statusCounts = userTasks.stream()
                .collect(Collectors.groupingBy(NodeTasks::getStatus, Collectors.counting()));
        
        // Group by priority
        Map<String, Long> priorityCounts = userTasks.stream()
                .collect(Collectors.groupingBy(NodeTasks::getPriority, Collectors.counting()));
        
        // Calculate completion rate
        BigDecimal completionRate = totalTasks > 0 ? 
                new BigDecimal(completedTasks).divide(new BigDecimal(totalTasks), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100)) : BigDecimal.ZERO;
        
        summary.put("totalTasks", totalTasks);
        summary.put("completedTasks", completedTasks);
        summary.put("overdueTasks", overdueTasks);
        summary.put("todayTasks", todayTasks);
        summary.put("completionRate", completionRate);
        summary.put("statusBreakdown", statusCounts);
        summary.put("priorityBreakdown", priorityCounts);
        
        return summary;
    }
    
    @Override
    public List<TaskSummaryDTO> getUpcomingTasksForUser(String userId, int days) {
        LocalDate endDate = LocalDate.now().plusDays(days);
        
        return nodeTasksRepository.findActiveTasksForUser(userId, true, 
                PageRequest.of(0, 50))
                .stream()
                .filter(task -> task.getDueDate() != null && 
                       !task.getDueDate().isAfter(endDate))
                .map(this::mapToSummaryDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Long> getTaskCountByStatus(String nodeId) {
        List<NodeTasks> nodeTasks = nodeTasksRepository
                .findByNodeRecCodeAndActiveFlagOrderByTaskOrder(nodeId, true);
        
        return nodeTasks.stream()
                .collect(Collectors.groupingBy(NodeTasks::getStatus, Collectors.counting()));
    }
    
    @Override
    public Map<String, Object> getTaskCompletionStats(String projectId) {
        // Get all nodes in the project
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        List<String> nodeIds = projectNodes.stream()
                .map(TreeNodes::getRecCode)
                .collect(Collectors.toList());
        
        // Get all tasks for these nodes
        List<NodeTasks> allTasks = new ArrayList<>();
        for (String nodeId : nodeIds) {
            allTasks.addAll(nodeTasksRepository
                    .findByNodeRecCodeAndActiveFlagOrderByTaskOrder(nodeId, true));
        }
        
        Map<String, Object> stats = new HashMap<>();
        
        // Overall completion
        long totalTasks = allTasks.size();
        long completedTasks = allTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .count();
        
        BigDecimal completionRate = totalTasks > 0 ? 
                new BigDecimal(completedTasks).divide(new BigDecimal(totalTasks), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100)) : BigDecimal.ZERO;
        
        // On-time completion
        long onTimeCompleted = allTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()) &&
                        t.getCompletedDate() != null && t.getDueDate() != null &&
                        !t.getCompletedDate().isAfter(t.getDueDate()))
                .count();
        
        BigDecimal onTimeRate = completedTasks > 0 ?
                new BigDecimal(onTimeCompleted).divide(new BigDecimal(completedTasks), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100)) : BigDecimal.ZERO;
        
        // Average completion time
        double avgCompletionDays = allTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()) &&
                        t.getStartDate() != null && t.getCompletedDate() != null)
                .mapToLong(t -> ChronoUnit.DAYS.between(t.getStartDate(), t.getCompletedDate()))
                .average()
                .orElse(0);
        
        stats.put("totalTasks", totalTasks);
        stats.put("completedTasks", completedTasks);
        stats.put("completionRate", completionRate);
        stats.put("onTimeCompletionRate", onTimeRate);
        stats.put("averageCompletionDays", avgCompletionDays);
        stats.put("overdueTasks", allTasks.stream().filter(NodeTasks::isOverdue).count());
        
        return stats;
    }
    
    @Override
    public boolean canDeleteTask(String taskId) {
        // Check if task has active mentions
        long mentionCount = mentionedUsersRepository.countByNodeTaskRecCodeAndActiveFlag(taskId, true);
        return mentionCount == 0;
    }
    
    @Override
    public boolean canChangeTaskStatus(String taskId, String newStatus) {
        NodeTasks task = getTaskEntityById(taskId);
        
        // Define valid status transitions
        String currentStatus = task.getStatus();
        
        // Can always cancel a task unless it's already completed
        if (AppConstants.STATUS_CANCELLED.equals(newStatus)) {
            return !AppConstants.STATUS_COMPLETED.equals(currentStatus);
        }
        
        // Can't change status of cancelled tasks
        if (AppConstants.STATUS_CANCELLED.equals(currentStatus)) {
            return false;
        }
        
        // Define valid transitions
        Map<String, List<String>> validTransitions = new HashMap<>();
        validTransitions.put(AppConstants.STATUS_NOT_STARTED, 
                Arrays.asList(AppConstants.STATUS_IN_PROGRESS, AppConstants.STATUS_CANCELLED, AppConstants.STATUS_COMPLETED));
        validTransitions.put(AppConstants.STATUS_IN_PROGRESS, 
                Arrays.asList(AppConstants.STATUS_COMPLETED, AppConstants.STATUS_ON_HOLD, 
                        AppConstants.STATUS_CANCELLED));
        validTransitions.put(AppConstants.STATUS_ON_HOLD, 
                Arrays.asList(AppConstants.STATUS_IN_PROGRESS, AppConstants.STATUS_CANCELLED, AppConstants.STATUS_COMPLETED));
        
        List<String> allowedStatuses = validTransitions.get(currentStatus);
        return allowedStatuses != null && allowedStatuses.contains(newStatus);
    }
    
    // Helper methods
    private NodeTasks getTaskEntityById(String taskId) {
        return nodeTasksRepository.findById(taskId)
                .filter(NodeTasks::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeTask", taskId));
    }
    
    private void assignTaskToUser(NodeTasks task, String assigneeId, String assigneeType) {
        if ("User".equals(assigneeType)) {
            // User user = userRepository.findById(assigneeId)
            //        .filter(User::getActiveFlag)
            //        .orElseThrow(() -> new ResourceNotFoundException("User", assigneeId));
            task.setAssignedTo(assigneeId);
            task.setAssigneeType("User");
        } else if ("Stakeholder".equals(assigneeType)) {
            // Handle stakeholder assignment
            // @SuppressWarnings("unused")
			// Stakeholders stakeholder = stakeholdersRepository.findById(assigneeId)
            //        .filter(Stakeholders::getActiveFlag)
            //        .orElseThrow(() -> new ResourceNotFoundException("Stakeholder", assigneeId));
            // For now, we'll store stakeholder ID in a different way
            // since assignedTo field expects User entity
            task.setAssignedTo(assigneeId);
            task.setAssigneeType("Stakeholder");
            // You might need to add a separate field for stakeholder assignment
        }
    }
    
    private void processMentions(NodeTasks task, String content) {
        // Extract @mentions from content
        List<String> mentionedUsernames = extractMentions(content);
        
        for (String username : mentionedUsernames) {
            User mentionedUser = userRepository.findByShortNameAndActiveFlag(username, true)
                    .orElse(null);
            
            if (mentionedUser != null) {
                MentionedUsers mention = new MentionedUsers();
                mention.setMentionType(AppConstants.MENTION_TYPE_TASK);
                mention.setNodeTask(task);
                mention.setMentionedUser(mentionedUser);
                mention.setMentionContext(content);
                mentionedUsersRepository.save(mention);
            }
        }
    }
    
    private List<String> extractMentions(String content) {
        List<String> mentions = new ArrayList<>();
        if (content == null) return mentions;
        
        // Simple regex to find @mentions
        String regex = "@([a-zA-Z0-9_]+)";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
        java.util.regex.Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            mentions.add(matcher.group(1));
        }
        
        return mentions;
    }
    
    private String getAssigneeName(String assignedToId, String assigneeType) {
        if ("User".equals(assigneeType)) {
            return userRepository.findById(assignedToId)
                .map(User::getFullName)
                .orElse(null);
        } else if ("Stakeholder".equals(assigneeType)) {
            return stakeholdersRepository.findById(assignedToId)
                .map(Stakeholders::getContactPersonName)
                .orElse(null);
        }
        return null;
    }
    
    private NodeTaskDTO mapEntityToDto(NodeTasks entity) {
        NodeTaskDTO dto = new NodeTaskDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setNodeId(entity.getNode().getRecCode());
        dto.setNodeName(entity.getNode().getNodeName());
        dto.setTaskName(entity.getTaskName());
        dto.setTaskDescription(entity.getTaskDescription());
        dto.setTaskType(entity.getTaskType());
        dto.setPriority(entity.getPriority());
        dto.setPercentageCompleted(entity.getPercentageCompleted());
        dto.setStatus(entity.getStatus());
        
        if (entity.getAssignedTo() != null) {
            dto.setAssignedToId(entity.getAssignedTo());
            String assigneeName = getAssigneeName(entity.getAssignedTo(), entity.getAssigneeType());
            dto.setAssignedToName(assigneeName);
        }
        dto.setAssigneeType(entity.getAssigneeType());
        
        dto.setStartDate(entity.getStartDate());
        dto.setDueDate(entity.getDueDate());
        dto.setCompletedDate(entity.getCompletedDate());
        dto.setEstimatedHours(entity.getEstimatedHours());
        dto.setActualHours(entity.getActualHours());
        dto.setTaskOrder(entity.getTaskOrder());
        dto.setIsOverdue(entity.isOverdue());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Get mentioned users
        List<String> mentionedUsers = mentionedUsersRepository
                .findByNodeTaskRecCodeAndActiveFlag(entity.getRecCode(), true)
                .stream()
                .map(m -> m.getMentionedUser().getShortName())
                .collect(Collectors.toList());
        dto.setMentionedUsers(mentionedUsers);
        
        return dto;
    }
    
    private TaskSummaryDTO mapToSummaryDto(NodeTasks entity) {
        TaskSummaryDTO dto = new TaskSummaryDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setTaskName(entity.getTaskName());
        dto.setPriority(entity.getPriority());
        dto.setPercenrageCompleted(entity.getPercentageCompleted());
        dto.setStatus(entity.getStatus());
        dto.setDueDate(entity.getDueDate());
        dto.setIsOverdue(entity.isOverdue());
        dto.setNodeName(entity.getNode().getNodeName());
        
        if (entity.getAssignedTo() != null) {
            // dto.setAssignedToName(entity.getAssignedTo().getShortName());
        }
        
        return dto;
    }
    
    private void mapDtoToEntity(NodeTaskDTO dto, NodeTasks entity) {
        if (dto.getTaskName() != null) entity.setTaskName(dto.getTaskName());
        if (dto.getTaskDescription() != null) entity.setTaskDescription(dto.getTaskDescription());
        if (dto.getTaskType() != null) entity.setTaskType(dto.getTaskType());
        if (dto.getPriority() != null) entity.setPriority(dto.getPriority());
        if (dto.getPercentageCompleted() != null) entity.setPercentageCompleted(dto.getPercentageCompleted());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
        if (dto.getStartDate() != null) entity.setStartDate(dto.getStartDate());
        if (dto.getDueDate() != null) entity.setDueDate(dto.getDueDate());
        if (dto.getCompletedDate() != null) entity.setCompletedDate(dto.getCompletedDate());
        if (dto.getEstimatedHours() != null) entity.setEstimatedHours(dto.getEstimatedHours());
        if (dto.getActualHours() != null) entity.setActualHours(dto.getActualHours());
        if (dto.getTaskOrder() != null) entity.setTaskOrder(dto.getTaskOrder());
    }
}