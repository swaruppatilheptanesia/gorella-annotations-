package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.Vendors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VendorsRepository extends JpaRepository<Vendors, String> {
    
    /**
     * Enhanced search with multiple filters and performance tracking
     */
    @Query("SELECT DISTINCT v FROM Vendors v " +
           "WHERE v.activeFlag = :activeFlag " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(v.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(v.vendorCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(v.contactPersonName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(v.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:vendorType IS NULL OR v.vendorType = :vendorType) " +
           "AND (:vendorCategory IS NULL OR v.vendorCategory = :vendorCategory) " +
           "AND (:vendorStatus IS NULL OR v.vendorStatus = :vendorStatus) " +
           "AND (:approvalStatus IS NULL OR v.approvalStatus = :approvalStatus) " +
           "AND (:city IS NULL OR v.city = :city) " +
           "AND (:state IS NULL OR v.state = :state)")
    Page<Vendors> searchVendorsWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("vendorType") String vendorType,
            @Param("vendorCategory") String vendorCategory,
            @Param("vendorStatus") String vendorStatus,
            @Param("approvalStatus") String approvalStatus,
            @Param("city") String city,
            @Param("state") String state,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    /**
     * Find vendor by ID with details
     */
    @Query("SELECT v FROM Vendors v WHERE v.recCode = :vendorId AND v.activeFlag = :activeFlag")
    Optional<Vendors> findByIdWithDetails(@Param("vendorId") String vendorId, @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find top-rated vendors by category
     */
    @Query("SELECT v FROM Vendors v " +
           "WHERE v.activeFlag = :activeFlag " +
           "AND v.vendorStatus = 'Approved' " +
           "AND (:category IS NULL OR v.vendorCategory = :category) " +
           "AND v.overallRating >= :minRating " +
           "ORDER BY v.overallRating DESC, v.totalOrders DESC")
    List<Vendors> findTopRatedVendors(@Param("category") String category,
                                     @Param("minRating") BigDecimal minRating,
                                     @Param("activeFlag") Boolean activeFlag,
                                     Pageable pageable);
    
    /**
     * Find preferred vendors for specific criteria
     */
    @Query("SELECT v FROM Vendors v " +
           "WHERE v.activeFlag = :activeFlag " +
           "AND v.vendorStatus = 'Approved' " +
           "AND v.isPreferredVendor = true " +
           "AND (:category IS NULL OR v.vendorCategory = :category) " +
           "ORDER BY v.overallRating DESC")
    List<Vendors> findPreferredVendors(@Param("category") String category,
                                      @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Batch update vendor ratings
     */
    @Modifying
    @Transactional
    @Query("UPDATE Vendors v SET " +
           "v.overallRating = :overallRating, " +
           "v.qualityRating = :qualityRating, " +
           "v.deliveryRating = :deliveryRating, " +
           "v.serviceRating = :serviceRating, " +
           "v.updateDate = CURRENT_TIMESTAMP, " +
           "v.updateUser = :userId " +
           "WHERE v.recCode = :vendorId")
    void updateVendorRatings(@Param("vendorId") String vendorId,
                            @Param("overallRating") BigDecimal overallRating,
                            @Param("qualityRating") BigDecimal qualityRating,
                            @Param("deliveryRating") BigDecimal deliveryRating,
                            @Param("serviceRating") BigDecimal serviceRating,
                            @Param("userId") String userId);
    
    /**
     * Batch update vendor performance metrics
     */
    @Modifying
    @Transactional
    @Query("UPDATE Vendors v SET " +
           "v.totalOrders = v.totalOrders + 1, " +
           "v.updateDate = CURRENT_TIMESTAMP " +
           "WHERE v.recCode IN :vendorIds")
    void incrementTotalOrders(@Param("vendorIds") List<String> vendorIds);
    
    /**
     * Update vendor performance on delivery
     */
    @Modifying
    @Transactional
    @Query("UPDATE Vendors v SET " +
           "v.completedOrders = v.completedOrders + 1, " +
           "v.onTimeDeliveries = CASE WHEN :isOnTime = true THEN v.onTimeDeliveries + 1 ELSE v.onTimeDeliveries END, " +
           "v.lastTransactionDate = :transactionDate, " +
           "v.updateDate = CURRENT_TIMESTAMP " +
           "WHERE v.recCode = :vendorId")
    void updateDeliveryPerformance(@Param("vendorId") String vendorId,
                                  @Param("isOnTime") Boolean isOnTime,
                                  @Param("transactionDate") LocalDate transactionDate);
    
    /**
     * Update vendor performance on quality issues
     */
    @Modifying
    @Transactional
    @Query("UPDATE Vendors v SET " +
           "v.qualityIssues = v.qualityIssues + 1, " +
           "v.updateDate = CURRENT_TIMESTAMP " +
           "WHERE v.recCode = :vendorId")
    void incrementQualityIssues(@Param("vendorId") String vendorId);
    
    /**
     * Batch approve vendors
     */
    @Modifying
    @Transactional
    @Query("UPDATE Vendors v SET " +
           "v.approvalStatus = 'Approved', " +
           "v.vendorStatus = 'Approved', " +
           "v.approvedBy = :approvedBy, " +
           "v.approvedDate = :approvedDate, " +
           "v.updateDate = CURRENT_TIMESTAMP, " +
           "v.updateUser = :userId " +
           "WHERE v.recCode IN :vendorIds")
    void batchApproveVendors(@Param("vendorIds") List<String> vendorIds,
                            @Param("approvedBy") String approvedBy,
                            @Param("approvedDate") LocalDateTime approvedDate,
                            @Param("userId") String userId);
    
    /**
     * Batch reject vendors
     */
    @Modifying
    @Transactional
    @Query("UPDATE Vendors v SET " +
           "v.approvalStatus = 'Rejected', " +
           "v.rejectionReason = :rejectionReason, " +
           "v.updateDate = CURRENT_TIMESTAMP, " +
           "v.updateUser = :userId " +
           "WHERE v.recCode IN :vendorIds")
    void batchRejectVendors(@Param("vendorIds") List<String> vendorIds,
                           @Param("rejectionReason") String rejectionReason,
                           @Param("userId") String userId);
    
    /**
     * Find vendors needing rating recalculation
     */
    @Query("SELECT v FROM Vendors v " +
           "WHERE v.activeFlag = :activeFlag " +
           "AND v.totalOrders > 0 " +
           "AND (v.overallRating = 0 OR v.lastTransactionDate > v.updateDate)")
    List<Vendors> findVendorsNeedingRatingUpdate(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get vendor performance statistics by category
     */
    @Query("SELECT " +
           "v.vendorCategory as category, " +
           "COUNT(v) as totalVendors, " +
           "AVG(v.overallRating) as avgRating, " +
           "AVG(CASE WHEN v.totalOrders > 0 THEN (v.onTimeDeliveries * 100.0 / v.totalOrders) ELSE 0 END) as avgOnTimePercentage, " +
           "SUM(v.totalOrders) as totalOrders " +
           "FROM Vendors v " +
           "WHERE v.activeFlag = :activeFlag " +
           "AND v.vendorStatus = 'Approved' " +
           "GROUP BY v.vendorCategory")
    List<Object[]> getVendorPerformanceStatistics(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get overall vendor statistics
     */
    @Query("SELECT " +
           "COUNT(v) as totalVendors, " +
           "SUM(CASE WHEN v.vendorStatus = 'Approved' THEN 1 ELSE 0 END) as activeVendors, " +
           "SUM(CASE WHEN v.approvalStatus = 'Pending' THEN 1 ELSE 0 END) as pendingApproval, " +
           "SUM(CASE WHEN v.isPreferredVendor = true THEN 1 ELSE 0 END) as preferredVendors, " +
           "AVG(v.overallRating) as avgRating " +
           "FROM Vendors v " +
           "WHERE v.activeFlag = :activeFlag")
    List<Object[]> getVendorStatistics(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find vendors with expiring provisional approval
     */
    @Query("SELECT v FROM Vendors v " +
           "WHERE v.activeFlag = :activeFlag " +
           "AND v.vendorStatus = 'Provisional' " +
           "AND v.provisionApprovalExpiryDate <= :expiryDate")
    List<Vendors> findVendorsWithExpiringProvisionalApproval(@Param("expiryDate") LocalDate expiryDate,
                                                             @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find vendors by verification status
     */
    @Query("SELECT v FROM Vendors v " +
           "WHERE v.activeFlag = :activeFlag " +
           "AND (:isGSTVerified IS NULL OR v.isGSTVerified = :isGSTVerified) " +
           "AND (:isPANVerified IS NULL OR v.isPANVerified = :isPANVerified) " +
           "AND (:isAddressVerified IS NULL OR v.isAddressVerified = :isAddressVerified) " +
           "AND (:isBankDetailsVerified IS NULL OR v.isBankDetailsVerified = :isBankDetailsVerified)")
    Page<Vendors> findByVerificationStatus(@Param("isGSTVerified") Boolean isGSTVerified,
                                          @Param("isPANVerified") Boolean isPANVerified,
                                          @Param("isAddressVerified") Boolean isAddressVerified,
                                          @Param("isBankDetailsVerified") Boolean isBankDetailsVerified,
                                          @Param("activeFlag") Boolean activeFlag,
                                          Pageable pageable);
    
    /**
     * Find vendors by location proximity (for native query with spatial functions)
     */
    @Query(value = "SELECT v.* FROM Vendors v " +
                   "WHERE v.ActiveFlag = :activeFlag " +
                   "AND v.VendorStatus = 'Approved' " +
                   "AND v.City = :city " +
                   "ORDER BY v.OverallRating DESC",
           nativeQuery = true)
    List<Vendors> findVendorsByLocation(@Param("city") String city,
                                       @Param("activeFlag") Boolean activeFlag);
    
    // === Missing methods that are called in service implementation ===
    
    /**
     * Find by active flag
     */
    Page<Vendors> findByActiveFlag(Boolean activeFlag, Pageable pageable);
    
    /**
     * Find by vendor status and approval status
     */
    Page<Vendors> findByVendorStatusAndApprovalStatusAndActiveFlag(String vendorStatus, String approvalStatus, Boolean activeFlag, Pageable pageable);
    
    /**
     * Find by vendor type and category
     */
    Page<Vendors> findByVendorTypeAndVendorCategoryAndActiveFlag(String vendorType, String vendorCategory, Boolean activeFlag, Pageable pageable);
    
    /**
     * Find by city and state with rating order
     */
    List<Vendors> findByCityAndStateAndActiveFlagOrderByOverallRatingDesc(String city, String state, Boolean activeFlag);
    
    /**
     * Count by active flag
     */
    long countByActiveFlag(Boolean activeFlag);
    
    /**
     * Count by preferred vendor and active flag
     */
    long countByIsPreferredVendorAndActiveFlag(Boolean isPreferredVendor, Boolean activeFlag);
    
    /**
     * Check if vendor code exists excluding specific record
     */
    boolean existsByVendorCodeAndRecCodeNotAndActiveFlag(String vendorCode, String excludeRecCode, Boolean activeFlag);
    
    /**
     * Check if GST number exists excluding specific record
     */
    boolean existsByGstNumberAndRecCodeNotAndActiveFlag(String gstNumber, String excludeRecCode, Boolean activeFlag);
    
    // === Basic finders ===
    Optional<Vendors> findByVendorCodeAndActiveFlag(String vendorCode, Boolean activeFlag);
    Optional<Vendors> findByGstNumberAndActiveFlag(String gstNumber, Boolean activeFlag);
    Optional<Vendors> findByPanNumberAndActiveFlag(String panNumber, Boolean activeFlag);
    Optional<Vendors> findByEmailAndActiveFlag(String email, Boolean activeFlag);
    
    // === Status-based finders ===
    Page<Vendors> findByVendorStatusAndActiveFlag(String vendorStatus, Boolean activeFlag, Pageable pageable);
    List<Vendors> findByVendorStatusAndActiveFlag(String vendorStatus, Boolean activeFlag);
    Page<Vendors> findByApprovalStatusAndActiveFlag(String approvalStatus, Boolean activeFlag, Pageable pageable);
    List<Vendors> findByApprovalStatusAndActiveFlag(String approvalStatus, Boolean activeFlag);
    
    // === Category and type finders ===
    Page<Vendors> findByVendorTypeAndActiveFlag(String vendorType, Boolean activeFlag, Pageable pageable);
    Page<Vendors> findByVendorCategoryAndActiveFlag(String vendorCategory, Boolean activeFlag, Pageable pageable);
    
    // === Rating-based finders ===
    List<Vendors> findByOverallRatingGreaterThanEqualAndActiveFlagOrderByOverallRatingDesc(BigDecimal minRating, Boolean activeFlag);
    
    // === Preferred vendors ===
    List<Vendors> findByIsPreferredVendorAndVendorStatusAndActiveFlag(Boolean isPreferred, String vendorStatus, Boolean activeFlag);
    
    // === Location-based finders ===
    List<Vendors> findByCityAndActiveFlagOrderByOverallRatingDesc(String city, Boolean activeFlag);
    List<Vendors> findByStateAndActiveFlagOrderByOverallRatingDesc(String state, Boolean activeFlag);
    
    // === Existence checks ===
    boolean existsByVendorCodeAndActiveFlag(String vendorCode, Boolean activeFlag);
    boolean existsByGstNumberAndActiveFlag(String gstNumber, Boolean activeFlag);
    boolean existsByPanNumberAndActiveFlag(String panNumber, Boolean activeFlag);
    boolean existsByEmailAndActiveFlag(String email, Boolean activeFlag);
    boolean existsByEmailAndRecCodeNotAndActiveFlag(String email, String excludeId, Boolean activeFlag);
    boolean existsByPanNumberAndRecCodeNotAndActiveFlag(String panNumber, String excludeRecCode, Boolean activeFlag);
    
    // === Count queries ===
    long countByVendorStatusAndActiveFlag(String vendorStatus, Boolean activeFlag);
    long countByApprovalStatusAndActiveFlag(String approvalStatus, Boolean activeFlag);
    long countByVendorCategoryAndVendorStatusAndActiveFlag(String vendorCategory, String vendorStatus, Boolean activeFlag);
}