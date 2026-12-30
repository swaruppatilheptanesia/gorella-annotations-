package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.node.NodeUpdateLogDTO;
import com.heptanesia.gorealla.dto.node.NodeUpdateLogSearchRequest;
import com.heptanesia.gorealla.dto.node.NodeUpdateLogStatsDTO;
import com.heptanesia.gorealla.dto.node.NodeActivityTimelineDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface NodeUpdateLogService {
    
    // ===== BASIC RETRIEVAL OPERATIONS =====
    
    /**
     * Get update log by ID
     * @param logId Update log ID
     * @return NodeUpdateLogDTO
     */
    NodeUpdateLogDTO getUpdateLogById(String logId);
    
    /**
     * Get all updates for a specific node
     * @param nodeId Node ID
     * @param pageable Pagination parameters
     * @return Page of update logs
     */
    Page<NodeUpdateLogDTO> getUpdatesByNode(String nodeId, Pageable pageable);
    
    /**
     * Get all updates for a specific entity
     * @param entityType Entity type (TreeNode, NodeTask, NodeNote, etc.)
     * @param entityId Entity ID
     * @param pageable Pagination parameters
     * @return Page of update logs
     */
    Page<NodeUpdateLogDTO> getUpdatesByEntity(String entityType, String entityId, Pageable pageable);
    
    /**
     * Get updates by entity type for a specific node
     * @param nodeId Node ID
     * @param entityType Entity type
     * @param pageable Pagination parameters
     * @return Page of update logs
     */
    Page<NodeUpdateLogDTO> getUpdatesByNodeAndEntityType(String nodeId, String entityType, Pageable pageable);
    
    // ===== ADVANCED SEARCH =====
    
    /**
     * Search updates with multiple filters
     * @param searchRequest Search criteria
     * @param pageable Pagination parameters
     * @return Page of filtered update logs
     */
    Page<NodeUpdateLogDTO> searchUpdateLogs(NodeUpdateLogSearchRequest searchRequest, Pageable pageable);
    
    /**
     * Search updates by description/content
     * @param searchTerm Search term
     * @param pageable Pagination parameters
     * @return Page of matching update logs
     */
    Page<NodeUpdateLogDTO> searchByDescription(String searchTerm, Pageable pageable);
    
    // ===== MAJOR UPDATES =====
    
    /**
     * Get major updates for a node
     * @param nodeId Node ID
     * @param pageable Pagination parameters
     * @return Page of major update logs
     */
    Page<NodeUpdateLogDTO> getMajorUpdatesByNode(String nodeId, Pageable pageable);
    
    /**
     * Get all major updates across the system
     * @param pageable Pagination parameters
     * @return Page of major update logs
     */
    Page<NodeUpdateLogDTO> getAllMajorUpdates(Pageable pageable);
    
    /**
     * Get recent major updates within a time period
     * @param afterDate Start date
     * @return List of major updates
     */
    List<NodeUpdateLogDTO> getRecentMajorUpdates(LocalDateTime afterDate);
    
    // ===== UPDATE TYPE SPECIFIC =====
    
    /**
     * Get status changes for a node
     * @param nodeId Node ID
     * @return List of status change logs
     */
    List<NodeUpdateLogDTO> getStatusChanges(String nodeId);
    
    /**
     * Get progress updates for a node
     * @param nodeId Node ID
     * @return List of progress update logs
     */
    List<NodeUpdateLogDTO> getProgressUpdates(String nodeId);
    
    /**
     * Get assignment changes for a node
     * @param nodeId Node ID
     * @return List of assignment change logs
     */
    List<NodeUpdateLogDTO> getAssignmentChanges(String nodeId);
    
    /**
     * Get task updates for a node
     * @param nodeId Node ID
     * @return List of task update logs
     */
    List<NodeUpdateLogDTO> getTaskUpdates(String nodeId);
    
    /**
     * Get note updates for a node
     * @param nodeId Node ID
     * @return List of note update logs
     */
    List<NodeUpdateLogDTO> getNoteUpdates(String nodeId);
    
    /**
     * Get gallery updates for a node
     * @param nodeId Node ID
     * @return List of gallery update logs
     */
    List<NodeUpdateLogDTO> getGalleryUpdates(String nodeId);
    
    /**
     * Get chat updates for a node
     * @param nodeId Node ID
     * @return List of chat update logs
     */
    List<NodeUpdateLogDTO> getChatUpdates(String nodeId);
    
    // ===== BATCH AND DATE RANGE =====
    
    /**
     * Get updates by batch ID
     * @param batchId Batch ID
     * @return List of updates in the batch
     */
    List<NodeUpdateLogDTO> getUpdatesByBatch(String batchId);
    
    /**
     * Get updates within a date range
     * @param startDate Start date
     * @param endDate End date
     * @param pageable Pagination parameters
     * @return Page of updates in date range
     */
    Page<NodeUpdateLogDTO> getUpdatesInDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Get updates for multiple nodes
     * @param nodeIds List of node IDs
     * @param pageable Pagination parameters
     * @return Page of updates for specified nodes
     */
    Page<NodeUpdateLogDTO> getUpdatesForNodes(List<String> nodeIds, Pageable pageable);
    
    // ===== USER ACTIVITY =====
    
    /**
     * Get updates by user
     * @param userId User ID
     * @param pageable Pagination parameters
     * @return Page of updates by user
     */
    Page<NodeUpdateLogDTO> getUpdatesByUser(String userId, Pageable pageable);
    
    /**
     * Get recent updates by user
     * @param userId User ID
     * @param afterDate Start date
     * @return List of recent updates by user
     */
    List<NodeUpdateLogDTO> getRecentUpdatesByUser(String userId, LocalDateTime afterDate);
    
    // ===== TIMELINE AND ACTIVITY VIEWS =====
    
    /**
     * Get complete timeline for a node
     * @param nodeId Node ID
     * @param pageable Pagination parameters
     * @return Page of timeline activities
     */
    Page<NodeUpdateLogDTO> getNodeTimeline(String nodeId, Pageable pageable);
    
    /**
     * Get filtered timeline for a node
     * @param nodeId Node ID
     * @param entityType Filter by entity type (optional)
     * @param isMajorUpdate Filter by major updates (optional)
     * @param pageable Pagination parameters
     * @return Page of filtered timeline activities
     */
    Page<NodeUpdateLogDTO> getFilteredNodeTimeline(String nodeId, String entityType, 
                                                    Boolean isMajorUpdate, Pageable pageable);
    
    /**
     * Get activity timeline grouped by date
     * @param nodeId Node ID
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @return List of timeline groups
     */
    List<NodeActivityTimelineDTO> getActivityTimeline(String nodeId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get activity timeline for a project (all nodes)
     * @param projectId Project/Root node ID
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @return List of timeline groups for project
     */
    List<NodeActivityTimelineDTO> getProjectActivityTimeline(String projectId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get recent activity summary for multiple nodes
     * @param nodeIds List of node IDs
     * @param afterDate Start date
     * @return Map of nodeId to activity summary
     */
    Map<String, Map<String, Object>> getRecentActivitySummary(List<String> nodeIds, LocalDateTime afterDate);
    
    // ===== STATISTICS AND ANALYTICS =====
    
    /**
     * Get overall statistics for update logs
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @return Statistics DTO
     */
    NodeUpdateLogStatsDTO getOverallStatistics(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get statistics for a specific node
     * @param nodeId Node ID
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @return Statistics DTO for node
     */
    NodeUpdateLogStatsDTO getNodeStatistics(String nodeId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get statistics for a project
     * @param projectId Project/Root node ID
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @return Statistics DTO for project
     */
    NodeUpdateLogStatsDTO getProjectStatistics(String projectId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get update count by entity type
     * @return Map of entity type to count
     */
    Map<String, Long> getUpdateCountsByEntityType();
    
    /**
     * Get update counts by update type
     * @return Map of update type to count
     */
    Map<String, Long> getUpdateCountsByUpdateType();
    
    /**
     * Get daily update statistics
     * @param startDate Start date
     * @return Map of date to update count
     */
    Map<String, Long> getDailyUpdateStatistics(LocalDateTime startDate);
    
    /**
     * Get most active users
     * @param afterDate Start date
     * @param limit Number of users to return
     * @return Map of user ID to update count
     */
    Map<String, Long> getMostActiveUsers(LocalDateTime afterDate, int limit);
    
    /**
     * Get busiest nodes (most updates)
     * @param afterDate Start date
     * @param limit Number of nodes to return
     * @return Map of node ID to update count
     */
    Map<String, Long> getBusiestNodes(LocalDateTime afterDate, int limit);
    
    /**
     * Get update frequency by hour of day
     * @param afterDate Start date
     * @return Map of hour (0-23) to update count
     */
    Map<Integer, Long> getUpdateFrequencyByHour(LocalDateTime afterDate);
    
    /**
     * Get entities with most updates
     * @param afterDate Start date
     * @param limit Number of entities to return
     * @return List of entity summaries
     */
    List<Map<String, Object>> getEntitiesWithMostUpdates(LocalDateTime afterDate, int limit);
}
