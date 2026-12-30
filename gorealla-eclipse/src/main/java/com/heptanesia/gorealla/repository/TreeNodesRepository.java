package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.TreeNodes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TreeNodesRepository extends JpaRepository<TreeNodes, String> {
	/**
	 * Find all nodes in project hierarchy (root node and all descendants)
	 */
	@Query("SELECT pn FROM TreeNodes pn WHERE " +
	       "(pn.recCode = :projectId OR pn.rootNode.recCode = :projectId) " +
	       "AND pn.activeFlag = :activeFlag " +
	       "ORDER BY pn.treeLevel ASC, pn.nodeName ASC")
	List<TreeNodes> findByProjectIdRecursive(@Param("projectId") String projectId, 
	                                            @Param("activeFlag") Boolean activeFlag);

	// Default method using activeFlag = true
	default List<TreeNodes> findByProjectIdRecursive(String projectId) {
	    return findByProjectIdRecursive(projectId, true);
	}

	/**
	 * Get project summary with aggregated statistics
	 */
	@Query("SELECT " +
	       "COUNT(pn) as totalNodes, " +
	       "SUM(CASE WHEN pn.status = 'Completed' THEN 1 ELSE 0 END) as completedNodes, " +
	       "SUM(CASE WHEN pn.status = 'In Progress' THEN 1 ELSE 0 END) as inProgressNodes, " +
	       "SUM(CASE WHEN pn.status = 'Not Started' THEN 1 ELSE 0 END) as notStartedNodes, " +
	       "AVG(pn.completionPercentage) as avgProgress, " +
	       "SUM(pn.budgetAmount) as totalBudget, " +
	       "SUM(pn.actualCost) as totalActualCost " +
	       "FROM TreeNodes pn " +
	       "WHERE (pn.recCode = :projectId OR pn.rootNode.recCode = :projectId) " +
	       "AND pn.activeFlag = :activeFlag")
	Object[] getProjectSummaryStats(@Param("projectId") String projectId, 
	                               @Param("activeFlag") Boolean activeFlag);

	/**
	 * Get nodes by hierarchy level
	 */
	@Query("SELECT pn FROM TreeNodes pn WHERE " +
	       "pn.rootNode.recCode = :projectId " +
	       "AND pn.treeLevel = :level " +
	       "AND pn.activeFlag = :activeFlag")
	List<TreeNodes> findByProjectAndLevel(@Param("projectId") String projectId,
	                                        @Param("level") Integer level,
	                                        @Param("activeFlag") Boolean activeFlag);

	/**
	 * Get nodes with budget variance above threshold
	 */
	@Query("SELECT pn FROM TreeNodes pn WHERE " +
	       "pn.rootNode.recCode = :projectId " +
	       "AND pn.budgetAmount IS NOT NULL " +
	       "AND pn.actualCost IS NOT NULL " +
	       "AND pn.activeFlag = :activeFlag " +
	       "AND ABS((pn.actualCost - pn.budgetAmount) / pn.budgetAmount * 100) > :varianceThreshold " +
	       "ORDER BY ABS((pn.actualCost - pn.budgetAmount) / pn.budgetAmount) DESC")
	List<TreeNodes> findNodesWithBudgetVariance(@Param("projectId") String projectId,
	                                              @Param("varianceThreshold") Double varianceThreshold,
	                                              @Param("activeFlag") Boolean activeFlag);

	/**
	 * Get delayed nodes (past end date and not completed)
	 */
	@Query("SELECT pn FROM TreeNodes pn WHERE " +
	       "pn.rootNode.recCode = :projectId " +
	       "AND pn.endDate IS NOT NULL " +
	       "AND pn.endDate < :currentDate " +
	       "AND pn.status != 'Completed' " +
	       "AND pn.activeFlag = :activeFlag " +
	       "ORDER BY pn.endDate ASC")
	List<TreeNodes> findDelayedNodes(@Param("projectId") String projectId,
	                                   @Param("currentDate") LocalDateTime currentDate,
	                                   @Param("activeFlag") Boolean activeFlag);
	
	/**
     * Select distinct node names for NLP (flexsearch)
     */
    @Query("SELECT DISTINCT pn.nodeName FROM TreeNodes pn " +
           "WHERE pn.activeFlag = :activeFlag " + 
    		"ORDER BY pn.nodeName")
    List<String> findDistinctNodeNames(@Param("activeFlag") Boolean activeFlag);
    
	/**
	 * Hierarchical search with multiple keywords using MySQL JSON functions
	 */
	@Query(value = "SELECT DISTINCT pn.* FROM TreeNodes pn " +
		       "WHERE pn.ActiveFlag = :activeFlag " +
		       "AND (:projectId IS NULL OR pn.RootNodeId = :projectId) " +
		       "AND (:nodeTypeId IS NULL OR pn.NodeTypeId = :nodeTypeId) " +
		       "AND (:status IS NULL OR pn.Status = :status) " +
		       "AND (:priority IS NULL OR pn.Priority = :priority) " +
		       "AND (:keywords IS NULL OR " +
		       "     (SELECT COUNT(DISTINCT keyword.value) FROM JSON_TABLE(:keywords, '$[*]' COLUMNS(value VARCHAR(255) PATH '$')) keyword " +
		       "      WHERE LOWER(pn.NodeName) LIKE LOWER(CONCAT('%', keyword.value, '%')) " +
		       "         OR EXISTS(SELECT 1 FROM JSON_TABLE(pn.TreePath, '$[*]' COLUMNS(nodeName VARCHAR(500) PATH '$.nodeName')) jt " +
		       "                   WHERE LOWER(jt.nodeName) LIKE LOWER(CONCAT('%', keyword.value, '%')))) = JSON_LENGTH(:keywords))",
		       countQuery = "SELECT COUNT(DISTINCT pn.RecCode) FROM TreeNodes pn " +
		                   "WHERE pn.ActiveFlag = :activeFlag " +
		                   "AND (:projectId IS NULL OR pn.RootNodeId = :projectId) " +
		                   "AND (:nodeTypeId IS NULL OR pn.NodeTypeId = :nodeTypeId) " +
		                   "AND (:status IS NULL OR pn.Status = :status) " +
		                   "AND (:priority IS NULL OR pn.Priority = :priority) " +
		                   "AND (:keywords IS NULL OR " +
		                   "     (SELECT COUNT(DISTINCT keyword.value) FROM JSON_TABLE(:keywords, '$[*]' COLUMNS(value VARCHAR(255) PATH '$')) keyword " +
		                   "      WHERE LOWER(pn.NodeName) LIKE LOWER(CONCAT('%', keyword.value, '%')) " +
		                   "         OR EXISTS(SELECT 1 FROM JSON_TABLE(pn.TreePath, '$[*]' COLUMNS(nodeName VARCHAR(500) PATH '$.nodeName')) jt " +
		                   "                   WHERE LOWER(jt.nodeName) LIKE LOWER(CONCAT('%', keyword.value, '%')))) = JSON_LENGTH(:keywords))",
		       nativeQuery = true)
		Page<TreeNodes> searchNodesWithKeywordsOptimized(
		        @Param("keywords") String keywordsJson,
		        @Param("projectId") String projectId,
		        @Param("nodeTypeId") String nodeTypeId,
		        @Param("status") String status,
		        @Param("priority") String priority,
		        @Param("activeFlag") Boolean activeFlag,
		        Pageable pageable);
	
	/**
	 * Update root node ID for all descendants
	 */
	@Modifying
	@Query("UPDATE TreeNodes pn SET pn.rootNode = :newRootNode, pn.updateDate = CURRENT_TIMESTAMP, pn.updateUser = :userId " +
	       "WHERE pn.recCode IN :nodeIds")
	void updateRootNodeForNodes(@Param("nodeIds") List<String> nodeIds, 
	                          @Param("newRootNode") TreeNodes newRootNode, 
	                          @Param("userId") String userId);

	/**
	 * Find all descendants of a node including the node itself
	 */
	@Query("SELECT pn FROM TreeNodes pn WHERE " +
	       "(pn.recCode = :nodeId OR pn.treePath LIKE CONCAT('%/', :nodeId, '/%')) " +
	       "AND pn.activeFlag = :activeFlag " +
	       "ORDER BY pn.treeLevel ASC")
	List<TreeNodes> findNodeAndDescendants(@Param("nodeId") String nodeId, 
	                                        @Param("activeFlag") Boolean activeFlag);
	
	/**
     * Enhanced search with multiple filters and optional joins
     */
    @Query("SELECT DISTINCT pn FROM TreeNodes pn " +
           "LEFT JOIN FETCH pn.nodeType nt " +
           "LEFT JOIN FETCH pn.treeCategory tc " +
           "LEFT JOIN FETCH pn.projectManager pm " +
           "WHERE pn.activeFlag = :activeFlag " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(pn.nodeName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(pn.nodeDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:projectId IS NULL OR pn.rootNode.recCode = :projectId) " +
           "AND (:nodeTypeId IS NULL OR pn.nodeType.recCode = :nodeTypeId) " +
           "AND (:status IS NULL OR pn.status = :status) " +
           "AND (:priority IS NULL OR pn.priority = :priority)")
    Page<TreeNodes> searchNodesWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("projectId") String projectId,
            @Param("nodeTypeId") String nodeTypeId,
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    /**
     * Batch save operations for bulk create
     */
    @Query(value = "INSERT INTO TreeNodes " +
           "(RecCode, NodeName, NodeDescription, ParentNodeId, NodeTypeId, TreeCategoryId, " +
           "NodeOrder, ProjectType, ProjectLocation, Currency, CompletionPercentage, " +
           "StartDate, EndDate, Status, Priority, BudgetAmount, CustomProperties, " +
           "IsRootNode, RootNodeId, InsertUser, InsertDate, ActiveFlag) " +
           "VALUES ?1", nativeQuery = true)
    @Modifying
    void batchInsertNodes(@Param("nodes") List<Object[]> nodeData);
    
    /**
     * Batch update completion percentage
     */
    @Modifying
    @Query("UPDATE TreeNodes pn SET pn.completionPercentage = :completion, pn.updateDate = CURRENT_TIMESTAMP " +
           "WHERE pn.recCode IN :nodeIds")
    void batchUpdateCompletionPercentage(@Param("nodeIds") List<String> nodeIds, 
                                        @Param("completion") BigDecimal completion);
    
    /**
     * Batch update status
     */
    @Modifying
    @Query("UPDATE TreeNodes pn SET pn.status = :status, pn.updateDate = CURRENT_TIMESTAMP " +
           "WHERE pn.recCode IN :nodeIds")
    void batchUpdateStatus(@Param("nodeIds") List<String> nodeIds, @Param("status") String status);
    
    /**
     * Batch update priority
     */
    @Modifying
    @Query("UPDATE TreeNodes pn SET pn.priority = :priority, pn.updateDate = CURRENT_TIMESTAMP " +
           "WHERE pn.recCode IN :nodeIds")
    void batchUpdatePriority(@Param("nodeIds") List<String> nodeIds, @Param("priority") String priority);
    
    /**
     * Batch soft delete
     */
    @Modifying
    @Query("UPDATE TreeNodes pn SET pn.activeFlag = false, pn.updateDate = CURRENT_TIMESTAMP, pn.updateUser = :userId " +
           "WHERE pn.recCode IN :nodeIds")
    void batchSoftDelete(@Param("nodeIds") List<String> nodeIds, @Param("userId") String userId);
    
    /**
     * Find nodes with children count
     */
    @Query("SELECT pn, COUNT(child) as childCount FROM TreeNodes pn " +
           "LEFT JOIN TreeNodes child ON child.parentNode.recCode = pn.recCode AND child.activeFlag = true " +
           "WHERE pn.activeFlag = :activeFlag " +
           "AND (:projectId IS NULL OR pn.rootNode.recCode = :projectId) " +
           "GROUP BY pn.recCode " +
           "HAVING COUNT(child) > 0")
    List<Object[]> findNodesWithChildrenCount(@Param("projectId") String projectId, 
                                             @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find orphan nodes (nodes with invalid parent references)
     */
    @Query("SELECT pn FROM TreeNodes pn " +
           "WHERE pn.activeFlag = :activeFlag " +
           "AND pn.parentNode IS NOT NULL " +
           "AND (pn.parentNode.activeFlag = false OR pn.parentNode.recCode NOT IN " +
           "     (SELECT p2.recCode FROM TreeNodes p2 WHERE p2.activeFlag = true))")
    List<TreeNodes> findOrphanNodes(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find nodes by tree level for hierarchy-based operations
     */
    @Query("SELECT pn FROM TreeNodes pn " +
           "WHERE pn.activeFlag = :activeFlag " +
           "AND pn.recCode IN :nodeIds " +
           "ORDER BY pn.treeLevel DESC")
    List<TreeNodes> findByNodeIdsOrderByTreeLevelDesc(@Param("nodeIds") List<String> nodeIds, 
                                                         @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get completion statistics by project
     */
    @Query("SELECT pn.status, COUNT(pn), AVG(pn.completionPercentage), SUM(pn.budgetAmount) " +
           "FROM TreeNodes pn " +
           "WHERE pn.rootNode.recCode = :projectId " +
           "AND pn.activeFlag = :activeFlag " +
           "GROUP BY pn.status")
    List<Object[]> getCompletionStatisticsByProject(@Param("projectId") String projectId, 
                                                   @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find nodes that can be deleted (no children, no dependencies)
     */
    @Query("SELECT pn FROM TreeNodes pn " +
           "WHERE pn.activeFlag = :activeFlag " +
           "AND pn.recCode IN :nodeIds " +
           "AND NOT EXISTS (SELECT 1 FROM TreeNodes child WHERE child.parentNode.recCode = pn.recCode AND child.activeFlag = true) " +
           "AND NOT EXISTS (SELECT 1 FROM NodeDependencies dep WHERE (dep.dependentNode.recCode = pn.recCode OR dep.prerequisiteNode.recCode = pn.recCode) AND dep.activeFlag = true)")
    List<TreeNodes> findDeletableNodes(@Param("nodeIds") List<String> nodeIds, 
                                         @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get maximum tree level for a project
     */
    @Query("SELECT COALESCE(MAX(pn.treeLevel), 0) FROM TreeNodes pn " +
           "WHERE pn.rootNode.recCode = :projectId AND pn.activeFlag = :activeFlag")
    Integer getMaxTreeLevelForProject(@Param("projectId") String projectId, 
                                     @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find nodes with specific completion range
     */
    @Query("SELECT pn FROM TreeNodes pn " +
           "WHERE pn.activeFlag = :activeFlag " +
           "AND (:projectId IS NULL OR pn.rootNode.recCode = :projectId) " +
           "AND pn.completionPercentage BETWEEN :minCompletion AND :maxCompletion")
    List<TreeNodes> findNodesByCompletionRange(@Param("projectId") String projectId,
                                                 @Param("minCompletion") BigDecimal minCompletion,
                                                 @Param("maxCompletion") BigDecimal maxCompletion,
                                                 @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Count nodes by status and project
     */
    @Query("SELECT pn.status, COUNT(pn) FROM TreeNodes pn " +
           "WHERE pn.rootNode.recCode = :projectId AND pn.activeFlag = :activeFlag " +
           "GROUP BY pn.status")
    List<Object[]> countNodesByStatusAndProject(@Param("projectId") String projectId, 
                                               @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Count nodes by type and project
     */
    @Query("SELECT nt.typeName, COUNT(pn) FROM TreeNodes pn " +
           "JOIN pn.nodeType nt " +
           "WHERE pn.rootNode.recCode = :projectId AND pn.activeFlag = :activeFlag " +
           "GROUP BY nt.typeName")
    List<Object[]> countNodesByTypeAndProject(@Param("projectId") String projectId, 
                                             @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Count nodes by priority and project
     */
    @Query("SELECT pn.priority, COUNT(pn) FROM TreeNodes pn " +
           "WHERE pn.rootNode.recCode = :projectId AND pn.activeFlag = :activeFlag " +
           "GROUP BY pn.priority")
    List<Object[]> countNodesByPriorityAndProject(@Param("projectId") String projectId, 
                                                 @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Update tree paths for bulk operations
     */
    @Modifying
    @Query("UPDATE TreeNodes pn SET pn.treePath = :treePath, pn.treeLevel = :treeLevel " +
           "WHERE pn.recCode = :nodeId")
    void updateTreePathAndLevel(@Param("nodeId") String nodeId, 
                               @Param("treePath") String treePath, 
                               @Param("treeLevel") Integer treeLevel);
    
    /**
     * Find nodes needing tree path update
     */
    @Query("SELECT pn FROM TreeNodes pn " +
           "WHERE pn.activeFlag = :activeFlag " +
           "AND (pn.treePath IS NULL OR pn.treeLevel IS NULL)")
    List<TreeNodes> findNodesNeedingTreePathUpdate(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get project summary statistics
     */
    @Query("SELECT " +
           "COUNT(pn) as totalNodes, " +
           "COUNT(CASE WHEN pn.status = 'Completed' THEN 1 END) as completedNodes, " +
           "COUNT(CASE WHEN pn.status = 'In Progress' THEN 1 END) as inProgressNodes, " +
           "COUNT(CASE WHEN pn.status = 'Not Started' THEN 1 END) as notStartedNodes, " +
           "AVG(pn.completionPercentage) as avgCompletion, " +
           "SUM(pn.budgetAmount) as totalBudget " +
           "FROM TreeNodes pn " +
           "WHERE pn.rootNode.recCode = :projectId AND pn.activeFlag = :activeFlag")
    Object[] getProjectSummaryStatistics(@Param("projectId") String projectId, 
                                        @Param("activeFlag") Boolean activeFlag);
	
    
    // Find root nodes (projects)
    Page<TreeNodes> findByIsRootNodeAndActiveFlag(Boolean isRootNode, Boolean activeFlag, Pageable pageable);
    
    // Find by tree category
    Page<TreeNodes> findByTreeCategoryRecCodeAndIsRootNodeAndActiveFlag(String treeCategoryId, Boolean isRootNode, Boolean activeFlag, Pageable pageable);
    
    // Find children of a node
    List<TreeNodes> findByParentNodeRecCodeAndActiveFlagOrderByNodeName(String parentNodeId, Boolean activeFlag);
    
    // Find by project manager
    Page<TreeNodes> findByProjectManagerRecCodeAndIsRootNodeAndActiveFlag(String projectManagerId, Boolean isRootNode, Boolean activeFlag, Pageable pageable);
    
    // Find nodes by status
    List<TreeNodes> findByRootNodeRecCodeAndStatusAndActiveFlag(String rootNodeId, String status, Boolean activeFlag);
    
    // Find all nodes by root node id
    List<TreeNodes> findByRootNodeRecCodeAndActiveFlag(String rootNodeId, Boolean activeFlag);
    
    // Search nodes
    @Query("SELECT pn FROM TreeNodes pn WHERE " +
           "(LOWER(pn.nodeName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(pn.nodeDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND pn.activeFlag = :activeFlag")
    Page<TreeNodes> searchNodes(@Param("searchTerm") String searchTerm, 
                                  @Param("activeFlag") Boolean activeFlag, 
                                  Pageable pageable);
    
    // Find nodes in tree path
    @Query("SELECT pn FROM TreeNodes pn WHERE pn.treePath LIKE CONCAT('%/', :nodeId, '/%') AND pn.activeFlag = :activeFlag")
    List<TreeNodes> findDescendants(@Param("nodeId") String nodeId, @Param("activeFlag") Boolean activeFlag);
    
    // Find ancestors
    @Query("SELECT pn FROM TreeNodes pn WHERE :treePath LIKE CONCAT('%/', pn.recCode, '/%') AND pn.activeFlag = :activeFlag ORDER BY pn.treeLevel")
    List<TreeNodes> findAncestors(@Param("treePath") String treePath, @Param("activeFlag") Boolean activeFlag);
    
    // Count children
    long countByParentNodeRecCodeAndActiveFlag(String parentNodeId, Boolean activeFlag);
    
    // Find by completion range
    @Query("SELECT pn FROM TreeNodes pn WHERE pn.rootNode.recCode = :rootNodeId " +
           "AND pn.completionPercentage BETWEEN :minCompletion AND :maxCompletion " +
           "AND pn.activeFlag = :activeFlag")
    List<TreeNodes> findByCompletionRange(@Param("rootNodeId") String rootNodeId,
                                            @Param("minCompletion") BigDecimal minCompletion,
                                            @Param("maxCompletion") BigDecimal maxCompletion,
                                            @Param("activeFlag") Boolean activeFlag);
    
    // Update completion percentage
    @Modifying
    @Query("UPDATE TreeNodes pn SET pn.completionPercentage = :completion WHERE pn.recCode = :nodeId")
    void updateCompletionPercentage(@Param("nodeId") String nodeId, @Param("completion") BigDecimal completion);
    
    // Find critical nodes (low completion, high priority)
    @Query("SELECT pn FROM TreeNodes pn WHERE pn.rootNode.recCode = :rootNodeId " +
           "AND pn.priority IN ('Urgent', 'High') " +
           "AND pn.completionPercentage < :threshold " +
           "AND pn.status NOT IN ('Completed', 'Cancelled') " +
           "AND pn.activeFlag = :activeFlag")
    List<TreeNodes> findCriticalNodes(@Param("rootNodeId") String rootNodeId,
                                        @Param("threshold") BigDecimal threshold,
                                        @Param("activeFlag") Boolean activeFlag);
    
    // Get node with specific properties
    @Query("SELECT pn FROM TreeNodes pn " +
           "LEFT JOIN FETCH pn.nodeType " +
           "LEFT JOIN FETCH pn.treeCategory " +
           "LEFT JOIN FETCH pn.projectManager " +
           "WHERE pn.recCode = :nodeId AND pn.activeFlag = :activeFlag")
    Optional<TreeNodes> findByIdWithDetails(@Param("nodeId") String nodeId, 
                                              @Param("activeFlag") Boolean activeFlag);
    
    // Check if node name exists at same level
    @Query("SELECT CASE WHEN COUNT(pn) > 0 THEN true ELSE false END FROM TreeNodes pn WHERE " +
           "pn.parentNode.recCode = :parentNodeId AND " +
           "LOWER(pn.nodeName) = LOWER(:nodeName) AND " +
           "pn.recCode != :excludeId AND " +
           "pn.activeFlag = true")
    boolean existsByParentAndName(@Param("parentNodeId") String parentNodeId,
                                  @Param("nodeName") String nodeName,
                                  @Param("excludeId") String excludeId);
}