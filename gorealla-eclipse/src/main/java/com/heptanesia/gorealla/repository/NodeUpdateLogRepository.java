package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeUpdateLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NodeUpdateLogRepository extends JpaRepository<NodeUpdateLog, String> {
	
	/**
	 * Count updates by project and date range
	 */
	@Query("SELECT COUNT(nul) FROM NodeUpdateLog nul " +
	       "WHERE nul.relatedNode.rootNode.recCode = :projectId " +
	       "AND nul.insertDate BETWEEN :startDate AND :endDate " +
	       "AND nul.activeFlag = true")
	int countByProjectIdAndDateRange(@Param("projectId") String projectId,
	                                 @Param("startDate") LocalDateTime startDate,
	                                 @Param("endDate") LocalDateTime endDate);

	/**
	 * Count distinct users who made updates in date range for a project
	 */
	@Query("SELECT COUNT(DISTINCT nul.insertUser) FROM NodeUpdateLog nul " +
	       "WHERE nul.relatedNode.rootNode.recCode = :projectId " +
	       "AND nul.insertDate BETWEEN :startDate AND :endDate " +
	       "AND nul.activeFlag = true")
	int countDistinctUsersByProjectAndDateRange(@Param("projectId") String projectId,
	                                            @Param("startDate") LocalDateTime startDate,
	                                            @Param("endDate") LocalDateTime endDate);

	/**
	 * Get activity timeline for a project with pagination
	 */
	@Query("SELECT nul FROM NodeUpdateLog nul " +
	       "WHERE nul.relatedNode.rootNode.recCode = :projectId " +
	       "AND (:startDate IS NULL OR nul.insertDate >= :startDate) " +
	       "AND (:endDate IS NULL OR nul.insertDate <= :endDate) " +
	       "AND nul.activeFlag = true " +
	       "ORDER BY nul.insertDate DESC")
	Page<NodeUpdateLog> findByProjectIdAndDateRange(@Param("projectId") String projectId,
	                                                @Param("startDate") LocalDateTime startDate,
	                                                @Param("endDate") LocalDateTime endDate,
	                                                Pageable pageable);

	/**
	 * Get updates for multiple nodes in a project
	 */
	@Query("SELECT nul FROM NodeUpdateLog nul " +
	       "WHERE nul.relatedNode.recCode IN :nodeIds " +
	       "AND nul.activeFlag = true " +
	       "ORDER BY nul.insertDate DESC")
	List<NodeUpdateLog> findByNodeIdsOrderByInsertDateDesc(@Param("nodeIds") List<String> nodeIds,
	                                                       Pageable pageable);

	/**
	 * Get update counts by node for a project
	 */
	@Query("SELECT nul.relatedNode.recCode, COUNT(nul) FROM NodeUpdateLog nul " +
	       "WHERE nul.relatedNode.rootNode.recCode = :projectId " +
	       "AND (:startDate IS NULL OR nul.insertDate >= :startDate) " +
	       "AND (:endDate IS NULL OR nul.insertDate <= :endDate) " +
	       "AND nul.activeFlag = true " +
	       "GROUP BY nul.relatedNode.recCode")
	List<Object[]> countUpdatesByNodeInProject(@Param("projectId") String projectId,
	                                          @Param("startDate") LocalDateTime startDate,
	                                          @Param("endDate") LocalDateTime endDate);
    
    // ===== BASIC QUERIES FOR ENHANCED STRUCTURE =====
    
    // Find updates by node (RelatedNodeId)
	@Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
		       "AND nul.activeFlag = :activeFlag ORDER BY nul.insertDate DESC")
	List<NodeUpdateLog> findByRelatedNodeIdAndActiveFlagOrderByInsertDateDesc(
		    @Param("nodeId") String nodeId, @Param("activeFlag") Boolean activeFlag);
    
    // Find updates by entity type and entity ID
    List<NodeUpdateLog> findByEntityTypeAndEntityIdAndActiveFlagOrderByInsertDateDesc(
        String entityType, String entityId, Boolean activeFlag);
    
    // Find updates by entity type for a specific node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
    	       "AND nul.entityType = :entityType AND nul.activeFlag = :activeFlag " +
    	       "ORDER BY nul.insertDate DESC")
	List<NodeUpdateLog> findByRelatedNodeIdAndEntityTypeAndActiveFlagOrderByInsertDateDesc(
	    @Param("nodeId") String nodeId, @Param("entityType") String entityType, @Param("activeFlag") Boolean activeFlag);

    
    // ===== MAJOR UPDATES =====
    
    // Find major updates for a node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
    	       "AND nul.isMajorUpdate = :isMajorUpdate AND nul.activeFlag = :activeFlag " +
    	       "ORDER BY nul.insertDate DESC")
	List<NodeUpdateLog> findByRelatedNodeIdAndIsMajorUpdateAndActiveFlagOrderByInsertDateDesc(
	    @Param("nodeId") String nodeId, @Param("isMajorUpdate") Boolean isMajorUpdate, @Param("activeFlag") Boolean activeFlag);

    
    // Find major updates across all nodes
    Page<NodeUpdateLog> findByIsMajorUpdateAndActiveFlagOrderByInsertDateDesc(
        Boolean isMajorUpdate, Boolean activeFlag, Pageable pageable);
    
    // Find recent major updates
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.isMajorUpdate = true " +
           "AND nul.insertDate >= :afterDate AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findRecentMajorUpdates(@Param("afterDate") LocalDateTime afterDate);
    
    // ===== UPDATE TYPES =====
    
    // Find updates by type
    List<NodeUpdateLog> findByUpdateTypeAndActiveFlagOrderByInsertDateDesc(
        String updateType, Boolean activeFlag);
    
    // Find updates by type and category
    List<NodeUpdateLog> findByUpdateTypeAndUpdateCategoryAndActiveFlagOrderByInsertDateDesc(
        String updateType, String updateCategory, Boolean activeFlag);
    
    // Find status changes for a node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
           "AND nul.updateType = 'Status' AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findStatusChangesForNode(@Param("nodeId") String nodeId);
    
    // Find progress updates for a node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
           "AND nul.updateType = 'Progress' AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findProgressUpdatesForNode(@Param("nodeId") String nodeId);
    
    // ===== BATCH OPERATIONS =====
    
    // Find updates by batch ID
    List<NodeUpdateLog> findByBatchIdAndActiveFlagOrderByInsertDateDesc(
        String batchId, Boolean activeFlag);
    
    // Find updates in date range
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.insertDate BETWEEN :startDate AND :endDate " +
           "AND nul.activeFlag = true ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findUpdatesInDateRange(@Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);
    
    // ===== NOTIFICATIONS SUPPORT =====
    
    // Find updates that haven't been processed for notifications
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.isMajorUpdate = true " +
           "AND nul.insertDate >= :afterDate AND nul.activeFlag = true " +
           "AND NOT EXISTS (SELECT nq FROM NotificationQueue nq WHERE nq.sourceId = nul.recCode) " +
           "ORDER BY nul.insertDate ASC")
    List<NodeUpdateLog> findUnprocessedMajorUpdates(@Param("afterDate") LocalDateTime afterDate);
    
    // Find updates by entity types that generate notifications
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.entityType IN :entityTypes " +
           "AND nul.isMajorUpdate = true AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findNotifiableUpdates(@Param("entityTypes") List<String> entityTypes, Pageable pageable);
    
    // ===== STATISTICS =====
    
    // Count updates by entity type
    @Query("SELECT nul.entityType, COUNT(nul) FROM NodeUpdateLog nul " +
           "WHERE nul.activeFlag = true GROUP BY nul.entityType")
    List<Object[]> countUpdatesByEntityType();
    
    // Count updates by update type
    @Query("SELECT nul.updateType, COUNT(nul) FROM NodeUpdateLog nul " +
           "WHERE nul.activeFlag = true GROUP BY nul.updateType")
    List<Object[]> countUpdatesByUpdateType();
    
    // Get daily update statistics
    @Query("SELECT DATE(nul.insertDate), nul.entityType, COUNT(nul) FROM NodeUpdateLog nul " +
           "WHERE nul.insertDate >= :startDate AND nul.activeFlag = true " +
           "GROUP BY DATE(nul.insertDate), nul.entityType " +
           "ORDER BY DATE(nul.insertDate) DESC")
    List<Object[]> getDailyUpdateStatistics(@Param("startDate") LocalDateTime startDate);
    
    // ===== USER ACTIVITY =====
    
    // Find updates by user
    List<NodeUpdateLog> findByInsertUserAndActiveFlagOrderByInsertDateDesc(
        String userId, Boolean activeFlag);
    
    // Find recent updates by user
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.insertUser = :userId " +
           "AND nul.insertDate >= :afterDate AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findRecentUpdatesByUser(@Param("userId") String userId,
                                               @Param("afterDate") LocalDateTime afterDate);
    
    // Get most active users
    @Query("SELECT nul.insertUser, COUNT(nul) as updateCount FROM NodeUpdateLog nul " +
           "WHERE nul.insertDate >= :afterDate AND nul.activeFlag = true " +
           "GROUP BY nul.insertUser ORDER BY updateCount DESC")
    List<Object[]> getMostActiveUsers(@Param("afterDate") LocalDateTime afterDate, Pageable pageable);
    
    // ===== SEARCH =====
    
    // Search updates by description
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE " +
           "LOWER(nul.changeDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND nul.activeFlag = true ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> searchByDescription(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    // Find updates for multiple nodes
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode IN :nodeIds " +
           "AND nul.activeFlag = true ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findUpdatesForNodes(@Param("nodeIds") List<String> nodeIds);
    
    // ===== NODE ACTIVITY TIMELINE =====
    
    // Get complete timeline for a node (all entity types)
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
           "AND nul.activeFlag = true ORDER BY nul.insertDate DESC")
    Page<NodeUpdateLog> getNodeTimeline(@Param("nodeId") String nodeId, Pageable pageable);
    
    // Get filtered timeline for a node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
           "AND (:entityType IS NULL OR nul.entityType = :entityType) " +
           "AND (:isMajorUpdate IS NULL OR nul.isMajorUpdate = :isMajorUpdate) " +
           "AND nul.activeFlag = true ORDER BY nul.insertDate DESC")
    Page<NodeUpdateLog> getFilteredNodeTimeline(@Param("nodeId") String nodeId,
                                               @Param("entityType") String entityType,
                                               @Param("isMajorUpdate") Boolean isMajorUpdate,
                                               Pageable pageable);
    
    // Get recent activity summary for multiple nodes
    @Query("SELECT nul.relatedNode.recCode, COUNT(nul), MAX(nul.insertDate) FROM NodeUpdateLog nul " +
           "WHERE nul.relatedNode.recCode IN :nodeIds AND nul.insertDate >= :afterDate " +
           "AND nul.activeFlag = true GROUP BY nul.relatedNode.recCode")
    List<Object[]> getRecentActivitySummary(@Param("nodeIds") List<String> nodeIds,
                                           @Param("afterDate") LocalDateTime afterDate);
    
    // ===== SPECIFIC ENTITY TRACKING =====
    
    // Find task-related updates for a node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
           "AND nul.entityType = 'NodeTask' AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findTaskUpdatesForNode(@Param("nodeId") String nodeId);
    
    // Find assignment changes for a node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
           "AND nul.entityType = 'NodeAssignment' AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findAssignmentChangesForNode(@Param("nodeId") String nodeId);
    
    // Find note updates for a node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
           "AND nul.entityType = 'NodeNote' AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findNoteUpdatesForNode(@Param("nodeId") String nodeId);
    
    // Find gallery updates for a node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
           "AND nul.entityType = 'NodeGallery' AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findGalleryUpdatesForNode(@Param("nodeId") String nodeId);
    
    // Find chat updates for a node
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode = :nodeId " +
           "AND nul.entityType = 'ChatMessage' AND nul.activeFlag = true " +
           "ORDER BY nul.insertDate DESC")
    List<NodeUpdateLog> findChatUpdatesForNode(@Param("nodeId") String nodeId);
    
    // ===== PERFORMANCE AND ANALYTICS =====
    
    // Find busiest nodes (most updates)
    @Query("SELECT nul.relatedNode.recCode, COUNT(nul) as updateCount FROM NodeUpdateLog nul " +
           "WHERE nul.insertDate >= :afterDate AND nul.activeFlag = true " +
           "GROUP BY nul.relatedNode.recCode ORDER BY updateCount DESC")
    List<Object[]> findBusiestNodes(@Param("afterDate") LocalDateTime afterDate, Pageable pageable);
    
    // Get update frequency by hour of day
    @Query("SELECT HOUR(nul.insertDate), COUNT(nul) FROM NodeUpdateLog nul " +
           "WHERE nul.insertDate >= :afterDate AND nul.activeFlag = true " +
           "GROUP BY HOUR(nul.insertDate) ORDER BY HOUR(nul.insertDate)")
    List<Object[]> getUpdateFrequencyByHour(@Param("afterDate") LocalDateTime afterDate);
    
    // Find entities with most updates
    @Query("SELECT nul.entityType, nul.entityId, COUNT(nul) as updateCount FROM NodeUpdateLog nul " +
           "WHERE nul.insertDate >= :afterDate AND nul.activeFlag = true " +
           "GROUP BY nul.entityType, nul.entityId ORDER BY updateCount DESC")
    List<Object[]> findEntitiesWithMostUpdates(@Param("afterDate") LocalDateTime afterDate, Pageable pageable);
    
    // ===== CLEANUP AND MAINTENANCE =====
    
    // Find old updates for archival
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.insertDate < :cutoffDate " +
           "AND nul.activeFlag = true ORDER BY nul.insertDate ASC")
    List<NodeUpdateLog> findOldUpdatesForArchival(@Param("cutoffDate") LocalDateTime cutoffDate, Pageable pageable);
    
    // Count updates older than specified date
    @Query("SELECT COUNT(nul) FROM NodeUpdateLog nul WHERE nul.insertDate < :cutoffDate " +
           "AND nul.activeFlag = true")
    long countOldUpdates(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Find updates for inactive entities (may need cleanup)
    @Query("SELECT nul FROM NodeUpdateLog nul WHERE nul.relatedNode.recCode IN " +
           "(SELECT pn.recCode FROM TreeNodes pn WHERE pn.activeFlag = false) " +
           "AND nul.activeFlag = true")
    List<NodeUpdateLog> findUpdatesForInactiveNodes();
}