package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.node.NodeUpdateLogDTO;
import com.heptanesia.gorealla.dto.node.NodeUpdateLogSearchRequest;
import com.heptanesia.gorealla.dto.node.NodeUpdateLogStatsDTO;
import com.heptanesia.gorealla.dto.node.NodeActivityTimelineDTO;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.exception.ServerErrorException;
import com.heptanesia.gorealla.model.NodeUpdateLog;
import com.heptanesia.gorealla.model.TreeNodes;
import com.heptanesia.gorealla.model.User;
import com.heptanesia.gorealla.repository.NodeUpdateLogRepository;
import com.heptanesia.gorealla.repository.TreeNodesRepository;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.service.NodeUpdateLogService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class NodeUpdateLogServiceImpl implements NodeUpdateLogService {
    
    private static final Logger logger = LoggerFactory.getLogger(NodeUpdateLogServiceImpl.class);
    
    @Autowired
    private NodeUpdateLogRepository nodeUpdateLogRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // ===== BASIC RETRIEVAL OPERATIONS =====
    
    @Override
    public NodeUpdateLogDTO getUpdateLogById(String logId) {
        logger.info("Fetching update log with ID: {}", logId);
        
        NodeUpdateLog log = nodeUpdateLogRepository.findById(logId)
                .filter(NodeUpdateLog::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeUpdateLog", logId));
        
        return mapEntityToDTO(log);
    }
    
    @Override
    public Page<NodeUpdateLogDTO> getUpdatesByNode(String nodeId, Pageable pageable) {
        logger.info("Fetching updates for node: {}", nodeId);
        
        List<NodeUpdateLog> logs = nodeUpdateLogRepository
                .findByRelatedNodeIdAndActiveFlagOrderByInsertDateDesc(nodeId, true);
        
        return convertListToPage(logs, pageable).map(this::mapEntityToDTO);
    }
    
    @Override
    public Page<NodeUpdateLogDTO> getUpdatesByEntity(String entityType, String entityId, Pageable pageable) {
        logger.info("Fetching updates for entity type: {}, ID: {}", entityType, entityId);
        
        List<NodeUpdateLog> logs = nodeUpdateLogRepository
                .findByEntityTypeAndEntityIdAndActiveFlagOrderByInsertDateDesc(entityType, entityId, true);
        
        return convertListToPage(logs, pageable).map(this::mapEntityToDTO);
    }
    
    @Override
    public Page<NodeUpdateLogDTO> getUpdatesByNodeAndEntityType(String nodeId, String entityType, Pageable pageable) {
        logger.info("Fetching updates for node: {} and entity type: {}", nodeId, entityType);
        
        List<NodeUpdateLog> logs = nodeUpdateLogRepository
                .findByRelatedNodeIdAndEntityTypeAndActiveFlagOrderByInsertDateDesc(nodeId, entityType, true);
        
        return convertListToPage(logs, pageable).map(this::mapEntityToDTO);
    }
    
    // ===== ADVANCED SEARCH =====
    
    @Override
    public Page<NodeUpdateLogDTO> searchUpdateLogs(NodeUpdateLogSearchRequest searchRequest, Pageable pageable) {
        logger.info("Searching update logs with filters");
        
        try {
            // Build dynamic query based on search criteria
            List<NodeUpdateLog> allLogs = nodeUpdateLogRepository
                    .findByRelatedNodeIdAndActiveFlagOrderByInsertDateDesc(null, true);
            
            // Apply filters
            List<NodeUpdateLog> filteredLogs = allLogs.stream()
                    .filter(log -> matchesSearchCriteria(log, searchRequest))
                    .collect(Collectors.toList());
            
            return convertListToPage(filteredLogs, pageable).map(this::mapEntityToDTO);
            
        } catch (Exception e) {
            logger.error("Error searching update logs", e);
            throw new ServerErrorException("Failed to search update logs");
        }
    }
    
    @Override
    public Page<NodeUpdateLogDTO> searchByDescription(String searchTerm, Pageable pageable) {
        logger.info("Searching updates by description: {}", searchTerm);
        
        List<NodeUpdateLog> logs = nodeUpdateLogRepository.searchByDescription(searchTerm, pageable);
        
        return convertListToPage(logs, pageable).map(this::mapEntityToDTO);
    }
    
    // ===== MAJOR UPDATES =====
    
    @Override
    public Page<NodeUpdateLogDTO> getMajorUpdatesByNode(String nodeId, Pageable pageable) {
        logger.info("Fetching major updates for node: {}", nodeId);
        
        List<NodeUpdateLog> logs = nodeUpdateLogRepository
                .findByRelatedNodeIdAndIsMajorUpdateAndActiveFlagOrderByInsertDateDesc(nodeId, true, true);
        
        return convertListToPage(logs, pageable).map(this::mapEntityToDTO);
    }
    
    @Override
    public Page<NodeUpdateLogDTO> getAllMajorUpdates(Pageable pageable) {
        logger.info("Fetching all major updates");
        
        return nodeUpdateLogRepository
                .findByIsMajorUpdateAndActiveFlagOrderByInsertDateDesc(true, true, pageable)
                .map(this::mapEntityToDTO);
    }
    
    @Override
    public List<NodeUpdateLogDTO> getRecentMajorUpdates(LocalDateTime afterDate) {
        logger.info("Fetching recent major updates after: {}", afterDate);
        
        return nodeUpdateLogRepository.findRecentMajorUpdates(afterDate)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    // ===== UPDATE TYPE SPECIFIC =====
    
    @Override
    public List<NodeUpdateLogDTO> getStatusChanges(String nodeId) {
        logger.info("Fetching status changes for node: {}", nodeId);
        
        return nodeUpdateLogRepository.findStatusChangesForNode(nodeId)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeUpdateLogDTO> getProgressUpdates(String nodeId) {
        logger.info("Fetching progress updates for node: {}", nodeId);
        
        return nodeUpdateLogRepository.findProgressUpdatesForNode(nodeId)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeUpdateLogDTO> getAssignmentChanges(String nodeId) {
        logger.info("Fetching assignment changes for node: {}", nodeId);
        
        return nodeUpdateLogRepository.findAssignmentChangesForNode(nodeId)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeUpdateLogDTO> getTaskUpdates(String nodeId) {
        logger.info("Fetching task updates for node: {}", nodeId);
        
        return nodeUpdateLogRepository.findTaskUpdatesForNode(nodeId)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeUpdateLogDTO> getNoteUpdates(String nodeId) {
        logger.info("Fetching note updates for node: {}", nodeId);
        
        return nodeUpdateLogRepository.findNoteUpdatesForNode(nodeId)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeUpdateLogDTO> getGalleryUpdates(String nodeId) {
        logger.info("Fetching gallery updates for node: {}", nodeId);
        
        return nodeUpdateLogRepository.findGalleryUpdatesForNode(nodeId)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeUpdateLogDTO> getChatUpdates(String nodeId) {
        logger.info("Fetching chat updates for node: {}", nodeId);
        
        return nodeUpdateLogRepository.findChatUpdatesForNode(nodeId)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    // ===== BATCH AND DATE RANGE =====
    
    @Override
    public List<NodeUpdateLogDTO> getUpdatesByBatch(String batchId) {
        logger.info("Fetching updates for batch: {}", batchId);
        
        return nodeUpdateLogRepository.findByBatchIdAndActiveFlagOrderByInsertDateDesc(batchId, true)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<NodeUpdateLogDTO> getUpdatesInDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        logger.info("Fetching updates between {} and {}", startDate, endDate);
        
        List<NodeUpdateLog> logs = nodeUpdateLogRepository.findUpdatesInDateRange(startDate, endDate);
        
        return convertListToPage(logs, pageable).map(this::mapEntityToDTO);
    }
    
    @Override
    public Page<NodeUpdateLogDTO> getUpdatesForNodes(List<String> nodeIds, Pageable pageable) {
        logger.info("Fetching updates for {} nodes", nodeIds.size());
        
        List<NodeUpdateLog> logs = nodeUpdateLogRepository.findUpdatesForNodes(nodeIds);
        
        return convertListToPage(logs, pageable).map(this::mapEntityToDTO);
    }
    
    // ===== USER ACTIVITY =====
    
    @Override
    public Page<NodeUpdateLogDTO> getUpdatesByUser(String userId, Pageable pageable) {
        logger.info("Fetching updates by user: {}", userId);
        
        List<NodeUpdateLog> logs = nodeUpdateLogRepository
                .findByInsertUserAndActiveFlagOrderByInsertDateDesc(userId, true);
        
        return convertListToPage(logs, pageable).map(this::mapEntityToDTO);
    }
    
    @Override
    public List<NodeUpdateLogDTO> getRecentUpdatesByUser(String userId, LocalDateTime afterDate) {
        logger.info("Fetching recent updates by user: {} after {}", userId, afterDate);
        
        return nodeUpdateLogRepository.findRecentUpdatesByUser(userId, afterDate)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }
    
    // ===== TIMELINE AND ACTIVITY VIEWS =====
    
    @Override
    public Page<NodeUpdateLogDTO> getNodeTimeline(String nodeId, Pageable pageable) {
        logger.info("Fetching complete timeline for node: {}", nodeId);
        
        return nodeUpdateLogRepository.getNodeTimeline(nodeId, pageable)
                .map(this::mapEntityToDTO);
    }
    
    @Override
    public Page<NodeUpdateLogDTO> getFilteredNodeTimeline(String nodeId, String entityType, 
                                                          Boolean isMajorUpdate, Pageable pageable) {
        logger.info("Fetching filtered timeline for node: {}", nodeId);
        
        return nodeUpdateLogRepository.getFilteredNodeTimeline(nodeId, entityType, isMajorUpdate, pageable)
                .map(this::mapEntityToDTO);
    }
    
    @Override
    public List<NodeActivityTimelineDTO> getActivityTimeline(String nodeId, LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Building activity timeline for node: {}", nodeId);
        
        try {
            // Get all updates for the node in date range
            List<NodeUpdateLog> updates;
            if (startDate != null && endDate != null) {
                updates = nodeUpdateLogRepository.findUpdatesInDateRange(startDate, endDate)
                        .stream()
                        .filter(log -> nodeId.equals(log.getRelatedNodeId()))
                        .collect(Collectors.toList());
            } else {
                updates = nodeUpdateLogRepository
                        .findByRelatedNodeIdAndActiveFlagOrderByInsertDateDesc(nodeId, true);
            }
            
            // Group by timeline categories
            return buildTimelineGroups(updates);
            
        } catch (Exception e) {
            logger.error("Error building activity timeline", e);
            throw new ServerErrorException("Failed to build activity timeline");
        }
    }
    
    @Override
    public List<NodeActivityTimelineDTO> getProjectActivityTimeline(String projectId, 
                                                                    LocalDateTime startDate, 
                                                                    LocalDateTime endDate) {
        logger.info("Building activity timeline for project: {}", projectId);
        
        try {
            // Get all nodes in the project
            List<TreeNodes> projectNodes = projectNodesRepository
                    .findByRootNodeRecCodeAndActiveFlag(projectId, true);
            
            List<String> nodeIds = projectNodes.stream()
                    .map(TreeNodes::getRecCode)
                    .collect(Collectors.toList());
            
            // Get all updates for these nodes
            List<NodeUpdateLog> updates = nodeUpdateLogRepository.findUpdatesForNodes(nodeIds);
            
            // Filter by date range if provided
            if (startDate != null && endDate != null) {
                updates = updates.stream()
                        .filter(log -> !log.getInsertDate().isBefore(startDate) && 
                                      !log.getInsertDate().isAfter(endDate))
                        .collect(Collectors.toList());
            }
            
            // Group by timeline categories
            return buildTimelineGroups(updates);
            
        } catch (Exception e) {
            logger.error("Error building project activity timeline", e);
            throw new ServerErrorException("Failed to build project activity timeline");
        }
    }
    
    @Override
    public Map<String, Map<String, Object>> getRecentActivitySummary(List<String> nodeIds, LocalDateTime afterDate) {
        logger.info("Getting recent activity summary for {} nodes", nodeIds.size());
        
        List<Object[]> results = nodeUpdateLogRepository.getRecentActivitySummary(nodeIds, afterDate);
        
        Map<String, Map<String, Object>> summary = new HashMap<>();
        for (Object[] result : results) {
            String nodeId = (String) result[0];
            Long updateCount = (Long) result[1];
            LocalDateTime lastUpdate = (LocalDateTime) result[2];
            
            Map<String, Object> nodeSummary = new HashMap<>();
            nodeSummary.put("updateCount", updateCount);
            nodeSummary.put("lastUpdate", lastUpdate);
            
            summary.put(nodeId, nodeSummary);
        }
        
        return summary;
    }
    
    // ===== STATISTICS AND ANALYTICS =====
    
    @Override
    public NodeUpdateLogStatsDTO getOverallStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Calculating overall statistics");
        
        NodeUpdateLogStatsDTO stats = new NodeUpdateLogStatsDTO();
        
        try {
            // Get all logs in date range
            List<NodeUpdateLog> allLogs;
            if (startDate != null && endDate != null) {
                allLogs = nodeUpdateLogRepository.findUpdatesInDateRange(startDate, endDate);
                stats.setPeriodStart(startDate);
                stats.setPeriodEnd(endDate);
            } else {
                allLogs = nodeUpdateLogRepository.findAll().stream()
                        .filter(NodeUpdateLog::getActiveFlag)
                        .collect(Collectors.toList());
            }
            
            // Calculate basic counts
            stats.setTotalUpdates((long) allLogs.size());
            stats.setMajorUpdates(allLogs.stream().filter(NodeUpdateLog::getIsMajorUpdate).count());
            stats.setMinorUpdates(stats.getTotalUpdates() - stats.getMajorUpdates());
            stats.setSystemGeneratedUpdates(allLogs.stream().filter(NodeUpdateLog::getIsSystemGenerated).count());
            stats.setManualUpdates(stats.getTotalUpdates() - stats.getSystemGeneratedUpdates());
            
            // Group by entity type
            stats.setUpdatesByEntityType(
                    allLogs.stream().collect(Collectors.groupingBy(
                            NodeUpdateLog::getEntityType, Collectors.counting()))
            );
            
            // Group by update type
            stats.setUpdatesByUpdateType(
                    allLogs.stream().collect(Collectors.groupingBy(
                            NodeUpdateLog::getUpdateType, Collectors.counting()))
            );
            
            // Group by category
            stats.setUpdatesByCategory(
                    allLogs.stream()
                            .filter(log -> log.getUpdateCategory() != null)
                            .collect(Collectors.groupingBy(
                                    NodeUpdateLog::getUpdateCategory, Collectors.counting()))
            );
            
            // Group by source
            stats.setUpdatesBySource(
                    allLogs.stream().collect(Collectors.groupingBy(
                            NodeUpdateLog::getUpdateSource, Collectors.counting()))
            );
            
            // Calculate time-based stats
            calculateTimeBasedStats(allLogs, stats);
            
            // Calculate averages
            if (startDate != null && endDate != null) {
                long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
                stats.setAverageUpdatesPerDay((double) stats.getTotalUpdates() / days);
            }
            
            return stats;
            
        } catch (Exception e) {
            logger.error("Error calculating overall statistics", e);
            throw new ServerErrorException("Failed to calculate statistics");
        }
    }
    
    @Override
    public NodeUpdateLogStatsDTO getNodeStatistics(String nodeId, LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Calculating statistics for node: {}", nodeId);
        
        List<NodeUpdateLog> nodeLogs = nodeUpdateLogRepository
                .findByRelatedNodeIdAndActiveFlagOrderByInsertDateDesc(nodeId, true);
        
        // Filter by date range if provided
        if (startDate != null && endDate != null) {
            nodeLogs = nodeLogs.stream()
                    .filter(log -> !log.getInsertDate().isBefore(startDate) && 
                                  !log.getInsertDate().isAfter(endDate))
                    .collect(Collectors.toList());
        }
        
        return calculateStatsFromLogs(nodeLogs, startDate, endDate);
    }
    
    @Override
    public NodeUpdateLogStatsDTO getProjectStatistics(String projectId, LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Calculating statistics for project: {}", projectId);
        
        // Get all nodes in the project
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        List<String> nodeIds = projectNodes.stream()
                .map(TreeNodes::getRecCode)
                .collect(Collectors.toList());
        
        // Get all updates for these nodes
        List<NodeUpdateLog> projectLogs = nodeUpdateLogRepository.findUpdatesForNodes(nodeIds);
        
        // Filter by date range if provided
        if (startDate != null && endDate != null) {
            projectLogs = projectLogs.stream()
                    .filter(log -> !log.getInsertDate().isBefore(startDate) && 
                                  !log.getInsertDate().isAfter(endDate))
                    .collect(Collectors.toList());
        }
        
        return calculateStatsFromLogs(projectLogs, startDate, endDate);
    }
    
    @Override
    public Map<String, Long> getUpdateCountsByEntityType() {
        logger.info("Getting update counts by entity type");
        
        List<Object[]> results = nodeUpdateLogRepository.countUpdatesByEntityType();
        
        Map<String, Long> counts = new HashMap<>();
        for (Object[] result : results) {
            String entityType = (String) result[0];
            Long count = (Long) result[1];
            counts.put(entityType, count);
        }
        
        return counts;
    }
    
    @Override
    public Map<String, Long> getUpdateCountsByUpdateType() {
        logger.info("Getting update counts by update type");
        
        List<Object[]> results = nodeUpdateLogRepository.countUpdatesByUpdateType();
        
        Map<String, Long> counts = new HashMap<>();
        for (Object[] result : results) {
            String updateType = (String) result[0];
            Long count = (Long) result[1];
            counts.put(updateType, count);
        }
        
        return counts;
    }
    
    @Override
    public Map<String, Long> getDailyUpdateStatistics(LocalDateTime startDate) {
        logger.info("Getting daily update statistics from: {}", startDate);
        
        List<Object[]> results = nodeUpdateLogRepository.getDailyUpdateStatistics(startDate);
        
        Map<String, Long> dailyStats = new LinkedHashMap<>();
        for (Object[] result : results) {
            String date = result[0].toString();
            String entityType = (String) result[1];
            Long count = (Long) result[2];
            
            String key = date + "_" + entityType;
            dailyStats.put(key, count);
        }
        
        return dailyStats;
    }
    
    @Override
    public Map<String, Long> getMostActiveUsers(LocalDateTime afterDate, int limit) {
        logger.info("Getting most active users since: {}", afterDate);
        
        Pageable pageable = PageRequest.of(0, limit);
        List<Object[]> results = nodeUpdateLogRepository.getMostActiveUsers(afterDate, pageable);
        
        Map<String, Long> activeUsers = new LinkedHashMap<>();
        for (Object[] result : results) {
            String userId = (String) result[0];
            Long count = (Long) result[1];
            activeUsers.put(userId, count);
        }
        
        return activeUsers;
    }
    
    @Override
    public Map<String, Long> getBusiestNodes(LocalDateTime afterDate, int limit) {
        logger.info("Getting busiest nodes since: {}", afterDate);
        
        Pageable pageable = PageRequest.of(0, limit);
        List<Object[]> results = nodeUpdateLogRepository.findBusiestNodes(afterDate, pageable);
        
        Map<String, Long> busiestNodes = new LinkedHashMap<>();
        for (Object[] result : results) {
            String nodeId = (String) result[0];
            Long count = (Long) result[1];
            busiestNodes.put(nodeId, count);
        }
        
        return busiestNodes;
    }
    
    @Override
    public Map<Integer, Long> getUpdateFrequencyByHour(LocalDateTime afterDate) {
        logger.info("Getting update frequency by hour since: {}", afterDate);
        
        List<Object[]> results = nodeUpdateLogRepository.getUpdateFrequencyByHour(afterDate);
        
        Map<Integer, Long> frequency = new TreeMap<>();
        for (Object[] result : results) {
            Integer hour = (Integer) result[0];
            Long count = (Long) result[1];
            frequency.put(hour, count);
        }
        
        return frequency;
    }
    
    @Override
    public List<Map<String, Object>> getEntitiesWithMostUpdates(LocalDateTime afterDate, int limit) {
        logger.info("Getting entities with most updates since: {}", afterDate);
        
        Pageable pageable = PageRequest.of(0, limit);
        List<Object[]> results = nodeUpdateLogRepository.findEntitiesWithMostUpdates(afterDate, pageable);
        
        List<Map<String, Object>> entities = new ArrayList<>();
        for (Object[] result : results) {
            Map<String, Object> entity = new HashMap<>();
            entity.put("entityType", result[0]);
            entity.put("entityId", result[1]);
            entity.put("updateCount", result[2]);
            entities.add(entity);
        }
        
        return entities;
    }
    
    // ===== HELPER METHODS =====
    
    /**
     * Map entity to DTO with all related information
     */
    private NodeUpdateLogDTO mapEntityToDTO(NodeUpdateLog entity) {
        NodeUpdateLogDTO dto = new NodeUpdateLogDTO();
        
        // Basic fields
        dto.setRecCode(entity.getRecCode());
        dto.setNodeId(entity.getNodeId());
        dto.setEntityType(entity.getEntityType());
        dto.setEntityId(entity.getEntityId());
        dto.setRelatedNodeId(entity.getRelatedNodeId());
        
        // Get node name
        if (entity.getNode() != null) {
            dto.setNodeName(entity.getNode().getNodeName());
        }
        if (entity.getRelatedNode() != null) {
            dto.setRelatedNodeName(entity.getRelatedNode().getNodeName());
        }
        
        // Update classification
        dto.setUpdateType(entity.getUpdateType());
        dto.setUpdateCategory(entity.getUpdateCategory());
        
        // Change tracking
        dto.setOldValue(entity.getOldValue());
        dto.setNewValue(entity.getNewValue());
        dto.setFieldsChanged(entity.getFieldsChanged());
        dto.setChangeDescription(entity.getChangeDescription());
        
        // Context
        dto.setUpdateReason(entity.getUpdateReason());
        dto.setUpdateSource(entity.getUpdateSource());
        dto.setBatchId(entity.getBatchId());
        
        // Progress tracking
        dto.setPreviousCompletionPercentage(entity.getPreviousCompletionPercentage());
        dto.setNewCompletionPercentage(entity.getNewCompletionPercentage());
        dto.setPreviousStatus(entity.getPreviousStatus());
        dto.setNewStatus(entity.getNewStatus());
        
        // Assignment tracking
        dto.setPreviousAssignee(entity.getPreviousAssignee());
        dto.setNewAssignee(entity.getNewAssignee());
        dto.setAssignmentType(entity.getAssignmentType());
        
        // Get assignee names
        if (entity.getPreviousAssignee() != null) {
            getUserName(entity.getPreviousAssignee()).ifPresent(dto::setPreviousAssigneeName);
        }
        if (entity.getNewAssignee() != null) {
            getUserName(entity.getNewAssignee()).ifPresent(dto::setNewAssigneeName);
        }
        
        // Metadata
        dto.setUpdateMetadata(entity.getUpdateMetadata());
        dto.setIsSystemGenerated(entity.getIsSystemGenerated());
        dto.setIsMajorUpdate(entity.getIsMajorUpdate());
        
        // Audit fields
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setActiveFlag(entity.getActiveFlag());
        
        // Get user name
        if (entity.getInsertUser() != null) {
            getUserName(entity.getInsertUser()).ifPresent(dto::setInsertUserName);
        }
        
        // Computed fields
        dto.setUpdateSummary(buildUpdateSummary(entity));
        dto.setTimeSinceUpdate(calculateTimeSince(entity.getInsertDate()));
        
        return dto;
    }
    
    /**
     * Get user name by ID
     */
    private Optional<String> getUserName(String userId) {
        try {
            return userRepository.findById(userId)
                    .map(User::getShortName);
        } catch (Exception e) {
            logger.warn("Could not fetch user name for ID: {}", userId);
            return Optional.empty();
        }
    }
    
    /**
     * Build update summary text
     */
    private String buildUpdateSummary(NodeUpdateLog log) {
        StringBuilder summary = new StringBuilder();
        
        if (log.getChangeDescription() != null && !log.getChangeDescription().isEmpty()) {
            return log.getChangeDescription();
        }
        
        // Build summary based on update type
        switch (log.getUpdateType()) {
            case "Status":
                if (log.getPreviousStatus() != null && log.getNewStatus() != null) {
                    summary.append("Status changed from ")
                            .append(log.getPreviousStatus())
                            .append(" to ")
                            .append(log.getNewStatus());
                }
                break;
            case "Progress":
                if (log.getNewCompletionPercentage() != null) {
                    summary.append("Progress updated to ")
                            .append(log.getNewCompletionPercentage())
                            .append("%");
                }
                break;
            case "Assignment":
                summary.append("Assignment modified");
                break;
            default:
                summary.append(log.getEntityType()).append(" ").append(log.getUpdateCategory());
        }
        
        return summary.toString();
    }
    
    /**
     * Calculate time since update
     */
    private String calculateTimeSince(LocalDateTime updateTime) {
        if (updateTime == null) {
            return "Unknown";
        }
        
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(updateTime, now);
        
        long minutes = duration.toMinutes();
        long hours = duration.toHours();
        long days = duration.toDays();
        
        if (minutes < 1) {
            return "Just now";
        } else if (minutes < 60) {
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        } else if (hours < 24) {
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (days < 7) {
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        } else if (days < 30) {
            long weeks = days / 7;
            return weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
        } else {
            long months = days / 30;
            return months + " month" + (months > 1 ? "s" : "") + " ago";
        }
    }
    
    /**
     * Check if log matches search criteria
     */
    private boolean matchesSearchCriteria(NodeUpdateLog log, NodeUpdateLogSearchRequest searchRequest) {
        // Node filters
        if (searchRequest.getNodeId() != null && !searchRequest.getNodeId().equals(log.getRelatedNodeId())) {
            return false;
        }
        
        if (searchRequest.getNodeIds() != null && !searchRequest.getNodeIds().isEmpty() &&
                !searchRequest.getNodeIds().contains(log.getRelatedNodeId())) {
            return false;
        }
        
        // Entity filters
        if (searchRequest.getEntityType() != null && !searchRequest.getEntityType().equals(log.getEntityType())) {
            return false;
        }
        
        if (searchRequest.getEntityTypes() != null && !searchRequest.getEntityTypes().isEmpty() &&
                !searchRequest.getEntityTypes().contains(log.getEntityType())) {
            return false;
        }
        
        // Update type filters
        if (searchRequest.getUpdateType() != null && !searchRequest.getUpdateType().equals(log.getUpdateType())) {
            return false;
        }
        
        if (searchRequest.getUpdateTypes() != null && !searchRequest.getUpdateTypes().isEmpty() &&
                !searchRequest.getUpdateTypes().contains(log.getUpdateType())) {
            return false;
        }
        
        // User filter
        if (searchRequest.getInsertUser() != null && !searchRequest.getInsertUser().equals(log.getInsertUser())) {
            return false;
        }
        
        // System/Major flags
        if (searchRequest.getIsSystemGenerated() != null && 
                !searchRequest.getIsSystemGenerated().equals(log.getIsSystemGenerated())) {
            return false;
        }
        
        if (searchRequest.getIsMajorUpdate() != null && 
                !searchRequest.getIsMajorUpdate().equals(log.getIsMajorUpdate())) {
            return false;
        }
        
        // Date range
        if (searchRequest.getStartDate() != null && log.getInsertDate().isBefore(searchRequest.getStartDate())) {
            return false;
        }
        
        if (searchRequest.getEndDate() != null && log.getInsertDate().isAfter(searchRequest.getEndDate())) {
            return false;
        }
        
        // Search term
        if (searchRequest.getSearchTerm() != null && !searchRequest.getSearchTerm().isEmpty()) {
            String searchTerm = searchRequest.getSearchTerm().toLowerCase();
            String description = log.getChangeDescription() != null ? log.getChangeDescription().toLowerCase() : "";
            if (!description.contains(searchTerm)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Build timeline groups from logs
     */
    private List<NodeActivityTimelineDTO> buildTimelineGroups(List<NodeUpdateLog> logs) {
        Map<String, NodeActivityTimelineDTO> timelineGroups = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (NodeUpdateLog log : logs) {
            String groupKey = determineTimelineGroup(log.getInsertDate(), now);
            
            NodeActivityTimelineDTO group = timelineGroups.computeIfAbsent(groupKey, k -> {
                NodeActivityTimelineDTO newGroup = new NodeActivityTimelineDTO();
                newGroup.setTimelineGroup(groupKey);
                newGroup.setTimelineDate(log.getInsertDate());
                newGroup.setActivities(new ArrayList<>());
                newGroup.setActiveUsers(new ArrayList<>());
                newGroup.setActiveUserNames(new ArrayList<>());
                
                // Initialize counters
                newGroup.setActivityCount(0);
                newGroup.setMajorUpdateCount(0);
                newGroup.setMinorUpdateCount(0);
                newGroup.setStatusChanges(0);
                newGroup.setProgressUpdates(0);
                newGroup.setAssignmentChanges(0);
                newGroup.setNoteUpdates(0);
                newGroup.setTaskUpdates(0);
                newGroup.setGalleryUpdates(0);
                
                return newGroup;
            });
            
            // Add activity to group
            NodeUpdateLogDTO dto = mapEntityToDTO(log);
            group.getActivities().add(dto);
            group.setActivityCount(group.getActivityCount() + 1);
            
            // Update counters
            if (log.getIsMajorUpdate()) {
                group.setMajorUpdateCount(group.getMajorUpdateCount() + 1);
            } else {
                group.setMinorUpdateCount(group.getMinorUpdateCount() + 1);
            }
            
            // Count by type
            if ("Status".equals(log.getUpdateType())) {
                group.setStatusChanges(group.getStatusChanges() + 1);
            } else if ("Progress".equals(log.getUpdateType())) {
                group.setProgressUpdates(group.getProgressUpdates() + 1);
            } else if ("Assignment".equals(log.getUpdateType())) {
                group.setAssignmentChanges(group.getAssignmentChanges() + 1);
            }
            
            // Count by entity type
            if ("NodeNote".equals(log.getEntityType())) {
                group.setNoteUpdates(group.getNoteUpdates() + 1);
            } else if ("NodeTask".equals(log.getEntityType())) {
                group.setTaskUpdates(group.getTaskUpdates() + 1);
            } else if ("NodeGallery".equals(log.getEntityType())) {
                group.setGalleryUpdates(group.getGalleryUpdates() + 1);
            }
            
            // Track users
            if (log.getInsertUser() != null && !group.getActiveUsers().contains(log.getInsertUser())) {
                group.getActiveUsers().add(log.getInsertUser());
                getUserName(log.getInsertUser()).ifPresent(name -> group.getActiveUserNames().add(name));
            }
            
            // Set node info if not set
            if (group.getNodeId() == null && log.getRelatedNode() != null) {
                group.setNodeId(log.getRelatedNodeId());
                group.setNodeName(log.getRelatedNode().getNodeName());
                
                if (log.getRelatedNode().getRootNode() != null) {
                    group.setProjectId(log.getRelatedNode().getRootNode().getRecCode());
                    group.setProjectName(log.getRelatedNode().getRootNode().getNodeName());
                }
            }
        }
        
        return new ArrayList<>(timelineGroups.values());
    }
    
    /**
     * Determine timeline group for a date
     */
    private String determineTimelineGroup(LocalDateTime date, LocalDateTime now) {
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime yesterdayStart = todayStart.minusDays(1);
        LocalDateTime weekStart = todayStart.minusDays(7);
        LocalDateTime monthStart = todayStart.minusDays(30);
        
        if (!date.isBefore(todayStart)) {
            return "TODAY";
        } else if (!date.isBefore(yesterdayStart)) {
            return "YESTERDAY";
        } else if (!date.isBefore(weekStart)) {
            return "THIS_WEEK";
        } else if (!date.isBefore(monthStart)) {
            return "THIS_MONTH";
        } else {
            return "OLDER";
        }
    }
    
    /**
     * Calculate statistics from a list of logs
     */
    private NodeUpdateLogStatsDTO calculateStatsFromLogs(List<NodeUpdateLog> logs, 
                                                         LocalDateTime startDate, 
                                                         LocalDateTime endDate) {
        NodeUpdateLogStatsDTO stats = new NodeUpdateLogStatsDTO();
        
        stats.setTotalUpdates((long) logs.size());
        stats.setPeriodStart(startDate);
        stats.setPeriodEnd(endDate);
        
        // Calculate basic counts
        stats.setMajorUpdates(logs.stream().filter(NodeUpdateLog::getIsMajorUpdate).count());
        stats.setMinorUpdates(stats.getTotalUpdates() - stats.getMajorUpdates());
        stats.setSystemGeneratedUpdates(logs.stream().filter(NodeUpdateLog::getIsSystemGenerated).count());
        stats.setManualUpdates(stats.getTotalUpdates() - stats.getSystemGeneratedUpdates());
        
        // Group by various dimensions
        stats.setUpdatesByEntityType(
                logs.stream().collect(Collectors.groupingBy(
                        NodeUpdateLog::getEntityType, Collectors.counting()))
        );
        
        stats.setUpdatesByUpdateType(
                logs.stream().collect(Collectors.groupingBy(
                        NodeUpdateLog::getUpdateType, Collectors.counting()))
        );
        
        stats.setUpdatesBySource(
                logs.stream().collect(Collectors.groupingBy(
                        NodeUpdateLog::getUpdateSource, Collectors.counting()))
        );
        
        // Calculate time-based stats
        calculateTimeBasedStats(logs, stats);
        
        return stats;
    }
    
    /**
     * Calculate time-based statistics
     */
    private void calculateTimeBasedStats(List<NodeUpdateLog> logs, NodeUpdateLogStatsDTO stats) {
        LocalDateTime now = LocalDateTime.now();
        
        // Recent activity counts
        LocalDateTime last24Hours = now.minusHours(24);
        LocalDateTime last7Days = now.minusDays(7);
        LocalDateTime last30Days = now.minusDays(30);
        
        stats.setUpdatesLast24Hours(
                logs.stream().filter(log -> !log.getInsertDate().isBefore(last24Hours)).count()
        );
        
        stats.setUpdatesLast7Days(
                logs.stream().filter(log -> !log.getInsertDate().isBefore(last7Days)).count()
        );
        
        stats.setUpdatesLast30Days(
                logs.stream().filter(log -> !log.getInsertDate().isBefore(last30Days)).count()
        );
        
        // Group by day
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        stats.setUpdatesByDay(
                logs.stream().collect(Collectors.groupingBy(
                        log -> log.getInsertDate().format(dayFormatter),
                        Collectors.counting()))
        );
        
        // Group by hour of day
        stats.setUpdatesByHourOfDay(
                logs.stream().collect(Collectors.groupingBy(
                        log -> log.getInsertDate().getHour(),
                        Collectors.counting()))
        );
    }
    
    /**
     * Convert JSON string to Map
     */
    @SuppressWarnings("unused")
	private Map<String, Object> convertJsonToMap(String json) {
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to map", e);
            return new HashMap<>();
        }
    }
    
    /**
     * Convert list to page
     */
    private <T> Page<T> convertListToPage(List<T> list, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        
        List<T> pageContent = list.subList(start, Math.min(end, list.size()));
        
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, list.size());
    }
}
