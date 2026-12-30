package com.heptanesia.gorealla.repository.procurement;

import com.heptanesia.gorealla.model.procurement.RFQItems;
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
public interface RFQItemsRepository extends JpaRepository<RFQItems, String> {
    
    // Basic queries
    List<RFQItems> findByRfqRecCodeAndActiveFlagOrderByLineNumber(String rfqId, Boolean activeFlag);
    
    // Added for compatibility
    List<RFQItems> findByRfqRecCodeAndActiveFlag(String rfqId, Boolean activeFlag);
    
    Page<RFQItems> findByRfqRecCodeAndActiveFlagOrderByLineNumber(
            String rfqId, Boolean activeFlag, Pageable pageable);
    
    Optional<RFQItems> findByRfqRecCodeAndLineNumberAndActiveFlag(
            String rfqId, Integer lineNumber, Boolean activeFlag);
    
    // Source indent item queries
    List<RFQItems> findBySourceIndentItemRecCodeAndActiveFlag(String indentItemId, Boolean activeFlag);
    
    Optional<RFQItems> findByRfqRecCodeAndSourceIndentItemRecCodeAndActiveFlag(
            String rfqId, String indentItemId, Boolean activeFlag);
    
    // Item master based queries
    List<RFQItems> findByItemMasterRecCodeAndActiveFlag(String itemMasterId, Boolean activeFlag);
    
    // Status queries
    List<RFQItems> findByItemStatusAndActiveFlag(String itemStatus, Boolean activeFlag);
    
    List<RFQItems> findByRfqRecCodeAndItemStatusAndActiveFlag(
            String rfqId, String itemStatus, Boolean activeFlag);
    
    // Testing requirements queries
    List<RFQItems> findByIsTestingRequiredAndActiveFlag(Boolean isTestingRequired, Boolean activeFlag);
    
    List<RFQItems> findByIsSampleRequiredAndActiveFlag(Boolean isSampleRequired, Boolean activeFlag);
    
    List<RFQItems> findByRfqRecCodeAndIsTestingRequiredAndActiveFlag(
            String rfqId, Boolean isTestingRequired, Boolean activeFlag);
    
    // Delivery date queries
    List<RFQItems> findByRequiredDeliveryDateBeforeAndActiveFlagOrderByRequiredDeliveryDate(
            LocalDate date, Boolean activeFlag);
    
    // Quotation status queries
    List<RFQItems> findByQuotationsReceivedCountGreaterThanAndActiveFlag(
            Integer count, Boolean activeFlag);
    
    // Search queries
    @Query("SELECT ri FROM RFQItems ri WHERE " +
           "ri.activeFlag = :activeFlag AND " +
           "(:rfqId IS NULL OR ri.rfq.recCode = :rfqId) AND " +
           "(:searchTerm IS NULL OR :searchTerm = '' OR " +
           "LOWER(ri.customItemName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(ri.customItemDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "(ri.itemMaster IS NOT NULL AND " +
           "(LOWER(ri.itemMaster.itemName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(ri.itemMaster.itemCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')))))")
    Page<RFQItems> searchRFQItems(@Param("rfqId") String rfqId,
                                   @Param("searchTerm") String searchTerm,
                                   @Param("activeFlag") Boolean activeFlag,
                                   Pageable pageable);
    
    // Line number queries
    @Query("SELECT COALESCE(MAX(ri.lineNumber), 0) FROM RFQItems ri " +
           "WHERE ri.rfq.recCode = :rfqId AND ri.activeFlag = :activeFlag")
    Integer getNextLineNumber(@Param("rfqId") String rfqId, 
                              @Param("activeFlag") Boolean activeFlag);
    
    // Count queries
    @Query("SELECT COUNT(ri) FROM RFQItems ri WHERE ri.rfq.recCode = :rfqId AND ri.activeFlag = :activeFlag")
    Long countByRfqId(@Param("rfqId") String rfqId, 
                      @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT COUNT(ri) FROM RFQItems ri WHERE " +
           "ri.rfq.recCode = :rfqId AND ri.itemStatus = :itemStatus AND ri.activeFlag = :activeFlag")
    Long countByRfqIdAndItemStatus(@Param("rfqId") String rfqId, 
                                   @Param("itemStatus") String itemStatus, 
                                   @Param("activeFlag") Boolean activeFlag);
    
    // Bulk queries by IDs
    List<RFQItems> findByRecCodeInAndActiveFlag(List<String> itemIds, Boolean activeFlag);
}