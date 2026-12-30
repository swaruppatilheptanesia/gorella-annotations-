package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.Indents;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IndentsRepository extends JpaRepository<Indents, String> {
    
    // Basic queries
    Optional<Indents> findByIndentNumberAndActiveFlag(String indentNumber, Boolean activeFlag);
    
    List<Indents> findByActiveFlagOrderByInsertDateDesc(Boolean activeFlag);
    
    Page<Indents> findByActiveFlagOrderByInsertDateDesc(Boolean activeFlag, Pageable pageable);
    
    // Project-based queries
    List<Indents> findByTreeNodeRecCodeAndActiveFlag(String projectNodeId, Boolean activeFlag);
    
    Page<Indents> findByTreeNodeRecCodeAndActiveFlag(String projectNodeId, Boolean activeFlag, Pageable pageable);
    
    // Status-based queries
    List<Indents> findByIndentStatusAndActiveFlag(String indentStatus, Boolean activeFlag);
    
    List<Indents> findByApprovalStatusAndActiveFlag(String approvalStatus, Boolean activeFlag);
    
    List<Indents> findByProcurementStatusAndActiveFlag(String procurementStatus, Boolean activeFlag);
    
    // Requestor-based queries
    List<Indents> findByRequestedByRecCodeAndActiveFlag(String requestedById, Boolean activeFlag);
    
    Page<Indents> findByRequestedByRecCodeAndActiveFlagOrderByRequestedDateDesc(
            String requestedById, Boolean activeFlag, Pageable pageable);
    
    // Date-based queries
    List<Indents> findByRequestedDateBetweenAndActiveFlag(LocalDate startDate, LocalDate endDate, Boolean activeFlag);
    
    List<Indents> findByRequiredByDateBeforeAndActiveFlagAndIndentStatusNotIn(
            LocalDate date, Boolean activeFlag, List<String> excludeStatuses);
    
    // Priority and urgency queries
    List<Indents> findByIsUrgentAndActiveFlagOrderByRequiredByDate(Boolean isUrgent, Boolean activeFlag);
    
    List<Indents> findByPriorityAndActiveFlagOrderByRequiredByDate(String priority, Boolean activeFlag);
    
    // Location-based queries
    List<Indents> findByLocationRecCodeAndActiveFlag(String locationId, Boolean activeFlag);
    
    // Approval workflow queries
    List<Indents> findByApprovalWorkflowRecCodeAndActiveFlag(String workflowId, Boolean activeFlag);
    
    List<Indents> findByCurrentApprovalStepAndActiveFlagAndApprovalStatus(
            Integer step, Boolean activeFlag, String approvalStatus);
    
    // Budget-related queries
    List<Indents> findByIsBudgetApprovedAndActiveFlag(Boolean isBudgetApproved, Boolean activeFlag);
    
    List<Indents> findByBudgetCodeAndActiveFlag(String budgetCode, Boolean activeFlag);
    
    // Advanced search queries
    @Query("SELECT i FROM Indents i WHERE " +
           "i.activeFlag = :activeFlag AND " +
           "(:searchTerm IS NULL OR :searchTerm = '' OR " +
           "LOWER(i.indentNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(i.indentTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(i.indentDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Indents> searchIndents(@Param("searchTerm") String searchTerm, 
                               @Param("activeFlag") Boolean activeFlag, 
                               Pageable pageable);
    
    @Query("SELECT i FROM Indents i WHERE " +
           "i.activeFlag = :activeFlag AND " +
           "(:projectNodeId IS NULL OR i.projectNode.recCode = :projectNodeId) AND " +
           "(:indentStatus IS NULL OR i.indentStatus = :indentStatus) AND " +
           "(:approvalStatus IS NULL OR i.approvalStatus = :approvalStatus) AND " +
           "(:procurementStatus IS NULL OR i.procurementStatus = :procurementStatus) AND " +
           "(:priority IS NULL OR i.priority = :priority) AND " +
           "(:isUrgent IS NULL OR i.isUrgent = :isUrgent) AND " +
           "(:requestedById IS NULL OR i.requestedBy.recCode = :requestedById) AND " +
           "(:startDate IS NULL OR i.requestedDate >= :startDate) AND " +
           "(:endDate IS NULL OR i.requestedDate <= :endDate)")
    Page<Indents> findIndentsWithFilters(
            @Param("projectNodeId") String projectNodeId,
            @Param("indentStatus") String indentStatus,
            @Param("approvalStatus") String approvalStatus,
            @Param("procurementStatus") String procurementStatus,
            @Param("priority") String priority,
            @Param("isUrgent") Boolean isUrgent,
            @Param("requestedById") String requestedById,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Statistics queries
    @Query("SELECT COUNT(i) FROM Indents i WHERE " +
           "i.activeFlag = :activeFlag AND " +
           "(:projectNodeId IS NULL OR i.projectNode.recCode = :projectNodeId)")
    Long countByTreeNodeAndActiveFlag(@Param("projectNodeId") String projectNodeId, 
                                        @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT i.indentStatus, COUNT(i) FROM Indents i WHERE " +
           "i.activeFlag = :activeFlag AND " +
           "(:projectNodeId IS NULL OR i.projectNode.recCode = :projectNodeId) " +
           "GROUP BY i.indentStatus")
    List<Object[]> getIndentStatusStatistics(@Param("projectNodeId") String projectNodeId, 
                                           @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT i.approvalStatus, COUNT(i) FROM Indents i WHERE " +
           "i.activeFlag = :activeFlag " +
           "GROUP BY i.approvalStatus")
    List<Object[]> getApprovalStatusStatistics(@Param("activeFlag") Boolean activeFlag);
    
    // Indent number generation
    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(i.indentNumber, 8) AS int)), 0) + 1 " +
           "FROM Indents i WHERE i.indentNumber LIKE 'IN%'")
    Integer getNextIndentSequence();
    
    // Update queries
    @Modifying
    @Query("UPDATE Indents i SET i.approvalStatus = :approvalStatus, " +
           "i.approvedBy.recCode = :approvedById, " +
           "i.approvedDate = :approvedDate, " +
           "i.updateUser = :updateUser, " +
           "i.updateDate = CURRENT_TIMESTAMP " +
           "WHERE i.recCode = :indentId")
    int updateApprovalStatus(@Param("indentId") String indentId,
                           @Param("approvalStatus") String approvalStatus,
                           @Param("approvedById") String approvedById,
                           @Param("approvedDate") LocalDateTime approvedDate,
                           @Param("updateUser") String updateUser);
    
    @Modifying
    @Query("UPDATE Indents i SET i.procurementStatus = :procurementStatus, " +
           "i.updateUser = :updateUser, " +
           "i.updateDate = CURRENT_TIMESTAMP " +
           "WHERE i.recCode = :indentId")
    int updateProcurementStatus(@Param("indentId") String indentId,
                              @Param("procurementStatus") String procurementStatus,
                              @Param("updateUser") String updateUser);
    
    @Modifying
    @Query("UPDATE Indents i SET i.totalItemsCount = :totalCount, " +
           "i.processedItemsCount = :processedCount, " +
           "i.updateUser = :updateUser, " +
           "i.updateDate = CURRENT_TIMESTAMP " +
           "WHERE i.recCode = :indentId")
    int updateItemCounts(@Param("indentId") String indentId,
                        @Param("totalCount") Integer totalCount,
                        @Param("processedCount") Integer processedCount,
                        @Param("updateUser") String updateUser);
    
    // Dashboard queries
    @Query("SELECT COUNT(i) FROM Indents i WHERE " +
           "i.activeFlag = true AND " +
           "i.indentStatus IN ('Draft', 'Submitted') AND " +
           "i.requestedBy.recCode = :userId")
    Long countPendingIndentsByUser(@Param("userId") String userId);
    
    @Query("SELECT COUNT(i) FROM Indents i WHERE " +
           "i.activeFlag = true AND " +
           "i.approvalStatus = 'Pending' AND " +
           "i.requiresApproval = true")
    Long countPendingApprovals();
    
    @Query("SELECT COUNT(i) FROM Indents i WHERE " +
           "i.activeFlag = true AND " +
           "i.isUrgent = true AND " +
           "i.requiredByDate <= :date AND " +
           "i.indentStatus NOT IN ('Completed', 'Cancelled')")
    Long countOverdueUrgentIndents(@Param("date") LocalDate date);
    
    // Existence checks
    boolean existsByIndentNumberAndActiveFlag(String indentNumber, Boolean activeFlag);
    
    boolean existsByRecCodeAndRequestedByRecCodeAndActiveFlag(
            String indentId, String requestedById, Boolean activeFlag);
}