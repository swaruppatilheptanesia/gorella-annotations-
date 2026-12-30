package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.master.VendorDTO;
import com.heptanesia.gorealla.dto.project.BulkOperationResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Service interface for Vendor Management operations
 * Handles vendor registration, approval, performance tracking, and bulk operations
 */
public interface VendorService {
    
    // === CRUD Operations ===
    
    /**
     * Create a new vendor
     * @param vendorDTO Vendor creation data
     * @return Created vendor DTO
     */
    VendorDTO createVendor(VendorDTO vendorDTO);
    
    /**
     * Update existing vendor
     * @param vendorId Vendor ID
     * @param vendorDTO Updated vendor data
     * @return Updated vendor DTO
     */
    VendorDTO updateVendor(String vendorId, VendorDTO vendorDTO);
    
    /**
     * Get vendor by ID with full details
     * @param vendorId Vendor ID
     * @return Vendor DTO with details
     */
    VendorDTO getVendorById(String vendorId);
    
    /**
     * Delete vendor (soft delete)
     * @param vendorId Vendor ID
     */
    void deleteVendor(String vendorId);
    
    // === Search and Filtering ===
    
    /**
     * Enhanced search for vendors with multiple filters
     * @param searchTerm Search term for name, code, email
     * @param vendorType Vendor type filter (optional)
     * @param vendorCategory Vendor category filter (optional)
     * @param vendorStatus Vendor status filter (optional)
     * @param approvalStatus Approval status filter (optional)
     * @param city City filter (optional)
     * @param state State filter (optional)
     * @param pageable Pagination parameters
     * @return Page of matching vendors
     */
    Page<VendorDTO> searchVendors(String searchTerm, String vendorType, String vendorCategory, 
                                 String vendorStatus, String approvalStatus, String city, 
                                 String state, Pageable pageable);
    
    /**
     * Get all vendors with basic filters
     * @param vendorStatus Vendor status filter (optional)
     * @param approvalStatus Approval status filter (optional)
     * @param pageable Pagination parameters
     * @return Page of vendors
     */
    Page<VendorDTO> getAllVendors(String vendorStatus, String approvalStatus, Pageable pageable);
    
    /**
     * Find vendors by type and category
     * @param vendorType Vendor type
     * @param vendorCategory Vendor category
     * @param pageable Pagination parameters
     * @return Page of vendors
     */
    Page<VendorDTO> getVendorsByTypeAndCategory(String vendorType, String vendorCategory, Pageable pageable);
    
    /**
     * Get preferred vendors with high ratings
     * @param minRating Minimum overall rating
     * @return List of preferred vendors
     */
    List<VendorDTO> getPreferredVendors(BigDecimal minRating);
    
    /**
     * Find vendors by location
     * @param city City filter (optional)
     * @param state State filter (optional)
     * @return List of vendors sorted by rating
     */
    List<VendorDTO> getVendorsByLocation(String city, String state);
    
    // === Vendor Approval Workflow ===
    
    /**
     * Submit vendor for approval
     * @param vendorId Vendor ID
     * @param submissionRemarks Submission remarks
     */
    void submitForApproval(String vendorId, String submissionRemarks);
    
    /**
     * Approve or reject vendor
     * @param vendorId Vendor ID
     * @param decision Approval decision (Approved/Rejected)
     * @param remarks Approval remarks
     */
    void processApproval(String vendorId, String decision, String remarks);
    
    /**
     * Get vendors pending approval
     * @param pageable Pagination parameters
     * @return Page of vendors pending approval
     */
    Page<VendorDTO> getVendorsPendingApproval(Pageable pageable);
    
    // === Performance Management ===
    
    /**
     * Update vendor performance metrics
     * @param vendorId Vendor ID
     * @param performanceData Performance metrics using VendorDTO
     */
    void updatePerformance(String vendorId, VendorDTO performanceData);
    
    /**
     * Get vendor performance history
     * @param vendorId Vendor ID
     * @return Performance history as list of VendorDTO with historical data
     */
    List<VendorDTO> getPerformanceHistory(String vendorId);
    
    /**
     * Get performance ranking report
     * @param category Vendor category (optional)
     * @param minTransactions Minimum number of transactions
     * @return Performance ranking list
     */
    List<VendorDTO> getPerformanceRanking(String category, Integer minTransactions);
    
