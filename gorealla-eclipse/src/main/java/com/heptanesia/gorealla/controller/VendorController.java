package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.master.VendorDTO;
import com.heptanesia.gorealla.dto.project.BulkOperationResult;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.VendorService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/vendors")
public class VendorController {
    
    private static final Logger logger = LoggerFactory.getLogger(VendorController.class);
    
    private final VendorService vendorService;
    private final ApiResponseBuilder responseBuilder;
    
    public VendorController(VendorService vendorService, 
                           ApiResponseBuilder responseBuilder) {
        this.vendorService = vendorService;
        this.responseBuilder = responseBuilder;
    }
    
    // === CRUD Operations ===
    
    /**
     * Create new vendor
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<VendorDTO>> createVendor(
            @Valid @RequestBody VendorDTO vendorDTO,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new vendor: {}", vendorDTO.getCompanyName());
        
        try {
            VendorDTO createdVendor = vendorService.createVendor(vendorDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Vendor created successfully", createdVendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate vendor: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating vendor: ", e);
            throw new ServerErrorException("Failed to create vendor");
        }
    }
    
    /**
     * Get vendor by ID
     */
    @GetMapping("/{vendorId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<VendorDTO>> getVendorById(
            @PathVariable String vendorId,
            HttpServletRequest request) {
        
        logger.info("Fetching vendor with ID: {}", vendorId);
        
        try {
            VendorDTO vendor = vendorService.getVendorById(vendorId);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor retrieved successfully", vendor)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching vendor: ", e);
            throw new ServerErrorException("Failed to fetch vendor");
        }
    }
    
    /**
     * Update vendor
     */
    @PutMapping("/{vendorId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<VendorDTO>> updateVendor(
            @PathVariable String vendorId,
            @Valid @RequestBody VendorDTO vendorDTO,
            HttpServletRequest request) {
        
        logger.info("Updating vendor with ID: {}", vendorId);
        
        try {
            VendorDTO updatedVendor = vendorService.updateVendor(vendorId, vendorDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor updated successfully", updatedVendor)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate vendor data: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating vendor: ", e);
            throw new ServerErrorException("Failed to update vendor");
        }
    }
    
    /**
     * Delete vendor
     */
    @DeleteMapping("/{vendorId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Void>> deleteVendor(
            @PathVariable String vendorId,
            HttpServletRequest request) {
        
        logger.info("Deleting vendor with ID: {}", vendorId);
        
        try {
            vendorService.deleteVendor(vendorId);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete vendor: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting vendor: ", e);
            throw new ServerErrorException("Failed to delete vendor");
        }
    }
    
    // === Search and Filtering ===
    
    /**
     * Get all vendors with filters
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<VendorDTO>>> getAllVendors(
            @RequestParam(required = false) String vendorStatus,
            @RequestParam(required = false) String approvalStatus,
            @PageableDefault(size = 20, sort = "companyName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching vendors with status filters - vendor: {}, approval: {}", 
                    vendorStatus, approvalStatus);
        
        try {
            Page<VendorDTO> vendors = vendorService.getAllVendors(vendorStatus, approvalStatus, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Vendors retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching vendors: ", e);
            throw new ServerErrorException("Failed to fetch vendors");
        }
    }
    
    /**
     * Search vendors with multiple filters
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<VendorDTO>>> searchVendors(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String vendorType,
            @RequestParam(required = false) String vendorCategory,
            @RequestParam(required = false) String vendorStatus,
            @RequestParam(required = false) String approvalStatus,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @PageableDefault(size = 20, sort = "companyName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching vendors with term: '{}' and filters", searchTerm);
        
        try {
            Page<VendorDTO> vendors = vendorService.searchVendors(
                searchTerm, vendorType, vendorCategory, vendorStatus, 
                approvalStatus, city, state, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching vendors: ", e);
            throw new ServerErrorException("Failed to search vendors");
        }
    }
    
    /**
     * Get vendors by type and category
     */
    @GetMapping("/type/{vendorType}/category/{vendorCategory}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<VendorDTO>>> getVendorsByTypeAndCategory(
            @PathVariable String vendorType,
            @PathVariable String vendorCategory,
            @PageableDefault(size = 20, sort = "overallRating", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching vendors by type: {} and category: {}", vendorType, vendorCategory);
        
        try {
            Page<VendorDTO> vendors = vendorService.getVendorsByTypeAndCategory(vendorType, vendorCategory, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Vendors retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching vendors by type and category: ", e);
            throw new ServerErrorException("Failed to fetch vendors");
        }
    }
    
    /**
     * Get preferred vendors
     */
    @GetMapping("/preferred")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<VendorDTO>>> getPreferredVendors(
            @RequestParam(defaultValue = "3.0") BigDecimal minRating,
            HttpServletRequest request) {
        
        logger.info("Fetching preferred vendors with minimum rating: {}", minRating);
        
        try {
            List<VendorDTO> vendors = vendorService.getPreferredVendors(minRating);
            return ResponseEntity.ok(
                responseBuilder.success("Preferred vendors retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching preferred vendors: ", e);
            throw new ServerErrorException("Failed to fetch preferred vendors");
        }
    }
    
    /**
     * Get vendors by location
     */
    @GetMapping("/location")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<VendorDTO>>> getVendorsByLocation(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            HttpServletRequest request) {
        
        logger.info("Fetching vendors by location - city: {}, state: {}", city, state);
        
        try {
            List<VendorDTO> vendors = vendorService.getVendorsByLocation(city, state);
            return ResponseEntity.ok(
                responseBuilder.success("Vendors retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching vendors by location: ", e);
            throw new ServerErrorException("Failed to fetch vendors by location");
        }
    }
    
    // === Vendor Approval Workflow ===
    
    /**
     * Submit vendor for approval
     */
    @PostMapping("/{vendorId}/submit-for-approval")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<Void>> submitForApproval(
            @PathVariable String vendorId,
            @RequestParam(required = false) String submissionRemarks,
            HttpServletRequest request) {
        
        logger.info("Submitting vendor {} for approval", vendorId);
        
        try {
            vendorService.submitForApproval(vendorId, submissionRemarks);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor submitted for approval successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot submit vendor for approval: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error submitting vendor for approval: ", e);
            throw new ServerErrorException("Failed to submit vendor for approval");
        }
    }
    
    /**
     * Process vendor approval
     */
    @PutMapping("/{vendorId}/process-approval")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Void>> processApproval(
            @PathVariable String vendorId,
            @RequestParam String decision,
            @RequestParam(required = false) String remarks,
            HttpServletRequest request) {
        
        logger.info("Processing approval for vendor {}: {}", vendorId, decision);
        
        try {
            vendorService.processApproval(vendorId, decision, remarks);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor approval processed successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot process approval: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error processing vendor approval: ", e);
            throw new ServerErrorException("Failed to process vendor approval");
        }
    }
    
    /**
     * Get vendors pending approval
     */
    @GetMapping("/pending-approval")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Page<VendorDTO>>> getVendorsPendingApproval(
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching vendors pending approval");
        
        try {
            Page<VendorDTO> vendors = vendorService.getVendorsPendingApproval(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Pending vendors retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching pending vendors: ", e);
            throw new ServerErrorException("Failed to fetch pending vendors");
        }
    }
    
    // === Performance Management ===
    
    /**
     * Update vendor performance
     */
    @PutMapping("/{vendorId}/performance")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<Void>> updatePerformance(
            @PathVariable String vendorId,
            @Valid @RequestBody VendorDTO performanceData,
            HttpServletRequest request) {
        
        logger.info("Updating performance for vendor: {}", vendorId);
        
        try {
            vendorService.updatePerformance(vendorId, performanceData);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor performance updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating vendor performance: ", e);
            throw new ServerErrorException("Failed to update vendor performance");
        }
    }
    
    /**
     * Get vendor performance history
     */
    @GetMapping("/{vendorId}/performance/history")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<VendorDTO>>> getPerformanceHistory(
            @PathVariable String vendorId,
            HttpServletRequest request) {
        
        logger.info("Fetching performance history for vendor: {}", vendorId);
        
        try {
            List<VendorDTO> history = vendorService.getPerformanceHistory(vendorId);
            return ResponseEntity.ok(
                responseBuilder.success("Performance history retrieved successfully", history)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching performance history: ", e);
            throw new ServerErrorException("Failed to fetch performance history");
        }
    }
    
    /**
     * Get performance ranking
     */
    @GetMapping("/performance/ranking")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<VendorDTO>>> getPerformanceRanking(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "5") Integer minTransactions,
            HttpServletRequest request) {
        
        logger.info("Fetching performance ranking for category: {}", category);
        
        try {
            List<VendorDTO> ranking = vendorService.getPerformanceRanking(category, minTransactions);
            return ResponseEntity.ok(
                responseBuilder.success("Performance ranking retrieved successfully", ranking)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching performance ranking: ", e);
            throw new ServerErrorException("Failed to fetch performance ranking");
        }
    }
    
    /**
     * Get top performing vendors
     */
    @GetMapping("/top-performers")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<VendorDTO>>> getTopPerformingVendors(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching top {} performing vendors for category: {}", limit, category);
        
        try {
            List<VendorDTO> topVendors = vendorService.getTopPerformingVendors(category, limit);
            return ResponseEntity.ok(
                responseBuilder.success("Top performing vendors retrieved successfully", topVendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching top performing vendors: ", e);
            throw new ServerErrorException("Failed to fetch top performing vendors");
        }
    }
    
    // === Vendor Portal Integration ===
    
    /**
     * Enable portal access for vendor
     */
    @PostMapping("/{vendorId}/portal-access")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<VendorDTO>> enablePortalAccess(
            @PathVariable String vendorId,
            @RequestParam String portalUsername,
            @RequestParam String accessLevel,
            HttpServletRequest request) {
        
        logger.info("Enabling portal access for vendor: {}", vendorId);
        
        try {
            VendorDTO vendor = vendorService.enablePortalAccess(vendorId, portalUsername, accessLevel);
            return ResponseEntity.ok(
                responseBuilder.success("Portal access enabled successfully", vendor)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error enabling portal access: ", e);
            throw new ServerErrorException("Failed to enable portal access");
        }
    }
    
    /**
     * Send notification to vendor
     */
    @PostMapping("/{vendorId}/notify")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<Void>> sendVendorNotification(
            @PathVariable String vendorId,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam(defaultValue = "EMAIL") String notificationType,
            HttpServletRequest request) {
        
        logger.info("Sending {} notification to vendor: {}", notificationType, vendorId);
        
        try {
            vendorService.sendVendorNotification(vendorId, subject, message, notificationType);
            return ResponseEntity.ok(
                responseBuilder.success("Notification sent successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending notification: ", e);
            throw new ServerErrorException("Failed to send notification");
        }
    }
    
    /**
     * Get vendor portal activity
     */
    @GetMapping("/{vendorId}/portal-activity")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPortalActivity(
            @PathVariable String vendorId,
            HttpServletRequest request) {
        
        logger.info("Fetching portal activity for vendor: {}", vendorId);
        
        try {
            Map<String, Object> activity = vendorService.getPortalActivity(vendorId);
            return ResponseEntity.ok(
                responseBuilder.success("Portal activity retrieved successfully", activity)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Vendor not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching portal activity: ", e);
            throw new ServerErrorException("Failed to fetch portal activity");
        }
    }
    
    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Object>> bulkCreateVendors(
        @RequestBody Map<String, Object> requestData) {

        try {
            // Extract vendors from the request data
            List<VendorDTO> vendors = extractVendorsFromRequest(requestData);
            
            if (vendors == null || vendors.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Vendors list cannot be empty"));
            }

            // Extract deviceId and ipAddress
            String deviceId = (String) requestData.get("deviceId");
            String ipAddress = (String) requestData.get("ipAddress");
            
            // Set audit fields for each vendor
            String userId = getCurrentUserId();
            vendors.forEach(vendor -> {
                vendor.setInsertUser(userId);
                vendor.setUpdateUser(userId);
                vendor.setDeviceId(deviceId);
                vendor.setIpAddress(ipAddress);
                vendor.setInsertDate(LocalDateTime.now());
                vendor.setUpdateDate(LocalDateTime.now());
            });

            BulkOperationResult<?> result = vendorService.bulkCreateVendors(vendors);

            return ResponseEntity.ok(ApiResponse.success("Vendors created successfully", result));

        } catch (Exception e) {
            logger.error("Error in bulk create vendors", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to create vendors: " + e.getMessage()));
        }
    }
    
    /**
     * Extract vendors list from request data with numeric keys
     */
    private List<VendorDTO> extractVendorsFromRequest(Map<String, Object> requestData) {
        List<VendorDTO> vendors = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();
        
        // Look for numeric keys in the request data
        for (Map.Entry<String, Object> entry : requestData.entrySet()) {
            String key = entry.getKey();
            
            // Skip non-numeric keys (deviceId, ipAddress, etc.)
            if (key.matches("\\d+")) {
                try {
                    // Convert the object to VendorDTO
                    VendorDTO vendor = objectMapper.convertValue(entry.getValue(), VendorDTO.class);
                    vendors.add(vendor);
                } catch (Exception e) {
                    logger.warn("Failed to convert vendor data for key: " + key, e);
                }
            }
        }
        
        return vendors;
    }
    
    /**
     * Bulk update vendor status
     */
    @PutMapping("/bulk/status")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<VendorDTO>>> bulkUpdateVendorStatus(
            @RequestBody List<String> vendorIds,
            @RequestParam String newStatus,
            @RequestParam(required = false) String remarks,
            HttpServletRequest request) {
        
        logger.info("Bulk updating status for {} vendors to: {}", vendorIds.size(), newStatus);
        
        try {
            BulkOperationResult<VendorDTO> result = vendorService.bulkUpdateVendorStatus(vendorIds, newStatus, remarks);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All vendor statuses updated successfully" : 
                "Bulk status update completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk status update: ", e);
            throw new ServerErrorException("Failed to update vendor statuses in bulk");
        }
    }
    
    /**
     * Bulk process approvals
     */
    @PutMapping("/bulk/approvals")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<String>>> bulkProcessApprovals(
            @RequestBody List<String> vendorIds,
            @RequestParam String decision,
            @RequestParam(required = false) String remarks,
            HttpServletRequest request) {
        
        logger.info("Bulk processing approvals for {} vendors: {}", vendorIds.size(), decision);
        
        try {
            BulkOperationResult<String> result = vendorService.bulkProcessApprovals(vendorIds, decision, remarks);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All approvals processed successfully" : 
                "Bulk approval processing completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk approval processing: ", e);
            throw new ServerErrorException("Failed to process approvals in bulk");
        }
    }
    
    // === Validation ===
    
    /**
     * Check vendor code uniqueness
     */
    @GetMapping("/validate/vendor-code/{vendorCode}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkVendorCodeUniqueness(
            @PathVariable String vendorCode,
            @RequestParam(required = false) String excludeId,
            HttpServletRequest request) {
        
        logger.info("Checking uniqueness for vendor code: {}", vendorCode);
        
        try {
            boolean isUnique = vendorService.isVendorCodeUnique(vendorCode, excludeId);
            Map<String, Boolean> response = Map.of("isUnique", isUnique);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor code validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating vendor code: ", e);
            throw new ServerErrorException("Failed to validate vendor code");
        }
    }
    
    /**
     * Check GST number uniqueness
     */
    @GetMapping("/validate/gst/{gstNumber}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkGSTNumberUniqueness(
            @PathVariable String gstNumber,
            @RequestParam(required = false) String excludeId,
            HttpServletRequest request) {
        
        logger.info("Checking uniqueness for GST number: {}", gstNumber);
        
        try {
            boolean isUnique = vendorService.isGSTNumberUnique(gstNumber, excludeId);
            Map<String, Boolean> response = Map.of("isUnique", isUnique);
            return ResponseEntity.ok(
                responseBuilder.success("GST number validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating GST number: ", e);
            throw new ServerErrorException("Failed to validate GST number");
        }
    }
    
    /**
     * Check if vendor can be deleted
     */
    @GetMapping("/{vendorId}/can-delete")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canDeleteVendor(
            @PathVariable String vendorId,
            HttpServletRequest request) {
        
        logger.info("Checking if vendor {} can be deleted", vendorId);
        
        try {
            boolean canDelete = vendorService.canDeleteVendor(vendorId);
            Map<String, Boolean> response = Map.of("canDelete", canDelete);
            return ResponseEntity.ok(
                responseBuilder.success("Delete validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating vendor deletion: ", e);
            throw new ServerErrorException("Failed to validate vendor deletion");
        }
    }
    
    // === Analytics and Reporting ===
    
    /**
     * Get vendor statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVendorStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching vendor statistics");
        
        try {
            Map<String, Object> statistics = vendorService.getVendorStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Vendor statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching vendor statistics: ", e);
            throw new ServerErrorException("Failed to fetch vendor statistics");
        }
    }
    
    /**
     * Get vendor distribution analysis
     */
    @GetMapping("/analytics/distribution")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVendorDistributionAnalysis(
            HttpServletRequest request) {
        
        logger.info("Fetching vendor distribution analysis");
        
        try {
            Map<String, Object> analysis = vendorService.getVendorDistributionAnalysis();
            return ResponseEntity.ok(
                responseBuilder.success("Distribution analysis retrieved successfully", analysis)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching distribution analysis: ", e);
            throw new ServerErrorException("Failed to fetch distribution analysis");
        }
    }
    
    /**
     * Get vendor performance analytics
     */
    @GetMapping("/analytics/performance")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVendorPerformanceAnalytics(
            @RequestParam(required = false) String category,
            HttpServletRequest request) {
        
        logger.info("Fetching performance analytics for category: {}", category);
        
        try {
            Map<String, Object> analytics = vendorService.getVendorPerformanceAnalytics(category);
            return ResponseEntity.ok(
                responseBuilder.success("Performance analytics retrieved successfully", analytics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching performance analytics: ", e);
            throw new ServerErrorException("Failed to fetch performance analytics");
        }
    }
    
    /**
     * Get vendor count by status
     */
    @GetMapping("/analytics/status-counts")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getVendorCountByStatus(
            HttpServletRequest request) {
        
        logger.info("Fetching vendor count by status");
        
        try {
            Map<String, Long> counts = vendorService.getVendorCountByStatus();
            return ResponseEntity.ok(
                responseBuilder.success("Status counts retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching status counts: ", e);
            throw new ServerErrorException("Failed to fetch status counts");
        }
    }
    
    /**
     * Get vendors requiring attention
     */
    @GetMapping("/requiring-attention")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<VendorDTO>>> getVendorsRequiringAttention(
            HttpServletRequest request) {
        
        logger.info("Fetching vendors requiring attention");
        
        try {
            List<VendorDTO> vendors = vendorService.getVendorsRequiringAttention();
            return ResponseEntity.ok(
                responseBuilder.success("Vendors requiring attention retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching vendors requiring attention: ", e);
            throw new ServerErrorException("Failed to fetch vendors requiring attention");
        }
    }
    
    /**
     * Export vendors data
     */
    @PostMapping("/export")
    @PreAuthorize("hasAnyRole('Admin', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exportVendors(
            @RequestBody(required = false) List<String> vendorIds,
            @RequestParam(defaultValue = "EXCEL") String exportFormat,
            @RequestParam(defaultValue = "true") boolean includePerformanceData,
            HttpServletRequest request) {
        
        logger.info("Exporting vendors data in {} format", exportFormat);
        
        try {
            Map<String, Object> exportResult = vendorService.exportVendors(vendorIds, exportFormat, includePerformanceData);
            return ResponseEntity.ok(
                responseBuilder.success("Export initiated successfully", exportResult)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error exporting vendors: ", e);
            throw new ServerErrorException("Failed to export vendors");
        }
    }
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null && authentication.isAuthenticated()) {
            	CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
                // HITS 20250827
                // return authentication.getName();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.debug("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
}