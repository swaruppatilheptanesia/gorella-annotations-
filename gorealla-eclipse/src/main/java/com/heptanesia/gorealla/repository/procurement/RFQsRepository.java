package com.heptanesia.gorealla.repository.procurement;

import com.heptanesia.gorealla.model.procurement.RFQs;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RFQsRepository extends JpaRepository<RFQs, String> {
    
    // Basic queries
    Optional<RFQs> findByRfqNumberAndActiveFlag(String rfqNumber, Boolean activeFlag);
    
    boolean existsByRfqNumberAndActiveFlag(String rfqNumber, Boolean activeFlag);
    
    List<RFQs> findByActiveFlagOrderByInsertDateDesc(Boolean activeFlag);
    
    Page<RFQs> findByActiveFlagOrderByInsertDateDesc(Boolean activeFlag, Pageable pageable);
    
    // Source indent queries
    List<RFQs> findBySourceIndentRecCodeAndActiveFlag(String indentId, Boolean activeFlag);
    
    Page<RFQs> findBySourceIndentRecCodeAndActiveFlag(String indentId, Boolean activeFlag, Pageable pageable);
    
    // Project-based queries
    List<RFQs> findByTreeNodeRecCodeAndActiveFlag(String projectNodeId, Boolean activeFlag);
    
    Page<RFQs> findByTreeNodeRecCodeAndActiveFlag(String projectNodeId, Boolean activeFlag, Pageable pageable);
    
    // Status-based queries
    List<RFQs> findByRfqStatusAndActiveFlag(String rfqStatus, Boolean activeFlag);
    
    List<RFQs> findByApprovalStatusAndActiveFlag(String approvalStatus, Boolean activeFlag);
    
    List<RFQs> findByEvaluationStatusAndActiveFlag(String evaluationStatus, Boolean activeFlag);
    
    Page<RFQs> findByRfqStatusAndActiveFlagOrderByRfqDateDesc(String rfqStatus, Boolean activeFlag, Pageable pageable);
    
    // Location-based queries
    List<RFQs> findByLocationRecCodeAndActiveFlag(String locationId, Boolean activeFlag);
    
    // Date-based queries
    List<RFQs> findByRfqDateBetweenAndActiveFlag(LocalDate startDate, LocalDate endDate, Boolean activeFlag);
    
    List<RFQs> findByQuotationDueDateBeforeAndActiveFlagAndRfqStatusNotIn(
            LocalDate date, Boolean activeFlag, List<String> excludeStatuses);
    
    List<RFQs> findByQuotationDueDateAndActiveFlagOrderByRfqDate(LocalDate dueDate, Boolean activeFlag);
    
    // Approval workflow queries
    List<RFQs> findByApprovalWorkflowRecCodeAndActiveFlag(String workflowId, Boolean activeFlag);
    
    List<RFQs> findByRequiresApprovalAndApprovalStatusAndActiveFlag(
            Boolean requiresApproval, String approvalStatus, Boolean activeFlag);
    
    // Vendor response tracking
    @Query("SELECT r FROM RFQs r WHERE r.activeFlag = :activeFlag AND " +
           "r.totalVendorsInvited > 0 AND r.quotationsReceived < r.totalVendorsInvited")
    List<RFQs> findRFQsAwaitingVendorResponse(@Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT r FROM RFQs r WHERE r.activeFlag = :activeFlag AND " +
           "r.rfqStatus = 'Sent' AND r.quotationDueDate < :currentDate")
    List<RFQs> findOverdueRFQs(@Param("currentDate") LocalDate currentDate, 
                               @Param("activeFlag") Boolean activeFlag);
    
    // Search queries
    @Query("SELECT r FROM RFQs r WHERE " +
           "r.activeFlag = :activeFlag AND " +
           "(:searchTerm IS NULL OR :searchTerm = '' OR " +
           "LOWER(r.rfqNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(r.rfqTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(r.rfqDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<RFQs> searchRFQs(@Param("searchTerm") String searchTerm, 
                          @Param("activeFlag") Boolean activeFlag, 
                          Pageable pageable);
    
    // Advanced filter queries
    @Query("SELECT r FROM RFQs r WHERE " +
           "r.activeFlag = :activeFlag AND " +
           "(:projectNodeId IS NULL OR r.projectNode.recCode = :projectNodeId) AND " +
           "(:rfqStatus IS NULL OR r.rfqStatus = :rfqStatus) AND " +
           "(:approvalStatus IS NULL OR r.approvalStatus = :approvalStatus) AND " +
           "(:evaluationStatus IS NULL OR r.evaluationStatus = :evaluationStatus) AND " +
           "(:sourceIndentId IS NULL OR r.sourceIndent.recCode = :sourceIndentId) AND " +
           "(:startDate IS NULL OR r.rfqDate >= :startDate) AND " +
           "(:endDate IS NULL OR r.rfqDate <= :endDate)")
    Page<RFQs> findRFQsWithFilters(
            @Param("projectNodeId") String projectNodeId,
            @Param("rfqStatus") String rfqStatus,
            @Param("approvalStatus") String approvalStatus,
            @Param("evaluationStatus") String evaluationStatus,
            @Param("sourceIndentId") String sourceIndentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // RFQ number sequence generation
    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(r.rfqNumber, 9) AS int)), 0) " +
           "FROM RFQs r WHERE r.rfqNumber LIKE CONCAT('RFQ', :yearMonth, '%')")
    Integer getNextRFQSequence(@Param("yearMonth") String yearMonth);
    
    // Statistics queries
    @Query("SELECT COUNT(r) FROM RFQs r WHERE r.projectNode.recCode = :projectNodeId AND r.activeFlag = :activeFlag")
    Long countByTreeNodeId(@Param("projectNodeId") String projectNodeId, 
                              @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT COUNT(r) FROM RFQs r WHERE r.rfqStatus = :rfqStatus AND r.activeFlag = :activeFlag")
    Long countByRfqStatus(@Param("rfqStatus") String rfqStatus, 
                          @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT COUNT(r) FROM RFQs r WHERE r.sourceIndent.recCode = :indentId AND r.activeFlag = :activeFlag")
    Long countBySourceIndentId(@Param("indentId") String indentId, 
                               @Param("activeFlag") Boolean activeFlag);
}