    // === Vendor Portal Integration ===
    
    /**
     * Enable portal access for vendor
     * @param vendorId Vendor ID
     * @param portalUsername Portal username
     * @param accessLevel Access level
     * @return Updated vendor with portal access info
     */
    VendorDTO enablePortalAccess(String vendorId, String portalUsername, String accessLevel);
    
    /**
     * Send notification to vendor
     * @param vendorId Vendor ID
     * @param subject Notification subject
     * @param message Notification message
     * @param notificationType Type of notification (EMAIL, SMS, PORTAL)
     */
    void sendVendorNotification(String vendorId, String subject, String message, String notificationType);
    
    /**
     * Get vendor portal activity summary
     * @param vendorId Vendor ID
     * @return Portal activity summary as map
     */
    Map<String, Object> getPortalActivity(String vendorId);
    
    // === Bulk Operations ===
    
    /**
     * Bulk create vendors
     * @param vendors List of vendor DTOs to create
     * @return Bulk operation result
     */
    BulkOperationResult<VendorDTO> bulkCreateVendors(List<VendorDTO> vendors);
    
    /**
     * Bulk update vendor status
     * @param vendorIds List of vendor IDs
     * @param newStatus New status to set
     * @param remarks Update remarks
     * @return Bulk operation result
     */
    BulkOperationResult<VendorDTO> bulkUpdateVendorStatus(List<String> vendorIds, String newStatus, String remarks);
    
    /**
     * Bulk approve/reject vendors
     * @param vendorIds List of vendor IDs
     * @param decision Approval decision (Approved/Rejected)
     * @param remarks Approval remarks
     * @return Bulk operation result with vendor IDs
     */
    BulkOperationResult<String> bulkProcessApprovals(List<String> vendorIds, String decision, String remarks);
    
    // === Validation ===
    
    /**
     * Check if vendor code is unique
     * @param vendorCode Vendor code to check
     * @param excludeId ID to exclude from check
     * @return true if unique
     */
    boolean isVendorCodeUnique(String vendorCode, String excludeId);
    
    /**
     * Check if GST number is unique
     * @param gstNumber GST number to check
     * @param excludeId ID to exclude from check
     * @return true if unique
     */
    boolean isGSTNumberUnique(String gstNumber, String excludeId);
    
    /**
     * Check if PAN number is unique
     * @param panNumber PAN number to check
     * @param excludeId ID to exclude from check
     * @return true if unique
     */
    boolean isPANNumberUnique(String panNumber, String excludeId);
    
    /**
     * Check if email is unique
     * @param email Email to check
     * @param excludeId ID to exclude from check
     * @return true if unique
     */
    boolean isEmailUnique(String email, String excludeId);
    
    /**
     * Validate vendor for deletion
     * @param vendorId Vendor ID
     * @return true if can be deleted
     */
    boolean canDeleteVendor(String vendorId);
    
    // === Analytics and Reporting ===
    
    /**
     * Get vendor statistics summary
     * @return Vendor statistics as map
     */
    Map<String, Object> getVendorStatistics();
    
    /**
     * Get vendor distribution by category and location
     * @return Distribution analysis as map
     */
    Map<String, Object> getVendorDistributionAnalysis();
    
    /**
     * Get vendor performance analytics by category
     * @param category Vendor category (optional)
     * @return Performance analytics as map
     */
    Map<String, Object> getVendorPerformanceAnalytics(String category);
    
    /**
     * Export vendors data
     * @param vendorIds List of vendor IDs to export (optional - if null, exports all)
     * @param exportFormat Export format (CSV, EXCEL, PDF)
     * @param includePerformanceData Whether to include performance metrics
     * @return Export result with file information
     */
    Map<String, Object> exportVendors(List<String> vendorIds, String exportFormat, boolean includePerformanceData);
    
    /**
     * Get vendors requiring attention (expired approvals, pending verifications, etc.)
     * @return List of vendors requiring attention
     */
    List<VendorDTO> getVendorsRequiringAttention();
    
    /**
     * Get vendor count by status
     * @return Map with status as key and count as value
     */
    Map<String, Long> getVendorCountByStatus();
    
    /**
     * Get top performing vendors by category
     * @param category Vendor category (optional)
     * @param limit Number of top vendors to return
     * @return List of top performing vendors
     */
    List<VendorDTO> getTopPerformingVendors(String category, int limit);
}