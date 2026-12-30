package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.ApprovalWorkflows;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalWorkflowsRepository extends JpaRepository<ApprovalWorkflows, String> {
    
    // Basic queries - matches pattern from IndentsServiceImpl usage
    Optional<ApprovalWorkflows> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    List<ApprovalWorkflows> findByActiveFlagOrderByPriorityDescWorkflowNameAsc(Boolean activeFlag);
    
    Page<ApprovalWorkflows> findByActiveFlagOrderByPriorityDescWorkflowNameAsc(Boolean activeFlag, Pageable pageable);
    
    // Workflow name queries
    Optional<ApprovalWorkflows> findByWorkflowNameAndActiveFlag(String workflowName, Boolean activeFlag);
    
    // Workflow type queries
    List<ApprovalWorkflows> findByWorkflowTypeAndActiveFlag(String workflowType, Boolean activeFlag);
    
    List<ApprovalWorkflows> findByWorkflowTypeAndActiveFlagOrderByPriorityDesc(String workflowType, Boolean activeFlag);
    
    Page<ApprovalWorkflows> findByWorkflowTypeAndActiveFlag(String workflowType, Boolean activeFlag, Pageable pageable);
    
    // Default workflow queries
    List<ApprovalWorkflows> findByIsDefaultAndActiveFlag(Boolean isDefault, Boolean activeFlag);
    
    Optional<ApprovalWorkflows> findByWorkflowTypeAndIsDefaultAndActiveFlag(String workflowType, Boolean isDefault, Boolean activeFlag);
    
    // Active status queries
    List<ApprovalWorkflows> findByIsActiveAndActiveFlag(Boolean isActive, Boolean activeFlag);
    
    // Priority-based queries
    List<ApprovalWorkflows> findByPriorityGreaterThanAndActiveFlagOrderByPriorityDesc(Integer priority, Boolean activeFlag);
    
    List<ApprovalWorkflows> findByWorkflowTypeAndPriorityGreaterThanAndActiveFlagOrderByPriorityDesc(
            String workflowType, Integer priority, Boolean activeFlag);
    
    // Search queries
    @Query("SELECT aw FROM ApprovalWorkflows aw WHERE " +
           "aw.activeFlag = :activeFlag AND " +
           "(:searchTerm IS NULL OR :searchTerm = '' OR " +
           "LOWER(aw.workflowName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(aw.workflowDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(aw.workflowType) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<ApprovalWorkflows> searchWorkflows(@Param("searchTerm") String searchTerm, 
                                          @Param("activeFlag") Boolean activeFlag, 
                                          Pageable pageable);
    
    @Query("SELECT aw FROM ApprovalWorkflows aw WHERE " +
           "aw.activeFlag = :activeFlag AND " +
           "(:workflowType IS NULL OR aw.workflowType = :workflowType) AND " +
           "(:isActive IS NULL OR aw.isActive = :isActive) AND " +
           "(:isDefault IS NULL OR aw.isDefault = :isDefault) AND " +
           "(:minPriority IS NULL OR aw.priority >= :minPriority) AND " +
           "(:maxPriority IS NULL OR aw.priority <= :maxPriority)")
    Page<ApprovalWorkflows> findWorkflowsWithFilters(
            @Param("workflowType") String workflowType,
            @Param("isActive") Boolean isActive,
            @Param("isDefault") Boolean isDefault,
            @Param("minPriority") Integer minPriority,
            @Param("maxPriority") Integer maxPriority,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Workflow evaluation queries for matching conditions
    @Query("SELECT aw FROM ApprovalWorkflows aw WHERE " +
           "aw.workflowType = :workflowType AND " +
           "aw.isActive = true AND " +
           "aw.activeFlag = true " +
           "ORDER BY aw.priority DESC, aw.workflowName ASC")
    List<ApprovalWorkflows> findActiveWorkflowsByTypeOrderedByPriority(@Param("workflowType") String workflowType);
    
    // Statistics queries
    @Query("SELECT aw.workflowType, COUNT(aw) FROM ApprovalWorkflows aw WHERE " +
           "aw.activeFlag = :activeFlag " +
           "GROUP BY aw.workflowType")
    List<Object[]> getWorkflowTypeStatistics(@Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT aw.isActive, COUNT(aw) FROM ApprovalWorkflows aw WHERE " +
           "aw.activeFlag = :activeFlag " +
           "GROUP BY aw.isActive")
    List<Object[]> getWorkflowStatusStatistics(@Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT COUNT(aw) FROM ApprovalWorkflows aw WHERE " +
           "aw.workflowType = :workflowType AND " +
           "aw.isActive = true AND " +
           "aw.activeFlag = :activeFlag")
    Long countActiveWorkflowsByType(@Param("workflowType") String workflowType, 
                                   @Param("activeFlag") Boolean activeFlag);
    
    // Update queries
    @Modifying
    @Query("UPDATE ApprovalWorkflows aw SET aw.isActive = :isActive, " +
           "aw.updateUser = :updateUser, " +
           "aw.updateDate = CURRENT_TIMESTAMP " +
           "WHERE aw.recCode = :workflowId")
    int updateWorkflowStatus(@Param("workflowId") String workflowId,
                           @Param("isActive") Boolean isActive,
                           @Param("updateUser") String updateUser);
    
    @Modifying
    @Query("UPDATE ApprovalWorkflows aw SET aw.isDefault = false, " +
           "aw.updateUser = :updateUser, " +
           "aw.updateDate = CURRENT_TIMESTAMP " +
           "WHERE aw.workflowType = :workflowType AND aw.isDefault = true")
    int clearDefaultWorkflowsForType(@Param("workflowType") String workflowType,
                                   @Param("updateUser") String updateUser);
    
    @Modifying
    @Query("UPDATE ApprovalWorkflows aw SET aw.isDefault = true, " +
           "aw.updateUser = :updateUser, " +
           "aw.updateDate = CURRENT_TIMESTAMP " +
           "WHERE aw.recCode = :workflowId")
    int setAsDefaultWorkflow(@Param("workflowId") String workflowId,
                           @Param("updateUser") String updateUser);
    
    @Modifying
    @Query("UPDATE ApprovalWorkflows aw SET aw.priority = :priority, " +
           "aw.updateUser = :updateUser, " +
           "aw.updateDate = CURRENT_TIMESTAMP " +
           "WHERE aw.recCode = :workflowId")
    int updateWorkflowPriority(@Param("workflowId") String workflowId,
                             @Param("priority") Integer priority,
                             @Param("updateUser") String updateUser);
    
    // Bulk operations
    @Modifying
    @Query("UPDATE ApprovalWorkflows aw SET aw.isActive = :isActive, " +
           "aw.updateUser = :updateUser, " +
           "aw.updateDate = CURRENT_TIMESTAMP " +
           "WHERE aw.workflowType = :workflowType AND aw.activeFlag = :activeFlag")
    int updateWorkflowStatusByType(@Param("workflowType") String workflowType,
                                 @Param("isActive") Boolean isActive,
                                 @Param("activeFlag") Boolean activeFlag,
                                 @Param("updateUser") String updateUser);
    
    @Modifying
    @Query("UPDATE ApprovalWorkflows aw SET aw.activeFlag = false, " +
           "aw.updateUser = :updateUser, " +
           "aw.updateDate = CURRENT_TIMESTAMP " +
           "WHERE aw.recCode IN :workflowIds")
    int bulkDeleteWorkflows(@Param("workflowIds") List<String> workflowIds,
                          @Param("updateUser") String updateUser);
    
    // Usage tracking queries (for workflows referenced by other entities)
    @Query(value = "SELECT COUNT(*) FROM Indents i WHERE i.ApprovalWorkflowId = :workflowId AND i.ActiveFlag = 1", 
           nativeQuery = true)
    Long countIndentsUsingWorkflow(@Param("workflowId") String workflowId);
    
    @Query(value = "SELECT COUNT(*) FROM (" +
                   "SELECT ApprovalWorkflowId FROM Indents WHERE ApprovalWorkflowId = :workflowId AND ActiveFlag = 1 " +
                   "UNION ALL " +
                   "SELECT ApprovalWorkflowId FROM RFQs WHERE ApprovalWorkflowId = :workflowId AND ActiveFlag = 1" +
                   ") AS usage_count", 
           nativeQuery = true)
    Long countTotalUsageOfWorkflow(@Param("workflowId") String workflowId);
    
    // Validation queries
    boolean existsByWorkflowNameAndActiveFlag(String workflowName, Boolean activeFlag);
    
    boolean existsByWorkflowNameAndActiveFlagAndRecCodeNot(String workflowName, Boolean activeFlag, String excludeId);
    
    boolean existsByWorkflowTypeAndIsDefaultAndActiveFlagAndRecCodeNot(
            String workflowType, Boolean isDefault, Boolean activeFlag, String excludeId);
    
    // Dashboard queries
    @Query("SELECT COUNT(aw) FROM ApprovalWorkflows aw WHERE " +
           "aw.isActive = true AND aw.activeFlag = true")
    Long countActiveWorkflows();
    
    @Query("SELECT COUNT(aw) FROM ApprovalWorkflows aw WHERE " +
           "aw.isDefault = true AND aw.activeFlag = true")
    Long countDefaultWorkflows();
    
    @Query("SELECT aw.workflowType, COUNT(aw) FROM ApprovalWorkflows aw WHERE " +
           "aw.isActive = true AND aw.activeFlag = true " +
           "GROUP BY aw.workflowType " +
           "ORDER BY COUNT(aw) DESC")
    List<Object[]> getActiveWorkflowCountByType();
    
    // Advanced queries for workflow matching based on conditions
    @Query(value = "SELECT * FROM ApprovalWorkflows aw WHERE " +
                   "aw.WorkflowType = :workflowType AND " +
                   "aw.IsActive = 1 AND " +
                   "aw.ActiveFlag = 1 AND " +
                   "(:amount IS NULL OR " +
                   " JSON_UNQUOTE(JSON_EXTRACT(aw.TriggerConditions, '$.minAmount')) IS NULL OR " +
                   " :amount >= CAST(JSON_UNQUOTE(JSON_EXTRACT(aw.TriggerConditions, '$.minAmount')) AS DECIMAL)) AND " +
                   "(:amount IS NULL OR " +
                   " JSON_UNQUOTE(JSON_EXTRACT(aw.TriggerConditions, '$.maxAmount')) IS NULL OR " +
                   " :amount <= CAST(JSON_UNQUOTE(JSON_EXTRACT(aw.TriggerConditions, '$.maxAmount')) AS DECIMAL)) " +
                   "ORDER BY aw.Priority DESC, aw.WorkflowName ASC",
           nativeQuery = true)
    List<ApprovalWorkflows> findMatchingWorkflowsByAmountAndType(@Param("workflowType") String workflowType,
                                                               @Param("amount") Double amount);
    
    // Cleanup queries
    @Query("SELECT aw FROM ApprovalWorkflows aw WHERE " +
           "aw.activeFlag = true AND " +
           "aw.isActive = false AND " +
           "NOT EXISTS (SELECT 1 FROM Indents i WHERE i.approvalWorkflow.recCode = aw.recCode AND i.activeFlag = true)")
    List<ApprovalWorkflows> findUnusedInactiveWorkflows();
}