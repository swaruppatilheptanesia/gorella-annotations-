package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.IndentItems;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IndentItemsRepository extends JpaRepository<IndentItems, String> {
    
    // Basic queries
    List<IndentItems> findByIndentRecCodeAndActiveFlagOrderByLineNumber(String indentId, Boolean activeFlag);
    
    Page<IndentItems> findByIndentRecCodeAndActiveFlagOrderByLineNumber(
            String indentId, Boolean activeFlag, Pageable pageable);
    
    Optional<IndentItems> findByIndentRecCodeAndLineNumberAndActiveFlag(
            String indentId, Integer lineNumber, Boolean activeFlag);
    
    // Item master based queries
    List<IndentItems> findByItemMasterRecCodeAndActiveFlag(String itemMasterId, Boolean activeFlag);
    
    List<IndentItems> findByItemMasterRecCodeAndProcessingStatusAndActiveFlag(
            String itemMasterId, String processingStatus, Boolean activeFlag);
    
    // Processing status queries
    List<IndentItems> findByProcessingStatusAndActiveFlag(String processingStatus, Boolean activeFlag);
    
    List<IndentItems> findByIndentRecCodeAndProcessingStatusAndActiveFlag(
            String indentId, String processingStatus, Boolean activeFlag);
    
    // Approval queries
    List<IndentItems> findByIsApprovedAndActiveFlag(Boolean isApproved, Boolean activeFlag);
    
    List<IndentItems> findByIndentRecCodeAndIsApprovedAndActiveFlag(
            String indentId, Boolean isApproved, Boolean activeFlag);
    
    // Vendor-based queries
    List<IndentItems> findByPreferredVendorRecCodeAndActiveFlag(String vendorId, Boolean activeFlag);
    
    // Urgency and timeline queries
    List<IndentItems> findByIsUrgentItemAndActiveFlagOrderByRequiredByDate(Boolean isUrgent, Boolean activeFlag);
    
    List<IndentItems> findByRequiredByDateBeforeAndActiveFlagAndProcessingStatusNotIn(
            LocalDate date, Boolean activeFlag, List<String> excludeStatuses);
    
    // Testing requirements queries
    List<IndentItems> findByIsTestingRequiredAndActiveFlag(Boolean isTestingRequired, Boolean activeFlag);
    
    List<IndentItems> findByIsSampleRequiredAndActiveFlag(Boolean isSampleRequired, Boolean activeFlag);
    
    List<IndentItems> findByTechnicalDrawingRequiredAndActiveFlag(Boolean technicalDrawingRequired, Boolean activeFlag);
    
    // Advanced search queries
    @Query("SELECT ii FROM IndentItems ii WHERE " +
           "ii.activeFlag = :activeFlag AND " +
           "(:indentId IS NULL OR ii.indent.recCode = :indentId) AND " +
           "(:searchTerm IS NULL OR :searchTerm = '' OR " +
           "LOWER(ii.customItemName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(ii.customItemDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "(ii.itemMaster IS NOT NULL AND " +
           "(LOWER(ii.itemMaster.itemName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(ii.itemMaster.itemCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')))))")
    Page<IndentItems> searchIndentItems(@Param("indentId") String indentId,
                                       @Param("searchTerm") String searchTerm,
                                       @Param("activeFlag") Boolean activeFlag,
                                       Pageable pageable);
    
    @Query("SELECT ii FROM IndentItems ii WHERE " +
           "ii.activeFlag = :activeFlag AND " +
           "(:indentId IS NULL OR ii.indent.recCode = :indentId) AND " +
           "(:processingStatus IS NULL OR ii.processingStatus = :processingStatus) AND " +
           "(:isApproved IS NULL OR ii.isApproved = :isApproved) AND " +
           "(:isUrgentItem IS NULL OR ii.isUrgentItem = :isUrgentItem) AND " +
           "(:itemMasterId IS NULL OR ii.itemMaster.recCode = :itemMasterId) AND " +
           "(:preferredVendorId IS NULL OR ii.preferredVendor.recCode = :preferredVendorId) AND " +
           "(:startDate IS NULL OR ii.requiredByDate >= :startDate) AND " +
           "(:endDate IS NULL OR ii.requiredByDate <= :endDate)")
    Page<IndentItems> findIndentItemsWithFilters(
            @Param("indentId") String indentId,
            @Param("processingStatus") String processingStatus,
            @Param("isApproved") Boolean isApproved,
            @Param("isUrgentItem") Boolean isUrgentItem,
            @Param("itemMasterId") String itemMasterId,
            @Param("preferredVendorId") String preferredVendorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Aggregation queries
    @Query("SELECT COUNT(ii) FROM IndentItems ii WHERE " +
           "ii.indent.recCode = :indentId AND ii.activeFlag = :activeFlag")
    Long countByIndentId(@Param("indentId") String indentId, @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT COUNT(ii) FROM IndentItems ii WHERE " +
           "ii.indent.recCode = :indentId AND " +
           "ii.processingStatus = :processingStatus AND " +
           "ii.activeFlag = :activeFlag")
    Long countByIndentIdAndProcessingStatus(@Param("indentId") String indentId,
                                          @Param("processingStatus") String processingStatus,
                                          @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT SUM(ii.estimatedAmount) FROM IndentItems ii WHERE " +
           "ii.indent.recCode = :indentId AND ii.activeFlag = :activeFlag")
    BigDecimal sumEstimatedAmountByIndentId(@Param("indentId") String indentId, @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT ii.processingStatus, COUNT(ii) FROM IndentItems ii WHERE " +
           "ii.indent.recCode = :indentId AND ii.activeFlag = :activeFlag " +
           "GROUP BY ii.processingStatus")
    List<Object[]> getProcessingStatusStatisticsByIndent(@Param("indentId") String indentId, 
                                                        @Param("activeFlag") Boolean activeFlag);
    
    // Next line number generation
    @Query("SELECT COALESCE(MAX(ii.lineNumber), 0) + 1 FROM IndentItems ii WHERE " +
           "ii.indent.recCode = :indentId AND ii.activeFlag = :activeFlag")
    Integer getNextLineNumber(@Param("indentId") String indentId, @Param("activeFlag") Boolean activeFlag);
    
    // Update queries
    @Modifying
    @Query("UPDATE IndentItems ii SET ii.processingStatus = :processingStatus, " +
           "ii.updateUser = :updateUser, " +
           "ii.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ii.recCode = :itemId")
    int updateProcessingStatus(@Param("itemId") String itemId,
                             @Param("processingStatus") String processingStatus,
                             @Param("updateUser") String updateUser);
    
    @Modifying
    @Query("UPDATE IndentItems ii SET ii.isApproved = :isApproved, " +
           "ii.approvedQuantity = :approvedQuantity, " +
           "ii.approvalNotes = :approvalNotes, " +
           "ii.updateUser = :updateUser, " +
           "ii.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ii.recCode = :itemId")
    int updateApprovalStatus(@Param("itemId") String itemId,
                           @Param("isApproved") Boolean isApproved,
                           @Param("approvedQuantity") BigDecimal approvedQuantity,
                           @Param("approvalNotes") String approvalNotes,
                           @Param("updateUser") String updateUser);
    
    @Modifying
    @Query("UPDATE IndentItems ii SET " +
           "ii.quantityOrdered = :quantityOrdered, " +
           "ii.quantityReceived = :quantityReceived, " +
           "ii.quantityPending = :quantityPending, " +
           "ii.updateUser = :updateUser, " +
           "ii.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ii.recCode = :itemId")
    int updateQuantities(@Param("itemId") String itemId,
                        @Param("quantityOrdered") BigDecimal quantityOrdered,
                        @Param("quantityReceived") BigDecimal quantityReceived,
                        @Param("quantityPending") BigDecimal quantityPending,
                        @Param("updateUser") String updateUser);
    
    // Bulk operations
    @Modifying
    @Query("UPDATE IndentItems ii SET ii.processingStatus = :processingStatus, " +
           "ii.updateUser = :updateUser, " +
           "ii.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ii.indent.recCode = :indentId AND ii.activeFlag = :activeFlag")
    int updateProcessingStatusByIndent(@Param("indentId") String indentId,
                                     @Param("processingStatus") String processingStatus,
                                     @Param("activeFlag") Boolean activeFlag,
                                     @Param("updateUser") String updateUser);
    
    @Modifying
    @Query("UPDATE IndentItems ii SET ii.isApproved = :isApproved, " +
           "ii.updateUser = :updateUser, " +
           "ii.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ii.indent.recCode = :indentId AND ii.activeFlag = :activeFlag")
    int updateApprovalStatusByIndent(@Param("indentId") String indentId,
                                   @Param("isApproved") Boolean isApproved,
                                   @Param("activeFlag") Boolean activeFlag,
                                   @Param("updateUser") String updateUser);
    
    // Dashboard and reporting queries
    @Query("SELECT COUNT(ii) FROM IndentItems ii WHERE " +
           "ii.activeFlag = true AND " +
           "ii.processingStatus = 'Pending' AND " +
           "ii.isUrgentItem = true AND " +
           "ii.requiredByDate <= :date")
    Long countOverdueUrgentItems(@Param("date") LocalDate date);
    
    @Query("SELECT COUNT(ii) FROM IndentItems ii WHERE " +
           "ii.activeFlag = true AND " +
           "ii.isTestingRequired = true AND " +
           "ii.processingStatus IN ('Pending', 'InRFQ')")
    Long countItemsRequiringTesting();
    
    @Query("SELECT COUNT(ii) FROM IndentItems ii WHERE " +
           "ii.activeFlag = true AND " +
           "ii.isSampleRequired = true AND " +
           "ii.processingStatus IN ('Pending', 'InRFQ')")
    Long countItemsRequiringSamples();
    
    // Validation queries
    boolean existsByIndentRecCodeAndLineNumberAndActiveFlag(
            String indentId, Integer lineNumber, Boolean activeFlag);
    
    boolean existsByIndentRecCodeAndItemMasterRecCodeAndActiveFlag(
            String indentId, String itemMasterId, Boolean activeFlag);
}