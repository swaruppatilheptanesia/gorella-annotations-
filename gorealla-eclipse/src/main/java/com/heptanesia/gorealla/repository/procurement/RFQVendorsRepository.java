package com.heptanesia.gorealla.repository.procurement;

import com.heptanesia.gorealla.model.procurement.RFQVendors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RFQVendorsRepository extends JpaRepository<RFQVendors, String> {
    
    // Basic queries
    List<RFQVendors> findByRfqRecCodeAndActiveFlagOrderByInvitationDate(String rfqId, Boolean activeFlag);
    
    // Added for compatibility
    List<RFQVendors> findByRfqRecCodeAndActiveFlag(String rfqId, Boolean activeFlag);
    
    Page<RFQVendors> findByRfqRecCodeAndActiveFlagOrderByInvitationDate(
            String rfqId, Boolean activeFlag, Pageable pageable);
    
    Optional<RFQVendors> findByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            String rfqId, String vendorId, Boolean activeFlag);
    
    boolean existsByRfqRecCodeAndVendorRecCodeAndActiveFlag(
            String rfqId, String vendorId, Boolean activeFlag);
    
    // Vendor-based queries
    List<RFQVendors> findByVendorRecCodeAndActiveFlagOrderByInvitationDateDesc(
            String vendorId, Boolean activeFlag);
    
    Page<RFQVendors> findByVendorRecCodeAndActiveFlagOrderByInvitationDateDesc(
            String vendorId, Boolean activeFlag, Pageable pageable);
    
    // Status queries
    List<RFQVendors> findByVendorStatusAndActiveFlag(String vendorStatus, Boolean activeFlag);
    
    List<RFQVendors> findByRfqRecCodeAndVendorStatusAndActiveFlag(
            String rfqId, String vendorStatus, Boolean activeFlag);
    
    // Quotation status queries
    List<RFQVendors> findByQuotationSubmittedAndActiveFlag(Boolean quotationSubmitted, Boolean activeFlag);
    
    List<RFQVendors> findByRfqRecCodeAndQuotationSubmittedAndActiveFlag(
            String rfqId, Boolean quotationSubmitted, Boolean activeFlag);
    
    // Evaluation status queries
    List<RFQVendors> findByEvaluationStatusAndActiveFlag(String evaluationStatus, Boolean activeFlag);
    
    List<RFQVendors> findByRfqRecCodeAndEvaluationStatusAndActiveFlagOrderByEvaluationScoreDesc(
            String rfqId, String evaluationStatus, Boolean activeFlag);
    
    // Added for compatibility
    List<RFQVendors> findByRfqRecCodeAndEvaluationStatusAndActiveFlag(
            String rfqId, String evaluationStatus, Boolean activeFlag);
    
    // Selection queries
    List<RFQVendors> findByIsSelectedAndActiveFlag(Boolean isSelected, Boolean activeFlag);
    
    List<RFQVendors> findByRfqRecCodeAndIsSelectedAndActiveFlag(
            String rfqId, Boolean isSelected, Boolean activeFlag);
    
    List<RFQVendors> findByIsRejectedAndActiveFlag(Boolean isRejected, Boolean activeFlag);
    
    // Follow-up queries
    List<RFQVendors> findByFollowUpRequiredAndActiveFlag(Boolean followUpRequired, Boolean activeFlag);
    
    List<RFQVendors> findByNextFollowUpDateAndActiveFlagOrderByInvitationDate(
            LocalDate followUpDate, Boolean activeFlag);
    
    List<RFQVendors> findByNextFollowUpDateBeforeAndFollowUpRequiredAndActiveFlag(
            LocalDate date, Boolean followUpRequired, Boolean activeFlag);
    
    // Access token queries
    Optional<RFQVendors> findByAccessTokenAndActiveFlag(String accessToken, Boolean activeFlag);
    
    List<RFQVendors> findByAccessTokenExpiryBeforeAndActiveFlag(LocalDateTime expiry, Boolean activeFlag);
    
    // Invited by queries
    List<RFQVendors> findByInvitedByRecCodeAndActiveFlagOrderByInvitationDateDesc(
            String invitedById, Boolean activeFlag);
    
    // Count queries
    @Query("SELECT COUNT(rv) FROM RFQVendors rv WHERE rv.rfq.recCode = :rfqId AND rv.activeFlag = :activeFlag")
    Long countByRfqId(@Param("rfqId") String rfqId, 
                      @Param("activeFlag") Boolean activeFlag);
    
    // Added for compatibility
    Long countByRfqRecCodeAndActiveFlag(String rfqId, Boolean activeFlag);
    
    @Query("SELECT COUNT(rv) FROM RFQVendors rv WHERE " +
           "rv.rfq.recCode = :rfqId AND rv.quotationSubmitted = true AND rv.activeFlag = :activeFlag")
    Long countQuotationsSubmitted(@Param("rfqId") String rfqId, 
                                  @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT COUNT(rv) FROM RFQVendors rv WHERE " +
           "rv.rfq.recCode = :rfqId AND rv.vendorStatus = :vendorStatus AND rv.activeFlag = :activeFlag")
    Long countByRfqIdAndVendorStatus(@Param("rfqId") String rfqId, 
                                     @Param("vendorStatus") String vendorStatus, 
                                     @Param("activeFlag") Boolean activeFlag);
    
    // Vendor response tracking
    @Query("SELECT rv FROM RFQVendors rv WHERE rv.activeFlag = :activeFlag AND " +
           "rv.vendorStatus = 'Invited' AND rv.invitationDate < :thresholdDate")
    List<RFQVendors> findVendorsWithNoResponse(
            @Param("thresholdDate") LocalDateTime thresholdDate,
            @Param("activeFlag") Boolean activeFlag);
    
    // Evaluation queries
    @Query("SELECT rv FROM RFQVendors rv WHERE " +
           "rv.rfq.recCode = :rfqId AND rv.quotationSubmitted = true AND " +
           "rv.evaluationStatus IN ('Pending', 'InProgress') AND rv.activeFlag = :activeFlag " +
           "ORDER BY rv.quotationSubmittedDate ASC")
    List<RFQVendors> findPendingEvaluations(@Param("rfqId") String rfqId, 
                                           @Param("activeFlag") Boolean activeFlag);
    
    // Top scored vendors
    @Query("SELECT rv FROM RFQVendors rv WHERE " +
           "rv.rfq.recCode = :rfqId AND rv.evaluationScore IS NOT NULL AND rv.activeFlag = :activeFlag " +
           "ORDER BY rv.evaluationScore DESC")
    List<RFQVendors> findTopScoredVendors(@Param("rfqId") String rfqId, 
                                         @Param("activeFlag") Boolean activeFlag, 
                                         Pageable pageable);
}