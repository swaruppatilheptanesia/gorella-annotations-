package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.dashboard.*;
import com.heptanesia.gorealla.dto.notification.NotificationDTO;
import com.heptanesia.gorealla.dto.notification.UpdateNotificationDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.service.DashboardService;
import com.heptanesia.gorealla.util.AppConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {
    
    private static final Logger logger = LoggerFactory.getLogger(DashboardServiceImpl.class);
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private NodeTasksRepository nodeTasksRepository;
    
    @Autowired
    private NodeNotesRepository nodeNotesRepository;
    
    @Autowired
    private NodeAssignmentsRepository nodeAssignmentsRepository;
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MentionedUsersRepository mentionedUsersRepository;
    
    @SuppressWarnings("unused")
	@Autowired
    private NodeGalleryRepository nodeGalleryRepository;
    
    @SuppressWarnings("unused")
	@Autowired
    private ChatsRepository chatsRepository;
    
    @Autowired
    private NodeDependenciesRepository nodeDependenciesRepository;
    
    // Project Dashboard
    @Override
    public ProjectDashboardDTO getProjectDashboard(String projectId) {
        logger.info("Generating dashboard for project: {}", projectId);
        
        // Validate project exists
        TreeNodes project = projectNodesRepository.findById(projectId)
                .filter(TreeNodes::getActiveFlag)
                .filter(TreeNodes::getIsRootNode)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
        
        ProjectDashboardDTO dashboard = new ProjectDashboardDTO();
        dashboard.setProjectId(projectId);
        dashboard.setProjectName(project.getNodeName());
        dashboard.setProjectType(project.getProjectType());
        
        // Set project manager name
        if (project.getProjectManager() != null) {
            dashboard.setProjectManagerName(project.getProjectManager().getShortName());
        }
        
        // Overall Progress
        dashboard.setOverallCompletionPercentage(project.getCompletionPercentage());
        dashboard.setOverallStatus(project.getStatus());
        dashboard.setStartDate(project.getStartDate());
        dashboard.setEndDate(project.getEndDate());
        
        // Calculate days remaining
        if (project.getEndDate() != null) {
            long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), project.getEndDate());
            dashboard.setDaysRemaining((int) daysRemaining);
            dashboard.setIsDelayed(daysRemaining < 0 && 
                    !AppConstants.STATUS_COMPLETED.equals(project.getStatus()));
        }
        
        // Financial Summary
        dashboard.setBudgetAmount(project.getBudgetAmount());
        dashboard.setActualCost(project.getActualCost());
        if (project.getBudgetAmount() != null && project.getActualCost() != null) {
            BigDecimal variance = project.getBudgetAmount().subtract(project.getActualCost());
            dashboard.setCostVariance(variance);
            
            if (project.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal variancePercentage = variance.divide(project.getBudgetAmount(), 
                        4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
                dashboard.setCostVariancePercentage(variancePercentage);
            }
        }
        
        // Node Statistics
        List<TreeNodes> allNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        dashboard.setTotalNodes(allNodes.size());
        dashboard.setCompletedNodes((int) allNodes.stream()
                .filter(n -> AppConstants.STATUS_COMPLETED.equals(n.getStatus()))
                .count());
        dashboard.setInProgressNodes((int) allNodes.stream()
                .filter(n -> AppConstants.STATUS_IN_PROGRESS.equals(n.getStatus()))
                .count());
        dashboard.setNotStartedNodes((int) allNodes.stream()
                .filter(n -> AppConstants.STATUS_NOT_STARTED.equals(n.getStatus()))
                .count());
        dashboard.setDelayedNodes((int) allNodes.stream()
                .filter(this::isNodeDelayed)
                .count());
        
        // Task Statistics
        List<NodeTasks> allTasks = getAllTasksForProject(projectId);
        dashboard.setTotalTasks(allTasks.size());
        dashboard.setCompletedTasks((int) allTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .count());
        dashboard.setOverdueTasks((int) allTasks.stream()
                .filter(this::isTaskOverdue)
                .count());
        dashboard.setUpcomingTasks((int) allTasks.stream()
                .filter(t -> isTaskUpcoming(t, 7))
                .count());
        
        // Recent Activities
        dashboard.setRecentActivities(getProjectActivities(projectId, 10));
        
        // Critical Path
        dashboard.setCriticalPath(getCriticalPath(projectId));
        
        // Risk Indicators
        dashboard.setRiskIndicators(getProjectRisks(projectId));
        
        return dashboard;
    }
    
    @Override
    public List<ProjectDashboardDTO> getMultiProjectDashboard(List<String> projectIds) {
        return projectIds.stream()
                .map(this::getProjectDashboard)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getProjectHealthMetrics(String projectId) {
        Map<String, Object> metrics = new HashMap<>();
        
        ProjectDashboardDTO dashboard = getProjectDashboard(projectId);
        
        // Health Score (0-100)
        int healthScore = calculateProjectHealthScore(dashboard);
        metrics.put("healthScore", healthScore);
        metrics.put("healthStatus", getHealthStatus(healthScore));
        
        // Schedule Health
        Map<String, Object> scheduleHealth = new HashMap<>();
        scheduleHealth.put("onSchedule", !dashboard.getIsDelayed());
        scheduleHealth.put("daysRemaining", dashboard.getDaysRemaining());
        scheduleHealth.put("delayedNodes", dashboard.getDelayedNodes());
        metrics.put("scheduleHealth", scheduleHealth);
        
        // Budget Health
        Map<String, Object> budgetHealth = new HashMap<>();
        budgetHealth.put("withinBudget", dashboard.getCostVariance() != null && 
                dashboard.getCostVariance().compareTo(BigDecimal.ZERO) >= 0);
        budgetHealth.put("costVariance", dashboard.getCostVariance());
        budgetHealth.put("costVariancePercentage", dashboard.getCostVariancePercentage());
        metrics.put("budgetHealth", budgetHealth);
        
        // Resource Health
        Map<String, Object> resourceHealth = new HashMap<>();
        resourceHealth.put("taskCompletionRate", calculateTaskCompletionRate(dashboard));
        resourceHealth.put("overdueTasks", dashboard.getOverdueTasks());
        metrics.put("resourceHealth", resourceHealth);
        
        return metrics;
    }
    
    @Override
    public List<CriticalNodeDTO> getCriticalPath(String projectId) {
        List<CriticalNodeDTO> criticalPath = new ArrayList<>();
        
        // Get nodes with high priority or blocking other nodes
        List<TreeNodes> criticalNodes = projectNodesRepository
                .findCriticalNodes(projectId, new BigDecimal("80"), true);
        
        for (TreeNodes node : criticalNodes) {
            CriticalNodeDTO critical = new CriticalNodeDTO();
            critical.setNodeId(node.getRecCode());
            critical.setNodeName(node.getNodeName());
            critical.setCompletionPercentage(node.getCompletionPercentage());
            critical.setPlannedEndDate(node.getEndDate());
            
            if (node.getEndDate() != null) {
                long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), node.getEndDate());
                critical.setDaysRemaining((int) daysRemaining);
                critical.setIsOnTrack(daysRemaining >= 0 || 
                        AppConstants.STATUS_COMPLETED.equals(node.getStatus()));
            }
            
            // Find blocking factors
            List<String> blockingFactors = findBlockingFactors(node);
            critical.setBlockingFactors(blockingFactors);
            
            criticalPath.add(critical);
        }
        
        return criticalPath;
    }
    
    @Override
    public List<RiskIndicatorDTO> getProjectRisks(String projectId) {
        List<RiskIndicatorDTO> risks = new ArrayList<>();
        
        ProjectDashboardDTO dashboard = getProjectDashboard(projectId);
        
        // Schedule Risk
        if (dashboard.getIsDelayed() || dashboard.getDelayedNodes() > 5) {
            RiskIndicatorDTO scheduleRisk = new RiskIndicatorDTO();
            scheduleRisk.setRiskType("SCHEDULE");
            scheduleRisk.setSeverity(dashboard.getDelayedNodes() > 10 ? "HIGH" : "MEDIUM");
            scheduleRisk.setDescription("Project has " + dashboard.getDelayedNodes() + 
                    " delayed nodes");
            scheduleRisk.setImpactScore(new BigDecimal(dashboard.getDelayedNodes() * 10));
            scheduleRisk.setRecommendedAction("Review and reallocate resources to delayed nodes");
            risks.add(scheduleRisk);
        }
        
        // Budget Risk
        if (dashboard.getCostVariance() != null && 
                dashboard.getCostVariance().compareTo(BigDecimal.ZERO) < 0) {
            RiskIndicatorDTO budgetRisk = new RiskIndicatorDTO();
            budgetRisk.setRiskType("BUDGET");
            budgetRisk.setSeverity(dashboard.getCostVariancePercentage()
                    .abs().compareTo(new BigDecimal("10")) > 0 ? "HIGH" : "MEDIUM");
            budgetRisk.setDescription("Project is over budget by " + 
                    dashboard.getCostVariancePercentage().abs() + "%");
            budgetRisk.setImpactScore(dashboard.getCostVariancePercentage().abs());
            budgetRisk.setRecommendedAction("Review cost centers and implement cost control measures");
            risks.add(budgetRisk);
        }
        
        // Resource Risk
        if (dashboard.getOverdueTasks() > 10) {
            RiskIndicatorDTO resourceRisk = new RiskIndicatorDTO();
            resourceRisk.setRiskType("RESOURCE");
            resourceRisk.setSeverity(dashboard.getOverdueTasks() > 20 ? "HIGH" : "MEDIUM");
            resourceRisk.setDescription(dashboard.getOverdueTasks() + " tasks are overdue");
            resourceRisk.setImpactScore(new BigDecimal(dashboard.getOverdueTasks() * 5));
            resourceRisk.setRecommendedAction("Review task assignments and resource allocation");
            risks.add(resourceRisk);
        }
        
        // Quality Risk - Check for high number of issues
        long issueCount = nodeNotesRepository.findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(
                projectId, true, PageRequest.of(0, 100))
                .stream()
                .filter(note -> "Issue".equals(note.getNoteType()))
                .count();
        
        if (issueCount > 15) {
            RiskIndicatorDTO qualityRisk = new RiskIndicatorDTO();
            qualityRisk.setRiskType("QUALITY");
            qualityRisk.setSeverity(issueCount > 30 ? "HIGH" : "MEDIUM");
            qualityRisk.setDescription("High number of quality issues reported: " + issueCount);
            qualityRisk.setImpactScore(new BigDecimal(issueCount * 3));
            qualityRisk.setRecommendedAction("Conduct quality review and implement corrective measures");
            risks.add(qualityRisk);
        }
        
        return risks;
    }
    
    // User Dashboard
    @Override
    public UserDashboardDTO getUserDashboard(String userId) {
        logger.info("Generating dashboard for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .filter(User::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        UserDashboardDTO dashboard = new UserDashboardDTO();
        dashboard.setUserId(userId);
        dashboard.setUserName(user.getShortName());
        
        // Task Summary
        List<NodeTasks> userTasks = nodeTasksRepository
                .findByAssignedToAndAssigneeTypeAndActiveFlag(userId, "User", true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        dashboard.setAssignedTasks(userTasks.size());
        dashboard.setOverdueTasks((int) userTasks.stream()
                .filter(this::isTaskOverdue)
                .count());
        dashboard.setTodayTasks((int) userTasks.stream()
                .filter(t -> LocalDate.now().equals(t.getDueDate()))
                .count());
        dashboard.setWeekTasks((int) userTasks.stream()
                .filter(t -> isTaskUpcoming(t, 7))
                .count());
        
        // Mention Summary
        List<MentionedUsers> mentions = mentionedUsersRepository
                .findByMentionedUserRecCodeAndIsReadAndActiveFlagOrderByInsertDateDesc(
                        userId, false, true, PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        dashboard.setUnreadMentions(mentions.size());
        
        // Recent Mentions
        List<RecentMentionDTO> recentMentions = mentions.stream()
                .limit(5)
                .map(this::mapToRecentMentionDTO)
                .collect(Collectors.toList());
        dashboard.setRecentMentions(recentMentions);
        
        // Project Involvement
        List<ProjectSummaryDTO> userProjects = getUserProjects(userId);
        dashboard.setActiveProjects(userProjects.size());
        dashboard.setMyProjects(userProjects);
        
        // Recent Updates
        List<UpdateNotificationDTO> recentUpdates = getRecentUpdatesForUser(userId, 10);
        dashboard.setRecentUpdates(recentUpdates);
        
        // Performance Metrics
        BigDecimal completionRate = calculateUserTaskCompletionRate(userTasks);
        dashboard.setTaskCompletionRate(completionRate);
        
        BigDecimal onTimeRate = calculateOnTimeDeliveryRate(userTasks);
        dashboard.setOnTimeDeliveryRate(onTimeRate);
        
        int avgDuration = calculateAverageTaskDuration(userTasks);
        dashboard.setAverageTaskDuration(avgDuration);
        
        return dashboard;
    }
    
    @Override
    public Map<String, Object> getUserPerformanceMetrics(String userId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> metrics = new HashMap<>();
        
        // Get all tasks in the period
        List<NodeTasks> periodTasks = nodeTasksRepository
                .findTasksInDateRange(startDate, endDate, true)
                .stream()
                .filter(t -> userId.equals(t.getAssignedTo() != null ? 
                        t.getAssignedTo() : null))
                .collect(Collectors.toList());
        
        metrics.put("totalTasksAssigned", periodTasks.size());
        metrics.put("tasksCompleted", periodTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .count());
        
        // On-time completion
        long onTimeCompleted = periodTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .filter(t -> t.getCompletedDate() != null && t.getDueDate() != null)
                .filter(t -> !t.getCompletedDate().isAfter(t.getDueDate()))
                .count();
        metrics.put("onTimeCompletions", onTimeCompleted);
        
        // Average completion time
        double avgCompletionDays = periodTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .filter(t -> t.getStartDate() != null && t.getCompletedDate() != null)
                .mapToLong(t -> ChronoUnit.DAYS.between(t.getStartDate(), t.getCompletedDate()))
                .average()
                .orElse(0);
        metrics.put("averageCompletionDays", avgCompletionDays);
        
        // Productivity trend
        Map<String, Long> monthlyCompletions = periodTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .filter(t -> t.getCompletedDate() != null)
                .collect(Collectors.groupingBy(
                        t -> t.getCompletedDate().getMonth().toString(),
                        Collectors.counting()
                ));
        metrics.put("monthlyCompletions", monthlyCompletions);
        
        return metrics;
    }
    
    @Override
    public List<ProjectSummaryDTO> getUserProjects(String userId) {
        List<ProjectSummaryDTO> userProjects = new ArrayList<>();
        
        // Find all projects where user is project manager
        List<TreeNodes> managedProjects = projectNodesRepository
                .findByProjectManagerRecCodeAndIsRootNodeAndActiveFlag(userId, true, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        // Find all projects where user has tasks
        Set<String> projectIds = new HashSet<>();
        List<NodeTasks> userTasks = nodeTasksRepository
                .findByAssignedToAndAssigneeTypeAndActiveFlag(userId, "User", true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        for (NodeTasks task : userTasks) {
            TreeNodes node = task.getNode();
            if (node != null && node.getRootNode() != null) {
                projectIds.add(node.getRootNode().getRecCode());
            }
        }
        
        // Combine both lists
        Set<String> allProjectIds = new HashSet<>();
        managedProjects.forEach(p -> allProjectIds.add(p.getRecCode()));
        allProjectIds.addAll(projectIds);
        
        // Create summaries
        for (String projectId : allProjectIds) {
            TreeNodes project = projectNodesRepository.findById(projectId)
                    .filter(TreeNodes::getActiveFlag)
                    .orElse(null);
            
            if (project != null) {
                ProjectSummaryDTO summary = new ProjectSummaryDTO();
                summary.setProjectId(project.getRecCode());
                summary.setProjectName(project.getNodeName());
                summary.setCompletionPercentage(project.getCompletionPercentage());
                summary.setStatus(project.getStatus());
                summary.setUserRole(managedProjects.stream()
                        .anyMatch(p -> p.getRecCode().equals(projectId)) ? 
                        "Project Manager" : "Team Member");
                
                // Count user's tasks in this project
                long taskCount = userTasks.stream()
                        .filter(t -> t.getNode().getRootNode() != null && 
                                projectId.equals(t.getNode().getRootNode().getRecCode()))
                        .count();
                summary.setUserTaskCount((int) taskCount);
                
                userProjects.add(summary);
            }
        }
        
        return userProjects;
    }
    
    @Override
    public Map<String, Object> getUserWorkload(String userId) {
        Map<String, Object> workload = new HashMap<>();
        
        List<NodeTasks> activeTasks = nodeTasksRepository
                .findActiveTasksForUser(userId, true, PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        // Current workload
        workload.put("activeTasks", activeTasks.size());
        workload.put("highPriorityTasks", activeTasks.stream()
                .filter(t -> "High".equals(t.getPriority()) || "Urgent".equals(t.getPriority()))
                .count());
        
        // Estimated hours
        BigDecimal totalEstimatedHours = activeTasks.stream()
                .map(NodeTasks::getEstimatedHours)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        workload.put("totalEstimatedHours", totalEstimatedHours);
        
        // Weekly distribution
        Map<String, Long> weeklyDistribution = activeTasks.stream()
                .filter(t -> t.getDueDate() != null)
                .filter(t -> !t.getDueDate().isAfter(LocalDate.now().plusDays(7)))
                .collect(Collectors.groupingBy(
                        t -> t.getDueDate().getDayOfWeek().toString(),
                        Collectors.counting()
                ));
        workload.put("weeklyDistribution", weeklyDistribution);
        
        // Workload score (0-100)
        int workloadScore = calculateWorkloadScore(activeTasks);
        workload.put("workloadScore", workloadScore);
        workload.put("workloadLevel", getWorkloadLevel(workloadScore));
        
        return workload;
    }
    
    // Company Dashboard
    @Override
    public CompanyDashboardDTO getCompanyDashboard() {
        CompanyDashboardDTO dashboard = new CompanyDashboardDTO();
        
        // Get all active projects
        List<TreeNodes> allProjects = projectNodesRepository
                .findByIsRootNodeAndActiveFlag(true, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        dashboard.setTotalProjects(allProjects.size());
        dashboard.setActiveProjects((int) allProjects.stream()
                .filter(p -> !AppConstants.STATUS_COMPLETED.equals(p.getStatus()))
                .count());
        dashboard.setCompletedProjects((int) allProjects.stream()
                .filter(p -> AppConstants.STATUS_COMPLETED.equals(p.getStatus()))
                .count());
        
        // Calculate overall metrics
        BigDecimal avgCompletion = allProjects.stream()
                .map(TreeNodes::getCompletionPercentage)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(allProjects.size()), 2, RoundingMode.HALF_UP);
        dashboard.setAverageCompletionRate(avgCompletion);
        
        // Financial summary
        BigDecimal totalBudget = allProjects.stream()
                .map(TreeNodes::getBudgetAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dashboard.setTotalBudget(totalBudget);
        
        BigDecimal totalActualCost = allProjects.stream()
                .map(TreeNodes::getActualCost)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dashboard.setTotalActualCost(totalActualCost);
        
        // Resource summary
        long totalUsers = userRepository.count();
        dashboard.setTotalUsers((int) totalUsers);
        
        long activeUsers = userRepository.findByUserStatusAndActiveFlag("Active", true, 
                PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();
        dashboard.setActiveUsers((int) activeUsers);
        
        // Recent activities
        dashboard.setRecentActivities(getRecentActivities(20));
        
        return dashboard;
    }
    
    @Override
    public Map<String, Object> getCompanyMetrics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> metrics = new HashMap<>();
        
        // Projects created in period
        long newProjects = projectNodesRepository
                .findByIsRootNodeAndActiveFlag(true, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(p -> p.getInsertDate() != null)
                .filter(p -> !p.getInsertDate().toLocalDate().isBefore(startDate))
                .filter(p -> !p.getInsertDate().toLocalDate().isAfter(endDate))
                .count();
        metrics.put("newProjects", newProjects);
        
        // Projects completed in period
        long completedProjects = projectNodesRepository
                .findByIsRootNodeAndActiveFlag(true, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(p -> AppConstants.STATUS_COMPLETED.equals(p.getStatus()))
                .filter(p -> p.getUpdateDate() != null)
                .filter(p -> !p.getUpdateDate().toLocalDate().isBefore(startDate))
                .filter(p -> !p.getUpdateDate().toLocalDate().isAfter(endDate))
                .count();
        metrics.put("completedProjects", completedProjects);
        
        // Tasks metrics
        List<NodeTasks> periodTasks = nodeTasksRepository
                .findTasksInDateRange(startDate, endDate, true);
        
        metrics.put("totalTasksCreated", periodTasks.size());
        metrics.put("tasksCompleted", periodTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .count());
        
        // User activity
        Map<String, Long> userActivity = periodTasks.stream()
                .filter(t -> t.getAssignedTo() != null)
                .collect(Collectors.groupingBy(
                        t -> t.getAssignedTo(),
                        Collectors.counting()
                ));
        metrics.put("userTaskCounts", userActivity);
        
        return metrics;
    }
    
    @Override
    public List<ProjectDashboardDTO> getAllActiveProjects() {
        return projectNodesRepository
                .findByIsRootNodeAndActiveFlag(true, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(p -> !AppConstants.STATUS_COMPLETED.equals(p.getStatus()))
                .map(p -> getProjectDashboard(p.getRecCode()))
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getResourceUtilization() {
        Map<String, Object> utilization = new HashMap<>();
        
        // User utilization
        List<User> activeUsers = userRepository.findByUserStatusAndActiveFlag("Active", true, 
                PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        List<Map<String, Object>> userUtilization = new ArrayList<>();
        
        for (User user : activeUsers) {
            Map<String, Object> userUtil = new HashMap<>();
            userUtil.put("userId", user.getRecCode());
            userUtil.put("userName", user.getShortName());
            
            // Count active tasks
            long activeTasks = nodeTasksRepository
                    .findActiveTasksForUser(user.getRecCode(), true, PageRequest.of(0, 1))
                    .getTotalElements();
            userUtil.put("activeTasks", activeTasks);
            
            // Calculate utilization percentage (assuming 10 tasks = 100% utilization)
            BigDecimal utilizationPercentage = BigDecimal.valueOf(activeTasks * 10)
                    .min(BigDecimal.valueOf(100));
            userUtil.put("utilizationPercentage", utilizationPercentage);
            
            userUtilization.add(userUtil);
        }
        
        utilization.put("userUtilization", userUtilization);
        
        // Overall utilization
        BigDecimal avgUtilization = userUtilization.stream()
                .map(u -> (BigDecimal) u.get("utilizationPercentage"))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(userUtilization.size()), 2, RoundingMode.HALF_UP);
        utilization.put("averageUtilization", avgUtilization);
        
        // Stakeholder utilization - custom implementation
        List<Object[]> stakeholderAssignments = getStakeholderAssignmentCounts();
        utilization.put("stakeholderAssignments", stakeholderAssignments);
        
        return utilization;
    }
    
    // Node Dashboard
    @Override
    public NodeDashboardDTO getNodeDashboard(String nodeId) {
        logger.info("Generating dashboard for node: {}", nodeId);
        
        TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Node", nodeId));
        
        NodeDashboardDTO dashboard = new NodeDashboardDTO();
        dashboard.setNodeId(nodeId);
        dashboard.setNodeName(node.getNodeName());
        dashboard.setNodeType(node.getNodeType() != null ? node.getNodeType().getTypeName() : null);
        dashboard.setCompletionPercentage(node.getCompletionPercentage());
        dashboard.setStatus(node.getStatus());
        dashboard.setStartDate(node.getStartDate());
        dashboard.setEndDate(node.getEndDate());
        
        // Task summary
        List<NodeTasks> nodeTasks = nodeTasksRepository
                .findByNodeRecCodeAndActiveFlagOrderByTaskOrder(nodeId, true);
        dashboard.setTotalTasks(nodeTasks.size());
        dashboard.setCompletedTasks((int) nodeTasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .count());
        dashboard.setOverdueTasks((int) nodeTasks.stream()
                .filter(this::isTaskOverdue)
                .count());
        
        // Note summary
        long noteCount = nodeNotesRepository
                .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(nodeId, true, PageRequest.of(0, 1))
                .getTotalElements();
        dashboard.setTotalNotes((int) noteCount);
        
        // Assignment summary
        List<NodeAssignments> assignments = nodeAssignmentsRepository
                .findCurrentAssignmentsForNode(nodeId, LocalDate.now());
        dashboard.setActiveAssignments(assignments.size());
        
        // Child nodes
        List<TreeNodes> childNodes = projectNodesRepository
                .findByParentNodeRecCodeAndActiveFlagOrderByNodeName(nodeId, true);
        dashboard.setChildNodeCount(childNodes.size());
        dashboard.setCompletedChildNodes((int) childNodes.stream()
                .filter(n -> AppConstants.STATUS_COMPLETED.equals(n.getStatus()))
                .count());
        
        // Dependencies
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndIsActiveAndActiveFlag(nodeId, true, true);
        dashboard.setDependencyCount(dependencies.size());
        dashboard.setUnmetDependencies((int) dependencies.stream()
                .filter(d -> d.getPrerequisiteNode().getCompletionPercentage()
                        .compareTo(new BigDecimal("100")) < 0)
                .count());
        
        // Recent activities
        dashboard.setRecentActivities(getNodeRecentActivities(nodeId, 5));
        
        return dashboard;
    }
    
    @Override
    public Map<String, Object> getNodeMetrics(String nodeId) {
        Map<String, Object> metrics = new HashMap<>();
        
        NodeDashboardDTO dashboard = getNodeDashboard(nodeId);
        
        // Progress metrics
        metrics.put("completionPercentage", dashboard.getCompletionPercentage());
        metrics.put("taskCompletionRate", dashboard.getCompletedTasks() > 0 && dashboard.getTotalTasks() > 0 ?
                BigDecimal.valueOf(dashboard.getCompletedTasks() * 100)
                        .divide(BigDecimal.valueOf(dashboard.getTotalTasks()), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO);
        
        // Time metrics
        if (dashboard.getStartDate() != null && dashboard.getEndDate() != null) {
            long totalDays = ChronoUnit.DAYS.between(dashboard.getStartDate(), dashboard.getEndDate());
            long elapsedDays = ChronoUnit.DAYS.between(dashboard.getStartDate(), LocalDate.now());
            metrics.put("totalDays", totalDays);
            metrics.put("elapsedDays", elapsedDays);
            metrics.put("progressRate", totalDays > 0 ?
                    BigDecimal.valueOf(elapsedDays * 100)
                            .divide(BigDecimal.valueOf(totalDays), 2, RoundingMode.HALF_UP) :
                    BigDecimal.ZERO);
        }
        
        // Quality metrics
        long issueCount = nodeNotesRepository
                .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(nodeId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .stream()
                .filter(note -> "Issue".equals(note.getNoteType()))
                .count();
        metrics.put("issueCount", issueCount);
        
        // Activity metrics
        metrics.put("recentActivityCount", getNodeRecentActivities(nodeId, 30).size());
        
        return metrics;
    }
    
    @Override
    public List<ActivityDTO> getNodeRecentActivities(String nodeId, int limit) {
        List<ActivityDTO> activities = new ArrayList<>();
        
        // Get recent tasks
        List<NodeTasks> recentTasks = nodeTasksRepository
                .findByNodeRecCodeAndActiveFlagOrderByTaskOrder(nodeId, true)
                .stream()
                .sorted((a, b) -> b.getUpdateDate().compareTo(a.getUpdateDate()))
                .limit(limit / 3)
                .collect(Collectors.toList());
        
        for (NodeTasks task : recentTasks) {
            ActivityDTO activity = new ActivityDTO();
            activity.setActivityType("TASK_UPDATED");
            activity.setDescription("Task '" + task.getTaskName() + "' updated to " + task.getStatus());
            activity.setPerformedBy(task.getUpdateUser());
            activity.setTimestamp(task.getUpdateDate());
            activity.setNodeId(nodeId);
            activity.setNodeName(task.getNode().getNodeName());
            activities.add(activity);
        }
        
        // Get recent notes
        nodeNotesRepository.findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(nodeId, true, 
                PageRequest.of(0, limit / 3))
                .forEach(note -> {
                    ActivityDTO activity = new ActivityDTO();
                    activity.setActivityType("NOTE_ADDED");
                    activity.setDescription("Note added: " + 
                            (note.getSubject() != null ? note.getSubject() : "No subject"));
                    activity.setPerformedBy(note.getInsertUser());
                    activity.setTimestamp(note.getInsertDate());
                    activity.setNodeId(nodeId);
                    activity.setNodeName(note.getNode().getNodeName());
                    activities.add(activity);
                });
        
        // Sort by timestamp and limit
        return activities.stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getNodeCompletionTrend(String nodeId, int days) {
        Map<String, Object> trend = new HashMap<>();
        
        // This would require historical data tracking
        // For now, return current state
        TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Node", nodeId));
        
        trend.put("currentCompletion", node.getCompletionPercentage());
        trend.put("periodDays", days);
        
        // Simulated daily progress (would need actual historical data)
        List<Map<String, Object>> dailyProgress = new ArrayList<>();
        for (int i = days; i >= 0; i--) {
            Map<String, Object> dayProgress = new HashMap<>();
            dayProgress.put("date", LocalDate.now().minusDays(i));
            dayProgress.put("completion", node.getCompletionPercentage()
                    .multiply(BigDecimal.valueOf(days - i))
                    .divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP));
            dailyProgress.add(dayProgress);
        }
        trend.put("dailyProgress", dailyProgress);
        
        return trend;
    }
    
    // Activity Tracking
    @Override
    public List<ActivityDTO> getRecentActivities(int limit) {
        List<ActivityDTO> activities = new ArrayList<>();
        
        // Get recent task updates
        List<NodeTasks> recentTasks = nodeTasksRepository
                .findAll(PageRequest.of(0, limit / 3, 
                        org.springframework.data.domain.Sort.by("updateDate").descending()))
                .getContent();
        
        for (NodeTasks task : recentTasks) {
            ActivityDTO activity = createActivityFromTask(task);
            activities.add(activity);
        }
        
        // Get recent notes
        List<NodeNotes> recentNotes = nodeNotesRepository
                .findAll(PageRequest.of(0, limit / 3,
                        org.springframework.data.domain.Sort.by("insertDate").descending()))
                .getContent();
        
        for (NodeNotes note : recentNotes) {
            ActivityDTO activity = createActivityFromNote(note);
            activities.add(activity);
        }
        
        // Sort and limit
        return activities.stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ActivityDTO> getProjectActivities(String projectId, int limit) {
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        List<String> nodeIds = projectNodes.stream()
                .map(TreeNodes::getRecCode)
                .collect(Collectors.toList());
        
        List<ActivityDTO> activities = new ArrayList<>();
        
        for (String nodeId : nodeIds) {
            activities.addAll(getNodeRecentActivities(nodeId, 5));
        }
        
        return activities.stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ActivityDTO> getUserActivities(String userId, int limit) {
        List<ActivityDTO> activities = new ArrayList<>();
        
        // Tasks assigned to user
        nodeTasksRepository.findByAssignedToAndAssigneeTypeAndActiveFlag(
                userId, "User", true, PageRequest.of(0, limit / 2))
                .forEach(task -> activities.add(createActivityFromTask(task)));
        
        // Notes created by user
        nodeNotesRepository.findByInsertUserAndActiveFlagOrderByInsertDateDesc(
                userId, true, PageRequest.of(0, limit / 2))
                .forEach(note -> activities.add(createActivityFromNote(note)));
        
        return activities.stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, List<ActivityDTO>> getActivitiesByType(LocalDate startDate, LocalDate endDate) {
        List<ActivityDTO> allActivities = getRecentActivities(1000);
        
        return allActivities.stream()
                .filter(a -> !a.getTimestamp().toLocalDate().isBefore(startDate))
                .filter(a -> !a.getTimestamp().toLocalDate().isAfter(endDate))
                .collect(Collectors.groupingBy(ActivityDTO::getActivityType));
    }
    
    // Performance Metrics
    @Override
    public Map<String, Object> getOverallPerformanceMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        CompanyDashboardDTO companyDashboard = getCompanyDashboard();
        
        // Project metrics
        metrics.put("projectCompletionRate", companyDashboard.getAverageCompletionRate());
        metrics.put("activeProjectCount", companyDashboard.getActiveProjects());
        
        // Task metrics
        long totalTasks = nodeTasksRepository.count();
        long completedTasks = nodeTasksRepository
                .findByStatusAndActiveFlag(AppConstants.STATUS_COMPLETED, true, PageRequest.of(0, 1))
                .getTotalElements();
        
        BigDecimal taskCompletionRate = totalTasks > 0 ?
                BigDecimal.valueOf(completedTasks * 100)
                        .divide(BigDecimal.valueOf(totalTasks), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;
        metrics.put("taskCompletionRate", taskCompletionRate);
        
        // User productivity
        metrics.put("averageTasksPerUser", totalTasks > 0 && companyDashboard.getActiveUsers() > 0 ?
                BigDecimal.valueOf(totalTasks)
                        .divide(BigDecimal.valueOf(companyDashboard.getActiveUsers()), 
                                2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO);
        
        return metrics;
    }
    
    @Override
    public Map<String, Object> getProjectPerformanceMetrics(String projectId) {
        Map<String, Object> metrics = new HashMap<>();
        
        ProjectDashboardDTO dashboard = getProjectDashboard(projectId);
        
        // Schedule performance
        BigDecimal schedulePerformance = BigDecimal.valueOf(100);
        if (dashboard.getIsDelayed()) {
            schedulePerformance = BigDecimal.valueOf(80)
                    .subtract(BigDecimal.valueOf(dashboard.getDelayedNodes()));
        }
        metrics.put("schedulePerformance", schedulePerformance);
        
        // Cost performance
        BigDecimal costPerformance = BigDecimal.valueOf(100);
        if (dashboard.getCostVariancePercentage() != null) {
            costPerformance = BigDecimal.valueOf(100)
                    .add(dashboard.getCostVariancePercentage());
        }
        metrics.put("costPerformance", costPerformance);
        
        // Quality performance
        List<RiskIndicatorDTO> qualityRisks = dashboard.getRiskIndicators().stream()
                .filter(r -> "QUALITY".equals(r.getRiskType()))
                .collect(Collectors.toList());
        BigDecimal qualityPerformance = qualityRisks.isEmpty() ?
                BigDecimal.valueOf(100) :
                BigDecimal.valueOf(100).subtract(
                        qualityRisks.stream()
                                .map(RiskIndicatorDTO::getImpactScore)
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                );
        metrics.put("qualityPerformance", qualityPerformance);
        
        // Overall performance index
        BigDecimal performanceIndex = schedulePerformance
                .add(costPerformance)
                .add(qualityPerformance)
                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
        metrics.put("overallPerformanceIndex", performanceIndex);
        
        return metrics;
    }
    
    @Override
    public Map<String, Object> getTeamPerformanceMetrics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> metrics = new HashMap<>();
        
        List<User> activeUsers = userRepository.findByUserStatusAndActiveFlag("Active", true, 
                PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        List<Map<String, Object>> teamMetrics = new ArrayList<>();
        
        for (User user : activeUsers) {
            Map<String, Object> userMetrics = getUserPerformanceMetrics(
                    user.getRecCode(), startDate, endDate);
            userMetrics.put("userName", user.getShortName());
            userMetrics.put("userRole", user.getUserRole());
            teamMetrics.add(userMetrics);
        }
        
        metrics.put("teamMetrics", teamMetrics);
        
        // Team averages
        if (!teamMetrics.isEmpty()) {
            double avgTasksCompleted = teamMetrics.stream()
                    .mapToLong(m -> (Long) m.get("tasksCompleted"))
                    .average()
                    .orElse(0);
            metrics.put("averageTasksCompletedPerUser", avgTasksCompleted);
            
            double avgOnTimeCompletions = teamMetrics.stream()
                    .mapToLong(m -> (Long) m.get("onTimeCompletions"))
                    .average()
                    .orElse(0);
            metrics.put("averageOnTimeCompletions", avgOnTimeCompletions);
        }
        
        return metrics;
    }
    
    @Override
    public List<ResourceUtilizationDTO> getResourceUtilizationReport() {
        List<ResourceUtilizationDTO> utilizations = new ArrayList<>();
        
        // User utilization
        List<User> activeUsers = userRepository.findByUserStatusAndActiveFlag("Active", true, 
                PageRequest.of(0, Integer.MAX_VALUE)).getContent();
        for (User user : activeUsers) {
            ResourceUtilizationDTO utilization = new ResourceUtilizationDTO();
            utilization.setResourceType("USER");
            utilization.setResourceName(user.getShortName());
            
            // Calculate based on tasks
            List<NodeTasks> userTasks = nodeTasksRepository
                    .findActiveTasksForUser(user.getRecCode(), true, 
                            PageRequest.of(0, Integer.MAX_VALUE))
                    .getContent();
            
            BigDecimal plannedHours = userTasks.stream()
                    .map(NodeTasks::getEstimatedHours)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            utilization.setPlannedHours(plannedHours);
            
            BigDecimal actualHours = userTasks.stream()
                    .map(NodeTasks::getActualHours)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            utilization.setActualHours(actualHours);
            
            if (plannedHours.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal utilizationPercentage = actualHours
                        .divide(plannedHours, 2, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                utilization.setUtilizationPercentage(utilizationPercentage);
            } else {
                utilization.setUtilizationPercentage(BigDecimal.ZERO);
            }
            
            utilizations.add(utilization);
        }
        
        return utilizations;
    }
    
    // Financial Dashboard
    @Override
    public FinancialDashboardDTO getFinancialDashboard(String projectId) {
        FinancialDashboardDTO dashboard = new FinancialDashboardDTO();
        
        TreeNodes project = projectNodesRepository.findById(projectId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
        
        dashboard.setProjectId(projectId);
        dashboard.setProjectName(project.getNodeName());
        dashboard.setBudgetAmount(project.getBudgetAmount());
        dashboard.setActualCost(project.getActualCost());
        
        if (project.getBudgetAmount() != null && project.getActualCost() != null) {
            BigDecimal variance = project.getBudgetAmount().subtract(project.getActualCost());
            dashboard.setCostVariance(variance);
            
            if (project.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal variancePercentage = variance
                        .divide(project.getBudgetAmount(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                dashboard.setCostVariancePercentage(variancePercentage);
            }
        }
        
        // Get all nodes for detailed breakdown
        List<TreeNodes> allNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        // Cost breakdown by node type
        Map<String, BigDecimal> costByNodeType = allNodes.stream()
                .filter(n -> n.getNodeType() != null && n.getActualCost() != null)
                .collect(Collectors.groupingBy(
                        n -> n.getNodeType().getTypeName(),
                        Collectors.reducing(BigDecimal.ZERO, 
                                TreeNodes::getActualCost, 
                                BigDecimal::add)
                ));
        dashboard.setCostBreakdown(costByNodeType);
        
        // Contractor costs
        List<String> nodeIds = allNodes.stream()
                .map(TreeNodes::getRecCode)
                .collect(Collectors.toList());
        
        BigDecimal contractorCosts = BigDecimal.ZERO;
        for (String nodeId : nodeIds) {
            List<NodeAssignments> assignments = nodeAssignmentsRepository
                    .findByNodeRecCodeAndActiveFlagOrderByStartDate(nodeId, true);
            contractorCosts = contractorCosts.add(
                    assignments.stream()
                            .map(NodeAssignments::getContractAmount)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
            );
        }
        dashboard.setContractorCosts(contractorCosts);
        
        return dashboard;
    }
    
    @Override
    public Map<String, Object> getBudgetAnalysis(String projectId) {
        Map<String, Object> analysis = new HashMap<>();
        
        FinancialDashboardDTO financialDashboard = getFinancialDashboard(projectId);
        
        analysis.put("budgetAmount", financialDashboard.getBudgetAmount());
        analysis.put("actualCost", financialDashboard.getActualCost());
        analysis.put("costVariance", financialDashboard.getCostVariance());
        analysis.put("costVariancePercentage", financialDashboard.getCostVariancePercentage());
        
        // Budget utilization
        if (financialDashboard.getBudgetAmount() != null && 
                financialDashboard.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal utilization = financialDashboard.getActualCost()
                    .divide(financialDashboard.getBudgetAmount(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            analysis.put("budgetUtilization", utilization);
        }
        
        // Forecast
        TreeNodes project = projectNodesRepository.findById(projectId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
        
        if (project.getCompletionPercentage() != null && 
                project.getCompletionPercentage().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal forecastedCost = financialDashboard.getActualCost()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(project.getCompletionPercentage(), 2, RoundingMode.HALF_UP);
            analysis.put("forecastedTotalCost", forecastedCost);
            
            BigDecimal forecastedVariance = financialDashboard.getBudgetAmount()
                    .subtract(forecastedCost);
            analysis.put("forecastedVariance", forecastedVariance);
        }
        
        return analysis;
    }
    
    @Override
    public List<CostVarianceDTO> getCostVarianceReport(String projectId) {
        List<CostVarianceDTO> variances = new ArrayList<>();
        
        List<TreeNodes> nodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true)
                .stream()
                .filter(n -> n.getBudgetAmount() != null && n.getActualCost() != null)
                .collect(Collectors.toList());
        
        for (TreeNodes node : nodes) {
            CostVarianceDTO variance = new CostVarianceDTO();
            variance.setNodeId(node.getRecCode());
            variance.setNodeName(node.getNodeName());
            variance.setBudgetAmount(node.getBudgetAmount());
            variance.setActualCost(node.getActualCost());
            
            BigDecimal varianceAmount = node.getBudgetAmount().subtract(node.getActualCost());
            variance.setVarianceAmount(varianceAmount);
            
            if (node.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal variancePercentage = varianceAmount
                        .divide(node.getBudgetAmount(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                variance.setVariancePercentage(variancePercentage);
            }
            
            variance.setStatus(varianceAmount.compareTo(BigDecimal.ZERO) >= 0 ? 
                    "UNDER_BUDGET" : "OVER_BUDGET");
            
            variances.add(variance);
        }
        
        // Sort by variance amount (largest overruns first)
        variances.sort((a, b) -> a.getVarianceAmount().compareTo(b.getVarianceAmount()));
        
        return variances;
    }
    
    @Override
    public Map<String, Object> getFinancialTrends(String projectId, int months) {
        Map<String, Object> trends = new HashMap<>();
        
        // This would require historical data tracking
        // For now, return current state with simulated trend
        FinancialDashboardDTO current = getFinancialDashboard(projectId);
        
        trends.put("currentBudget", current.getBudgetAmount());
        trends.put("currentCost", current.getActualCost());
        trends.put("periodMonths", months);
        
        // Simulated monthly costs (would need actual historical data)
        List<Map<String, Object>> monthlyCosts = new ArrayList<>();
        for (int i = months; i >= 0; i--) {
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", LocalDate.now().minusMonths(i).getMonth().toString());
            monthData.put("cost", current.getActualCost()
                    .multiply(BigDecimal.valueOf(months - i))
                    .divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP));
            monthlyCosts.add(monthData);
        }
        trends.put("monthlyCosts", monthlyCosts);
        
        return trends;
    }
    
    // Other methods implementations would continue similarly...
    // Including: Milestone tracking, Quality metrics, Stakeholder dashboard,
    // Notifications, Custom reports, Trends, Comparisons, Forecasting, Health checks
    
    // Helper methods
    private boolean isNodeDelayed(TreeNodes node) {
        if (node.getEndDate() == null || 
                AppConstants.STATUS_COMPLETED.equals(node.getStatus())) {
            return false;
        }
        return LocalDate.now().isAfter(node.getEndDate());
    }
    
    private boolean isTaskOverdue(NodeTasks task) {
        if (task.getDueDate() == null || 
                AppConstants.STATUS_COMPLETED.equals(task.getStatus())) {
            return false;
        }
        return LocalDate.now().isAfter(task.getDueDate());
    }
    
    private boolean isTaskUpcoming(NodeTasks task, int days) {
        if (task.getDueDate() == null || 
                AppConstants.STATUS_COMPLETED.equals(task.getStatus())) {
            return false;
        }
        LocalDate upcomingDate = LocalDate.now().plusDays(days);
        return !task.getDueDate().isAfter(upcomingDate) && 
               !task.getDueDate().isBefore(LocalDate.now());
    }
    
    private List<NodeTasks> getAllTasksForProject(String projectId) {
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        List<NodeTasks> allTasks = new ArrayList<>();
        for (TreeNodes node : projectNodes) {
            allTasks.addAll(nodeTasksRepository
                    .findByNodeRecCodeAndActiveFlagOrderByTaskOrder(node.getRecCode(), true));
        }
        
        return allTasks;
    }
    
    private int calculateProjectHealthScore(ProjectDashboardDTO dashboard) {
        int score = 100;
        
        // Deduct for delays
        if (dashboard.getIsDelayed()) {
            score -= 20;
        }
        if (dashboard.getDelayedNodes() > 5) {
            score -= 10;
        }
        
        // Deduct for budget overrun
        if (dashboard.getCostVariance() != null && 
                dashboard.getCostVariance().compareTo(BigDecimal.ZERO) < 0) {
            score -= 15;
        }
        
        // Deduct for overdue tasks
        if (dashboard.getOverdueTasks() > 10) {
            score -= 15;
        }
        
        // Deduct for low completion vs time elapsed
        if (dashboard.getStartDate() != null && dashboard.getEndDate() != null) {
            long totalDays = ChronoUnit.DAYS.between(dashboard.getStartDate(), dashboard.getEndDate());
            long elapsedDays = ChronoUnit.DAYS.between(dashboard.getStartDate(), LocalDate.now());
            if (totalDays > 0) {
                BigDecimal expectedCompletion = BigDecimal.valueOf(elapsedDays * 100)
                        .divide(BigDecimal.valueOf(totalDays), 2, RoundingMode.HALF_UP);
                if (dashboard.getOverallCompletionPercentage().compareTo(expectedCompletion) < 0) {
                    score -= 10;
                }
            }
        }
        
        return Math.max(0, score);
    }
    
    private String getHealthStatus(int healthScore) {
        if (healthScore >= 80) {
            return "EXCELLENT";
        } else if (healthScore >= 60) {
            return "GOOD";
        } else if (healthScore >= 40) {
            return "FAIR";
        } else {
            return "POOR";
        }
    }
    
    private BigDecimal calculateTaskCompletionRate(ProjectDashboardDTO dashboard) {
        if (dashboard.getTotalTasks() == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(dashboard.getCompletedTasks() * 100)
                .divide(BigDecimal.valueOf(dashboard.getTotalTasks()), 2, RoundingMode.HALF_UP);
    }
    
    private List<String> findBlockingFactors(TreeNodes node) {
        List<String> factors = new ArrayList<>();
        
        // Check dependencies
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndIsActiveAndActiveFlag(node.getRecCode(), true, true);
        
        for (NodeDependencies dep : dependencies) {
            if (dep.getPrerequisiteNode().getCompletionPercentage()
                    .compareTo(new BigDecimal("100")) < 0) {
                factors.add("Waiting for: " + dep.getPrerequisiteNode().getNodeName());
            }
        }
        
        // Check resource availability
        if (nodeAssignmentsRepository.findCurrentAssignmentsForNode(
                node.getRecCode(), LocalDate.now()).isEmpty()) {
            factors.add("No active resource assignments");
        }
        
        // Check for unresolved issues
        long issueCount = nodeNotesRepository
                .findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(node.getRecCode(), true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .stream()
                .filter(note -> "Issue".equals(note.getNoteType()))
                .count();
        
        if (issueCount > 5) {
            factors.add(issueCount + " unresolved issues");
        }
        
        return factors;
    }
    
    private RecentMentionDTO mapToRecentMentionDTO(MentionedUsers mention) {
        RecentMentionDTO dto = new RecentMentionDTO();
        dto.setMentionId(mention.getRecCode());
        dto.setMentionType(mention.getMentionType());
        dto.setMentionContext(mention.getMentionContext());
        dto.setMentionedAt(mention.getInsertDate());
        dto.setIsRead(mention.getIsRead());
        
        // Set source information based on mention type
        if (AppConstants.MENTION_TYPE_COMMENT.equals(mention.getMentionType()) && 
                mention.getNodeNote() != null) {
            dto.setSourceId(mention.getNodeNote().getRecCode());
            dto.setSourceType("NOTE");
            dto.setSourceDescription("Note: " + 
                    (mention.getNodeNote().getSubject() != null ? 
                            mention.getNodeNote().getSubject() : "No subject"));
        } else if (AppConstants.MENTION_TYPE_TASK.equals(mention.getMentionType()) && 
                mention.getNodeTask() != null) {
            dto.setSourceId(mention.getNodeTask().getRecCode());
            dto.setSourceType("TASK");
            dto.setSourceDescription("Task: " + mention.getNodeTask().getTaskName());
        }
        
        return dto;
    }
    
    private List<UpdateNotificationDTO> getRecentUpdatesForUser(String userId, int limit) {
        List<UpdateNotificationDTO> updates = new ArrayList<>();
        
        // Get tasks assigned to user that were recently updated
        nodeTasksRepository.findByAssignedToAndAssigneeTypeAndActiveFlag(
                userId, "User", true, PageRequest.of(0, limit))
                .forEach(task -> {
                    if (task.getUpdateDate().isAfter(LocalDateTime.now().minusDays(7))) {
                        UpdateNotificationDTO update = new UpdateNotificationDTO();
                        update.setUpdateType("TASK_UPDATED");
                        update.setDescription("Task '" + task.getTaskName() + 
                                "' was updated to " + task.getStatus());
                        update.setTimestamp(task.getUpdateDate());
                        update.setRelatedEntityId(task.getRecCode());
                        update.setRelatedEntityType("TASK");
                        updates.add(update);
                    }
                });
        
        // Get recent mentions
        mentionedUsersRepository.findByMentionedUserRecCodeAndActiveFlagOrderByInsertDateDesc(
                userId, true, PageRequest.of(0, limit / 2))
                .getContent()
                .stream()
                .filter(m -> m.getInsertDate().isAfter(LocalDateTime.now().minusDays(7)))
                .limit(limit / 2)
                .forEach(mention -> {
                    UpdateNotificationDTO update = new UpdateNotificationDTO();
                    update.setUpdateType("MENTIONED");
                    update.setDescription("You were mentioned in a " + 
                            mention.getMentionType().toLowerCase());
                    update.setTimestamp(mention.getInsertDate());
                    update.setRelatedEntityId(mention.getRecCode());
                    update.setRelatedEntityType("MENTION");
                    updates.add(update);
                });
        
        return updates.stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    private BigDecimal calculateUserTaskCompletionRate(List<NodeTasks> tasks) {
        if (tasks.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        long completedTasks = tasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .count();
        
        return BigDecimal.valueOf(completedTasks * 100)
                .divide(BigDecimal.valueOf(tasks.size()), 2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateOnTimeDeliveryRate(List<NodeTasks> tasks) {
        List<NodeTasks> completedTasks = tasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .filter(t -> t.getCompletedDate() != null && t.getDueDate() != null)
                .collect(Collectors.toList());
        
        if (completedTasks.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        long onTimeTasks = completedTasks.stream()
                .filter(t -> !t.getCompletedDate().isAfter(t.getDueDate()))
                .count();
        
        return BigDecimal.valueOf(onTimeTasks * 100)
                .divide(BigDecimal.valueOf(completedTasks.size()), 2, RoundingMode.HALF_UP);
    }
    
    private int calculateAverageTaskDuration(List<NodeTasks> tasks) {
        return (int) tasks.stream()
                .filter(t -> AppConstants.STATUS_COMPLETED.equals(t.getStatus()))
                .filter(t -> t.getStartDate() != null && t.getCompletedDate() != null)
                .mapToLong(t -> ChronoUnit.DAYS.between(t.getStartDate(), t.getCompletedDate()))
                .average()
                .orElse(0);
    }
    
    private int calculateWorkloadScore(List<NodeTasks> tasks) {
        int score = 0;
        
        // Base score on task count
        score += Math.min(tasks.size() * 10, 50);
        
        // Add for high priority tasks
        long highPriorityCount = tasks.stream()
                .filter(t -> "High".equals(t.getPriority()) || "Urgent".equals(t.getPriority()))
                .count();
        score += highPriorityCount * 10;
        
        // Add for overdue tasks
        long overdueCount = tasks.stream()
                .filter(this::isTaskOverdue)
                .count();
        score += overdueCount * 5;
        
        return Math.min(score, 100);
    }
    
    private String getWorkloadLevel(int workloadScore) {
        if (workloadScore >= 80) {
            return "OVERLOADED";
        } else if (workloadScore >= 60) {
            return "HIGH";
        } else if (workloadScore >= 40) {
            return "MODERATE";
        } else {
            return "LOW";
        }
    }
    
    private ActivityDTO createActivityFromTask(NodeTasks task) {
        ActivityDTO activity = new ActivityDTO();
        activity.setActivityType("TASK_" + task.getStatus().toUpperCase().replace(" ", "_"));
        activity.setDescription("Task '" + task.getTaskName() + "' " + task.getStatus());
        activity.setPerformedBy(task.getUpdateUser());
        activity.setTimestamp(task.getUpdateDate());
        activity.setNodeId(task.getNode().getRecCode());
        activity.setNodeName(task.getNode().getNodeName());
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("taskId", task.getRecCode());
        metadata.put("priority", task.getPriority());
        metadata.put("status", task.getStatus());
        activity.setMetadata(metadata);
        
        return activity;
    }
    
    private ActivityDTO createActivityFromNote(NodeNotes note) {
        ActivityDTO activity = new ActivityDTO();
        activity.setActivityType("NOTE_ADDED");
        activity.setDescription("Note added: " + 
                (note.getSubject() != null ? note.getSubject() : "No subject"));
        activity.setPerformedBy(note.getInsertUser());
        activity.setTimestamp(note.getInsertDate());
        activity.setNodeId(note.getNode().getRecCode());
        activity.setNodeName(note.getNode().getNodeName());
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("noteId", note.getRecCode());
        metadata.put("noteType", note.getNoteType());
        metadata.put("isImportant", note.getIsImportant());
        activity.setMetadata(metadata);
        
        return activity;
    }
    
    @SuppressWarnings("unused")
	private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
    
    // Custom implementation for missing repository method
    private List<Object[]> getStakeholderAssignmentCounts() {
        List<Object[]> counts = new ArrayList<>();
        
        // Get all active stakeholders
        List<Stakeholders> stakeholders = stakeholdersRepository.findAll().stream()
                .filter(Stakeholders::getActiveFlag)
                .collect(Collectors.toList());
        
        for (Stakeholders stakeholder : stakeholders) {
            long activeCount = nodeAssignmentsRepository
                    .findByStakeholderRecCodeAndIsActiveAndActiveFlag(
                            stakeholder.getRecCode(), true, true)
                    .size();
            
            Object[] row = new Object[]{
                    stakeholder.getRecCode(),
                    stakeholder.getCompanyName(),
                    activeCount
            };
            counts.add(row);
        }
        
        return counts;
    }
    
    // Milestone and Timeline implementations
    @Override
    public List<MilestoneDTO> getUpcomingMilestones(int days) {
        List<MilestoneDTO> milestones = new ArrayList<>();
        LocalDate endDate = LocalDate.now().plusDays(days);
        
        // Find nodes with end dates in the range that are marked as milestones
        List<TreeNodes> milestoneNodes = projectNodesRepository
                .findByIsRootNodeAndActiveFlag(false, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(n -> n.getEndDate() != null)
                .filter(n -> !n.getEndDate().isBefore(LocalDate.now()))
                .filter(n -> !n.getEndDate().isAfter(endDate))
                .filter(n -> "High".equals(n.getPriority()) || "Urgent".equals(n.getPriority()))
                .collect(Collectors.toList());
        
        for (TreeNodes node : milestoneNodes) {
            MilestoneDTO milestone = new MilestoneDTO();
            milestone.setMilestoneId(node.getRecCode());
            milestone.setMilestoneName(node.getNodeName());
            milestone.setDueDate(node.getEndDate());
            milestone.setCompletionPercentage(node.getCompletionPercentage());
            milestone.setStatus(node.getStatus());
            milestone.setProjectId(node.getRootNode() != null ? 
                    node.getRootNode().getRecCode() : null);
            
            if (node.getRootNode() != null) {
                milestone.setProjectName(node.getRootNode().getNodeName());
            }
            
            milestones.add(milestone);
        }
        
        return milestones.stream()
                .sorted(Comparator.comparing(MilestoneDTO::getDueDate))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<MilestoneDTO> getProjectMilestones(String projectId) {
        // Implementation for project milestones
        return new ArrayList<>();
    }
    
    @Override
    public Map<String, Object> getTimelineAnalysis(String projectId) {
        // Implementation for timeline analysis
        return new HashMap<>();
    }
    
    @Override
    public List<DelayedNodeDTO> getDelayedNodes(String projectId) {
        // Implementation for delayed nodes
        return new ArrayList<>();
    }
    
    // Quality Metrics
    @Override
    public Map<String, Object> getQualityMetrics(String projectId) {
        // Implementation for quality metrics
        return new HashMap<>();
    }
    
    @Override
    public List<QualityIssueDTO> getQualityIssues(String projectId) {
        // Implementation for quality issues
        return new ArrayList<>();
    }
    
    @Override
    public Map<String, Object> getDefectAnalysis(String projectId) {
        // Implementation for defect analysis
        return new HashMap<>();
    }
    
    // Stakeholder Dashboard
    @Override
    public List<StakeholderPerformanceDTO> getStakeholderPerformance() {
        // Implementation for stakeholder performance
        return new ArrayList<>();
    }
    
    @Override
    public Map<String, Object> getContractorMetrics() {
        // Implementation for contractor metrics
        return new HashMap<>();
    }
    
    @Override
    public List<Map<String, Object>> getVendorRatings() {
        // Implementation for vendor ratings
        return new ArrayList<>();
    }
    
    // Notifications and Alerts
    @Override
    public List<AlertDTO> getActiveAlerts(String userId) {
        // Implementation for active alerts
        return new ArrayList<>();
    }
    
    @Override
    public List<NotificationDTO> getPendingNotifications(String userId) {
        // Implementation for pending notifications
        return new ArrayList<>();
    }
    
    @Override
    public Map<String, Integer> getNotificationSummary(String userId) {
        // Implementation for notification summary
        return new HashMap<>();
    }
    
    // Custom Reports
    @Override
    public Map<String, Object> generateCustomReport(ReportRequestDTO request) {
        // Implementation for custom report generation
        return new HashMap<>();
    }
    
    @Override
    public List<Map<String, Object>> getKPIReport(String projectId) {
        // Implementation for KPI report
        return new ArrayList<>();
    }
    
    @Override
    public Map<String, Object> getExecutiveSummary(String projectId) {
        // Implementation for executive summary
        return new HashMap<>();
    }
    
    // Trends and Analytics
    @Override
    public Map<String, Object> getProgressTrends(String projectId, int days) {
        // Implementation for progress trends
        return new HashMap<>();
    }
    
    @Override
    public Map<String, Object> getProductivityTrends(int days) {
        // Implementation for productivity trends
        return new HashMap<>();
    }
    
    @Override
    public Map<String, Object> getCostTrends(String projectId, int months) {
        // Implementation for cost trends
        return new HashMap<>();
    }
    
    @Override
    public List<TrendAnalysisDTO> getComprehensiveTrends(String projectId) {
        // Implementation for comprehensive trends
        return new ArrayList<>();
    }
    
    // Comparison and Benchmarking
    @Override
    public Map<String, Object> compareProjects(List<String> projectIds) {
        // Implementation for project comparison
        return new HashMap<>();
    }
    
    @Override
    public Map<String, Object> benchmarkProject(String projectId) {
        // Implementation for project benchmarking
        return new HashMap<>();
    }
    
    @Override
    public List<BenchmarkDTO> getIndustryBenchmarks(String projectType) {
        // Implementation for industry benchmarks
        return new ArrayList<>();
    }
    
    // Forecasting
    @Override
    public ForecastDTO getProjectForecast(String projectId) {
        // Implementation for project forecast
        return new ForecastDTO();
    }
    
    @Override
    public Map<String, Object> getCompletionForecast(String projectId) {
        // Implementation for completion forecast
        return new HashMap<>();
    }
    
    @Override
    public List<ResourceForecastDTO> getResourceForecast(int months) {
        // Implementation for resource forecast
        return new ArrayList<>();
    }
    
    // Health Check
    @Override
    public HealthCheckDTO getSystemHealthCheck() {
        // Implementation for system health check
        return new HealthCheckDTO();
    }
    
    @Override
    public Map<String, Object> getDataQualityMetrics() {
        // Implementation for data quality metrics
        return new HashMap<>();
    }
    
    @Override
    public List<AnomalyDTO> detectAnomalies(String projectId) {
        // Implementation for anomaly detection
        return new ArrayList<>();
    }
}