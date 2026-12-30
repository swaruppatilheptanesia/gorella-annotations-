package com.heptanesia.gorealla.controller.procurement;

import com.heptanesia.gorealla.dto.procurement.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.procurement.RFQsService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/rfqs")
public class RFQsController {
    
    private static final Logger logger = LoggerFactory.getLogger(RFQsController.class);
    
    private final RFQsService rfqsService;
    private final ApiResponseBuilder responseBuilder;
    
    public RFQsController(RFQsService rfqsService, 
                         ApiResponseBuilder responseBuilder) {
        this.rfqsService = rfqsService;
        this.responseBuilder = responseBuilder;
    }
    
    // === CRUD Operations ===
    
    /**
     * Create new RFQ from approved indent
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQDTO>> createRFQ(
            @Valid @RequestBody CreateRFQRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new RFQ from indent: {}", request.getSourceIndentId());
        
        try {
            RFQDTO createdRFQ = rfqsService.createRFQ(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("RFQ created successfully", createdRFQ)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating RFQ: ", e);
            throw new ServerErrorException("Failed to create RFQ");
        }
    }
    
    /**
     * Get RFQ by ID
     */
    @GetMapping("/{rfqId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<RFQDTO>> getRFQById(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQ with ID: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.getRFQById(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ retrieved successfully", rfq)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching RFQ: ", e);
            throw new ServerErrorException("Failed to fetch RFQ");
        }
    }
    
    /**
     * Get RFQ by number
     */
    @GetMapping("/number/{rfqNumber}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<RFQDTO>> getRFQByNumber(
            @PathVariable String rfqNumber,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQ with number: {}", rfqNumber);
        
        try {
            RFQDTO rfq = rfqsService.getRFQByNumber(rfqNumber);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ retrieved successfully", rfq)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching RFQ: ", e);
            throw new ServerErrorException("Failed to fetch RFQ");
        }
    }
    
    /**
     * Update RFQ
     */
    @PutMapping("/{rfqId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQDTO>> updateRFQ(
            @PathVariable String rfqId,
            @Valid @RequestBody RFQDTO rfqDTO,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating RFQ: {}", rfqId);
        
        try {
            RFQDTO updatedRFQ = rfqsService.updateRFQ(rfqId, rfqDTO);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ updated successfully", updatedRFQ)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Business rule violation: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating RFQ: ", e);
            throw new ServerErrorException("Failed to update RFQ");
        }
    }
    
    /**
     * Delete RFQ (soft delete)
     */
    @DeleteMapping("/{rfqId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> deleteRFQ(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Deleting RFQ: {}", rfqId);
        
        try {
            rfqsService.deleteRFQ(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ deleted successfully", "RFQ " + rfqId + " has been deleted")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete RFQ: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting RFQ: ", e);
            throw new ServerErrorException("Failed to delete RFQ");
        }
    }
    
    // === Search and Listing Operations ===
    
    /**
     * Get all RFQs with pagination
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<RFQDTO>>> getAllRFQs(
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all RFQs with pagination");
        
        try {
            Page<RFQDTO> rfqs = rfqsService.getAllRFQs(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching RFQs: ", e);
            throw new ServerErrorException("Failed to fetch RFQs");
        }
    }
    
    /**
     * Search RFQs
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<RFQDTO>>> searchRFQs(
            @RequestParam(required = false) String searchTerm,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching RFQs with term: {}", searchTerm);
        
        try {
            Page<RFQDTO> rfqs = rfqsService.searchRFQs(searchTerm, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("RFQs search completed", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching RFQs: ", e);
            throw new ServerErrorException("Failed to search RFQs");
        }
    }
    
    /**
     * Advanced search with filters
     */
    @PostMapping("/search/advanced")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<RFQDTO>>> searchRFQsWithFilters(
            @Valid @RequestBody RFQSearchRequest searchRequest,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Advanced search for RFQs with filters");
        
        try {
            Page<RFQDTO> rfqs = rfqsService.getRFQsWithFilters(searchRequest, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Advanced search completed", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in advanced search: ", e);
            throw new ServerErrorException("Failed to perform advanced search");
        }
    }
    
    /**
     * Get RFQs by project
     */
    @GetMapping("/project/{projectNodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<RFQDTO>>> getRFQsByProject(
            @PathVariable String projectNodeId,
            @PageableDefault(size = 20, sort = "rfqDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs for project: {}", projectNodeId);
        
        try {
            Page<RFQDTO> rfqs = rfqsService.getRFQsByProject(projectNodeId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Project RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project RFQs: ", e);
            throw new ServerErrorException("Failed to fetch project RFQs");
        }
    }
    
    /**
     * Get RFQs by source indent
     */
    @GetMapping("/indent/{indentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<RFQDTO>>> getRFQsBySourceIndent(
            @PathVariable String indentId,
            @PageableDefault(size = 20, sort = "rfqDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs for indent: {}", indentId);
        
        try {
            Page<RFQDTO> rfqs = rfqsService.getRFQsBySourceIndent(indentId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Indent RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching indent RFQs: ", e);
            throw new ServerErrorException("Failed to fetch indent RFQs");
        }
    }
    
    // === Status-based Operations ===
    
    /**
     * Get RFQs by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRFQsByStatus(
            @PathVariable String status,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs with status: {}", status);
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRFQsByStatus(status);
            return ResponseEntity.ok(
                responseBuilder.success("RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching RFQs by status: ", e);
            throw new ServerErrorException("Failed to fetch RFQs by status");
        }
    }
    
    /**
     * Get RFQs by approval status
     */
    @GetMapping("/status/approval/{approvalStatus}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRFQsByApprovalStatus(
            @PathVariable String approvalStatus,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs with approval status: {}", approvalStatus);
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRFQsByApprovalStatus(approvalStatus);
            return ResponseEntity.ok(
                responseBuilder.success("RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching RFQs by approval status: ", e);
            throw new ServerErrorException("Failed to fetch RFQs by approval status");
        }
    }
    
    /**
     * Get RFQs by evaluation status
     */
    @GetMapping("/status/evaluation/{evaluationStatus}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRFQsByEvaluationStatus(
            @PathVariable String evaluationStatus,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs with evaluation status: {}", evaluationStatus);
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRFQsByEvaluationStatus(evaluationStatus);
            return ResponseEntity.ok(
                responseBuilder.success("RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching RFQs by evaluation status: ", e);
            throw new ServerErrorException("Failed to fetch RFQs by evaluation status");
        }
    }
    
    /**
     * Get pending RFQs
     */
    @GetMapping("/status/pending")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getPendingRFQs(
            HttpServletRequest request) {
        
        logger.info("Fetching pending RFQs");
        
        try {
            List<RFQDTO> rfqs = rfqsService.getPendingRFQs();
            return ResponseEntity.ok(
                responseBuilder.success("Pending RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching pending RFQs: ", e);
            throw new ServerErrorException("Failed to fetch pending RFQs");
        }
    }
    
    /**
     * Get approved RFQs
     */
    @GetMapping("/status/approval/approved")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getApprovedRFQs(
            HttpServletRequest request) {
        
        logger.info("Fetching approved RFQs");
        
        try {
            List<RFQDTO> rfqs = rfqsService.getApprovedRFQs();
            return ResponseEntity.ok(
                responseBuilder.success("Approved RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching approved RFQs: ", e);
            throw new ServerErrorException("Failed to fetch approved RFQs");
        }
    }
    
    /**
     * Get overdue RFQs
     */
    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getOverdueRFQs(
            HttpServletRequest request) {
        
        logger.info("Fetching overdue RFQs");
        
        try {
            List<RFQDTO> rfqs = rfqsService.getOverdueRFQs();
            return ResponseEntity.ok(
                responseBuilder.success("Overdue RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching overdue RFQs: ", e);
            throw new ServerErrorException("Failed to fetch overdue RFQs");
        }
    }
    
    /**
     * Get RFQs awaiting vendor response
     */
    @GetMapping("/awaiting-response")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRFQsAwaitingVendorResponse(
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs awaiting vendor response");
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRFQsAwaitingVendorResponse();
            return ResponseEntity.ok(
                responseBuilder.success("RFQs awaiting response retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching RFQs awaiting response: ", e);
            throw new ServerErrorException("Failed to fetch RFQs awaiting response");
        }
    }
    
    /**
     * Get RFQs by location
     */
    @GetMapping("/location/{locationId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRFQsByLocation(
            @PathVariable String locationId,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs for location: {}", locationId);
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRFQsByLocation(locationId);
            return ResponseEntity.ok(
                responseBuilder.success("Location RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching location RFQs: ", e);
            throw new ServerErrorException("Failed to fetch location RFQs");
        }
    }
    
    /**
     * Get RFQs by date range
     */
    @GetMapping("/date-range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRFQsByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs between {} and {}", startDate, endDate);
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRFQsByDateRange(startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching RFQs by date range: ", e);
            throw new ServerErrorException("Failed to fetch RFQs by date range");
        }
    }
    
    /**
     * Get RFQs due by date
     */
    @GetMapping("/due-by/{date}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRFQsDueByDate(
            @PathVariable LocalDate date,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs due by: {}", date);
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRFQsDueByDate(date);
            return ResponseEntity.ok(
                responseBuilder.success("RFQs due by date retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching RFQs due by date: ", e);
            throw new ServerErrorException("Failed to fetch RFQs due by date");
        }
    }
    
    /**
     * Get recent RFQs
     */
    @GetMapping("/recent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRecentRFQs(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching recent {} RFQs", limit);
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRecentRFQs(limit);
            return ResponseEntity.ok(
                responseBuilder.success("Recent RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recent RFQs: ", e);
            throw new ServerErrorException("Failed to fetch recent RFQs");
        }
    }
    
    // === RFQ Items Operations ===
    
    /**
     * Get RFQ items
     */
    @GetMapping("/{rfqId}/items")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQItemDTO>>> getRFQItems(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Fetching items for RFQ: {}", rfqId);
        
        try {
            List<RFQItemDTO> items = rfqsService.getRFQItems(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching RFQ items: ", e);
            throw new ServerErrorException("Failed to fetch RFQ items");
        }
    }
    
    /**
     * Get RFQ item by ID
     */
    @GetMapping("/items/{itemId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<RFQItemDTO>> getRFQItemById(
            @PathVariable String itemId,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQ item with ID: {}", itemId);
        
        try {
            RFQItemDTO item = rfqsService.getRFQItemById(itemId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ item retrieved successfully", item)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching RFQ item: ", e);
            throw new ServerErrorException("Failed to fetch RFQ item");
        }
    }
    
    /**
     * Add item to RFQ
     */
    @PostMapping("/{rfqId}/items")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQItemDTO>> addRFQItem(
            @PathVariable String rfqId,
            @Valid @RequestBody RFQItemDTO itemDTO,
            HttpServletRequest httpRequest) {
        
        logger.info("Adding item to RFQ: {}", rfqId);
        
        try {
            RFQItemDTO item = rfqsService.addRFQItem(rfqId, itemDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("RFQ item added successfully", item)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot add item: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error adding RFQ item: ", e);
            throw new ServerErrorException("Failed to add RFQ item");
        }
    }
    
    /**
     * Update RFQ item
     */
    @PutMapping("/{rfqId}/items/{itemId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQItemDTO>> updateRFQItem(
            @PathVariable String rfqId,
            @PathVariable String itemId,
            @Valid @RequestBody RFQItemDTO itemDTO,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating item: {} in RFQ: {}", itemId, rfqId);
        
        try {
            RFQItemDTO item = rfqsService.updateRFQItem(rfqId, itemId, itemDTO);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ item updated successfully", item)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot update item: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating RFQ item: ", e);
            throw new ServerErrorException("Failed to update RFQ item");
        }
    }
    
    /**
     * Remove item from RFQ
     */
    @DeleteMapping("/{rfqId}/items/{itemId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> removeRFQItem(
            @PathVariable String rfqId,
            @PathVariable String itemId,
            HttpServletRequest httpRequest) {
        
        logger.info("Removing item: {} from RFQ: {}", itemId, rfqId);
        
        try {
            rfqsService.removeRFQItem(rfqId, itemId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ item removed successfully", 
                    "Item " + itemId + " has been removed from RFQ " + rfqId)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot remove item: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error removing RFQ item: ", e);
            throw new ServerErrorException("Failed to remove RFQ item");
        }
    }
    
    // === RFQ Vendors Operations ===
    
    /**
     * Get RFQ vendors
     */
    @GetMapping("/{rfqId}/vendors")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RFQVendorDTO>>> getRFQVendors(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Fetching vendors for RFQ: {}", rfqId);
        
        try {
            List<RFQVendorDTO> vendors = rfqsService.getRFQVendors(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ vendors retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching RFQ vendors: ", e);
            throw new ServerErrorException("Failed to fetch RFQ vendors");
        }
    }
    
    /**
     * Get RFQ vendor by ID
     */
    @GetMapping("/vendors/{rfqVendorId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> getRFQVendorById(
            @PathVariable String rfqVendorId,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQ vendor with ID: {}", rfqVendorId);
        
        try {
            RFQVendorDTO vendor = rfqsService.getRFQVendorById(rfqVendorId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ vendor retrieved successfully", vendor)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ vendor not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching RFQ vendor: ", e);
            throw new ServerErrorException("Failed to fetch RFQ vendor");
        }
    }
    
    /**
     * Add vendor to RFQ
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> addVendorToRFQ(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @RequestParam(required = false) String invitationMethod,
            @RequestParam(required = false) String vendorNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Adding vendor {} to RFQ: {}", vendorId, rfqId);
        
        try {
            RFQVendorDTO vendor = rfqsService.addVendorToRFQ(rfqId, vendorId, invitationMethod, vendorNotes);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Vendor added to RFQ successfully", vendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot add vendor: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error adding vendor to RFQ: ", e);
            throw new ServerErrorException("Failed to add vendor to RFQ");
        }
    }
    
    /**
     * Update RFQ vendor
     */
    @PutMapping("/{rfqId}/vendors/{vendorId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> updateRFQVendor(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @Valid @RequestBody RFQVendorDTO vendorDTO,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating vendor {} in RFQ: {}", vendorId, rfqId);
        
        try {
            RFQVendorDTO vendor = rfqsService.updateRFQVendor(rfqId, vendorId, vendorDTO);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ vendor updated successfully", vendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot update vendor: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating RFQ vendor: ", e);
            throw new ServerErrorException("Failed to update RFQ vendor");
        }
    }
    
    /**
     * Remove vendor from RFQ
     */
    @DeleteMapping("/{rfqId}/vendors/{vendorId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> removeVendorFromRFQ(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            HttpServletRequest httpRequest) {
        
        logger.info("Removing vendor {} from RFQ: {}", vendorId, rfqId);
        
        try {
            rfqsService.removeVendorFromRFQ(rfqId, vendorId);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor removed from RFQ successfully", 
                    "Vendor " + vendorId + " has been removed from RFQ " + rfqId)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot remove vendor: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error removing vendor from RFQ: ", e);
            throw new ServerErrorException("Failed to remove vendor from RFQ");
        }
    }
    
    /**
     * Bulk invite vendors
     */
    @PostMapping("/{rfqId}/vendors/bulk-invite")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> bulkInviteVendors(
            @PathVariable String rfqId,
            @RequestBody List<String> vendorIds,
            @RequestParam(required = false) String invitationMethod,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk inviting {} vendors to RFQ: {}", vendorIds.size(), rfqId);
        
        try {
            rfqsService.bulkInviteVendors(rfqId, vendorIds, invitationMethod);
            return ResponseEntity.ok(
                responseBuilder.success("Vendors invited successfully", 
                    vendorIds.size() + " vendors have been invited to RFQ")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error bulk inviting vendors: ", e);
            throw new ServerErrorException("Failed to bulk invite vendors");
        }
    }
    
    // === Approval Operations ===
    
    /**
     * Submit RFQ for approval
     */
    @PostMapping("/{rfqId}/submit")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQDTO>> submitForApproval(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Submitting RFQ for approval: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.submitForApproval(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ submitted for approval successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot submit RFQ: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error submitting RFQ: ", e);
            throw new ServerErrorException("Failed to submit RFQ for approval");
        }
    }
    
    /**
     * Approve RFQ
     */
    @PostMapping("/{rfqId}/approve")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> approveRFQ(
            @PathVariable String rfqId,
            @RequestParam(required = false) String approvalNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Approving RFQ: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.approveRFQ(rfqId, approvalNotes);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ approved successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot approve RFQ: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error approving RFQ: ", e);
            throw new ServerErrorException("Failed to approve RFQ");
        }
    }
    
    /**
     * Reject RFQ
     */
    @PostMapping("/{rfqId}/reject")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> rejectRFQ(
            @PathVariable String rfqId,
            @RequestParam String rejectionReason,
            HttpServletRequest httpRequest) {
        
        logger.info("Rejecting RFQ: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.rejectRFQ(rfqId, rejectionReason);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ rejected successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot reject RFQ: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error rejecting RFQ: ", e);
            throw new ServerErrorException("Failed to reject RFQ");
        }
    }
    
    /**
     * Cancel RFQ
     */
    @PostMapping("/{rfqId}/cancel")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> cancelRFQ(
            @PathVariable String rfqId,
            @RequestParam String cancellationReason,
            HttpServletRequest httpRequest) {
        
        logger.info("Cancelling RFQ: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.cancelRFQ(rfqId, cancellationReason);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ cancelled successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot cancel RFQ: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error cancelling RFQ: ", e);
            throw new ServerErrorException("Failed to cancel RFQ");
        }
    }
    
    // === Workflow Operations ===
    
    /**
     * Send RFQ to vendors
     */
    @PostMapping("/{rfqId}/send")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQDTO>> sendRFQToVendors(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Sending RFQ to vendors: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.sendRFQToVendors(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ sent to vendors successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot send RFQ: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending RFQ: ", e);
            throw new ServerErrorException("Failed to send RFQ to vendors");
        }
    }
    
    /**
     * Close RFQ
     */
    @PostMapping("/{rfqId}/close")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> closeRFQ(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Closing RFQ: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.closeRFQ(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ closed successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot close RFQ: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error closing RFQ: ", e);
            throw new ServerErrorException("Failed to close RFQ");
        }
    }
    
    /**
     * Reopen RFQ
     */
    @PostMapping("/{rfqId}/reopen")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> reopenRFQ(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Reopening RFQ: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.reopenRFQ(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ reopened successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot reopen RFQ: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error reopening RFQ: ", e);
            throw new ServerErrorException("Failed to reopen RFQ");
        }
    }
    
    /**
     * Update RFQ status
     */
    @PutMapping("/{rfqId}/status")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> updateRFQStatus(
            @PathVariable String rfqId,
            @RequestParam String rfqStatus,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating RFQ status: {} to {}", rfqId, rfqStatus);
        
        try {
            RFQDTO rfq = rfqsService.updateRFQStatus(rfqId, rfqStatus);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ status updated successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating RFQ status: ", e);
            throw new ServerErrorException("Failed to update RFQ status");
        }
    }
    
    /**
     * Move to next approval step
     */
    @PostMapping("/{rfqId}/workflow/next-step")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> moveToNextApprovalStep(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Moving RFQ {} to next approval step", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.moveToNextApprovalStep(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ moved to next approval step successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot move to next step: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error moving to next approval step: ", e);
            throw new ServerErrorException("Failed to move to next approval step");
        }
    }
    
    /**
     * Assign approval workflow
     */
    @PutMapping("/{rfqId}/workflow/assign")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> assignApprovalWorkflow(
            @PathVariable String rfqId,
            @RequestParam String workflowId,
            HttpServletRequest httpRequest) {
        
        logger.info("Assigning workflow {} to RFQ {}", workflowId, rfqId);
        
        try {
            RFQDTO rfq = rfqsService.assignApprovalWorkflow(rfqId, workflowId);
            return ResponseEntity.ok(
                responseBuilder.success("Approval workflow assigned successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error assigning workflow: ", e);
            throw new ServerErrorException("Failed to assign approval workflow");
        }
    }
    
    /**
     * Get RFQs pending approval for user
     */
    @GetMapping("/pending-approval/user/{userId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRFQsPendingApprovalForUser(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQs pending approval for user: {}", userId);
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRFQsPendingApprovalForUser(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Pending approval RFQs retrieved successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching pending approval RFQs: ", e);
            throw new ServerErrorException("Failed to fetch pending approval RFQs");
        }
    }
    
    // === Vendor Response Operations ===
    
    /**
     * Record vendor response
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/response")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> recordVendorResponse(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @RequestParam String vendorStatus,
            @RequestParam(required = false) String responseNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Recording vendor response for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        try {
            RFQVendorDTO vendor = rfqsService.recordVendorResponse(rfqId, vendorId, vendorStatus, responseNotes);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor response recorded successfully", vendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error recording vendor response: ", e);
            throw new ServerErrorException("Failed to record vendor response");
        }
    }
    
    /**
     * Record quotation submission
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/quotation")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> recordQuotationSubmission(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @RequestParam LocalDate validUntil,
            HttpServletRequest httpRequest) {
        
        logger.info("Recording quotation submission for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        try {
            RFQVendorDTO vendor = rfqsService.recordQuotationSubmission(rfqId, vendorId, validUntil);
            return ResponseEntity.ok(
                responseBuilder.success("Quotation submission recorded successfully", vendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot record quotation: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error recording quotation submission: ", e);
            throw new ServerErrorException("Failed to record quotation submission");
        }
    }
    
    /**
     * Record vendor decline
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/decline")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> recordVendorDecline(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @RequestParam String declineReason,
            HttpServletRequest httpRequest) {
        
        logger.info("Recording vendor decline for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        try {
            RFQVendorDTO vendor = rfqsService.recordVendorDecline(rfqId, vendorId, declineReason);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor decline recorded successfully", vendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error recording vendor decline: ", e);
            throw new ServerErrorException("Failed to record vendor decline");
        }
    }
    
    /**
     * Bulk update vendor status
     */
    @PutMapping("/{rfqId}/vendors/bulk-status")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> bulkUpdateVendorStatus(
            @PathVariable String rfqId,
            @RequestBody List<String> vendorIds,
            @RequestParam String vendorStatus,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating status for {} vendors in RFQ: {} to: {}", 
                   vendorIds.size(), rfqId, vendorStatus);
        
        try {
            rfqsService.bulkUpdateVendorStatus(rfqId, vendorIds, vendorStatus);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor statuses updated successfully", 
                    vendorIds.size() + " vendors have been updated to " + vendorStatus)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error bulk updating vendor status: ", e);
            throw new ServerErrorException("Failed to bulk update vendor status");
        }
    }
    
    // === Evaluation Operations ===
    
    /**
     * Start evaluation
     */
    @PostMapping("/{rfqId}/evaluation/start")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> startEvaluation(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Starting evaluation for RFQ: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.startEvaluation(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ evaluation started successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error starting evaluation: ", e);
            throw new ServerErrorException("Failed to start RFQ evaluation");
        }
    }
    
    /**
     * Evaluate vendor
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/evaluate")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> evaluateVendor(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @RequestParam BigDecimal score,
            @RequestParam(required = false) String evaluationNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Evaluating vendor for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        try {
            RFQVendorDTO vendor = rfqsService.evaluateVendor(rfqId, vendorId, score, evaluationNotes);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor evaluation completed successfully", vendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot evaluate vendor: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error evaluating vendor: ", e);
            throw new ServerErrorException("Failed to evaluate vendor");
        }
    }
    
    /**
     * Bulk evaluate vendors
     */
    @PostMapping("/{rfqId}/vendors/bulk-evaluate")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> bulkEvaluateVendors(
            @PathVariable String rfqId,
            @RequestBody Map<String, BigDecimal> vendorScores,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk evaluating {} vendors for RFQ: {}", vendorScores.size(), rfqId);
        
        try {
            rfqsService.bulkEvaluateVendors(rfqId, vendorScores);
            return ResponseEntity.ok(
                responseBuilder.success("Vendors evaluated successfully", 
                    vendorScores.size() + " vendors have been evaluated")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error bulk evaluating vendors: ", e);
            throw new ServerErrorException("Failed to bulk evaluate vendors");
        }
    }
    
    /**
     * Complete evaluation
     */
    @PostMapping("/{rfqId}/evaluation/complete")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQDTO>> completeEvaluation(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Completing evaluation for RFQ: {}", rfqId);
        
        try {
            RFQDTO rfq = rfqsService.completeEvaluation(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ evaluation completed successfully", rfq)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error completing evaluation: ", e);
            throw new ServerErrorException("Failed to complete RFQ evaluation");
        }
    }
    
    /**
     * Get vendor evaluations
     */
    @GetMapping("/{rfqId}/evaluations")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<RFQVendorDTO>>> getVendorEvaluations(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Fetching vendor evaluations for RFQ: {}", rfqId);
        
        try {
            List<RFQVendorDTO> evaluations = rfqsService.getVendorEvaluations(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor evaluations retrieved successfully", evaluations)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching vendor evaluations: ", e);
            throw new ServerErrorException("Failed to fetch vendor evaluations");
        }
    }
    
    /**
     * Select vendor
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/select")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> selectVendor(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @RequestParam(required = false) String selectionReason,
            HttpServletRequest httpRequest) {
        
        logger.info("Selecting vendor for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        try {
            RFQVendorDTO vendor = rfqsService.selectVendor(rfqId, vendorId, selectionReason);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor selected successfully", vendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot select vendor: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error selecting vendor: ", e);
            throw new ServerErrorException("Failed to select vendor");
        }
    }
    
    /**
     * Reject vendor
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/reject")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<RFQVendorDTO>> rejectVendor(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @RequestParam String rejectionReason,
            HttpServletRequest httpRequest) {
        
        logger.info("Rejecting vendor for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        try {
            RFQVendorDTO vendor = rfqsService.rejectVendor(rfqId, vendorId, rejectionReason);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor rejected successfully", vendor)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error rejecting vendor: ", e);
            throw new ServerErrorException("Failed to reject vendor");
        }
    }
    
    // === Communication Operations ===
    
    /**
     * Send RFQ invitation to vendor
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/send-invitation")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> sendRFQInvitation(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            HttpServletRequest httpRequest) {
        
        logger.info("Sending RFQ invitation to vendor: {}", vendorId);
        
        try {
            rfqsService.sendRFQInvitation(rfqId, vendorId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ invitation sent successfully", 
                    "Invitation sent to vendor " + vendorId)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending RFQ invitation: ", e);
            throw new ServerErrorException("Failed to send RFQ invitation");
        }
    }
    
    /**
     * Send reminder to vendor
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/send-reminder")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> sendRFQReminder(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            HttpServletRequest httpRequest) {
        
        logger.info("Sending RFQ reminder to vendor: {}", vendorId);
        
        try {
            rfqsService.sendRFQReminder(rfqId, vendorId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ reminder sent successfully", 
                    "Reminder sent to vendor " + vendorId)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending RFQ reminder: ", e);
            throw new ServerErrorException("Failed to send RFQ reminder");
        }
    }
    
    /**
     * Send bulk reminders to all vendors
     */
    @PostMapping("/{rfqId}/vendors/send-bulk-reminders")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> sendBulkReminders(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Sending bulk reminders for RFQ: {}", rfqId);
        
        try {
            rfqsService.sendBulkReminders(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Bulk reminders sent successfully", 
                    "Reminders sent to all pending vendors")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending bulk reminders: ", e);
            throw new ServerErrorException("Failed to send bulk reminders");
        }
    }
    
    /**
     * Record communication with vendor
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/communication")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> recordCommunication(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @RequestParam String communicationNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Recording communication for RFQ: {}, Vendor: {}", rfqId, vendorId);
        
        try {
            rfqsService.recordCommunication(rfqId, vendorId, communicationNotes);
            return ResponseEntity.ok(
                responseBuilder.success("Communication recorded successfully", 
                    "Communication with vendor " + vendorId + " has been recorded")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error recording communication: ", e);
            throw new ServerErrorException("Failed to record communication");
        }
    }
    
    // === Follow-up Operations ===
    
    /**
     * Schedule follow-up with vendor
     */
    @PostMapping("/{rfqId}/vendors/{vendorId}/schedule-followup")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> scheduleFollowUp(
            @PathVariable String rfqId,
            @PathVariable String vendorId,
            @RequestParam LocalDate followUpDate,
            HttpServletRequest httpRequest) {
        
        logger.info("Scheduling follow-up for RFQ: {}, Vendor: {} on {}", rfqId, vendorId, followUpDate);
        
        try {
            rfqsService.scheduleFollowUp(rfqId, vendorId, followUpDate);
            return ResponseEntity.ok(
                responseBuilder.success("Follow-up scheduled successfully", 
                    "Follow-up with vendor " + vendorId + " scheduled for " + followUpDate)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error scheduling follow-up: ", e);
            throw new ServerErrorException("Failed to schedule follow-up");
        }
    }
    
    /**
     * Get vendors requiring follow-up
     */
    @GetMapping("/followups/{date}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<List<RFQVendorDTO>>> getVendorsRequiringFollowUp(
            @PathVariable LocalDate date,
            HttpServletRequest request) {
        
        logger.info("Fetching vendors requiring follow-up for date: {}", date);
        
        try {
            List<RFQVendorDTO> vendors = rfqsService.getVendorsRequiringFollowUp(date);
            return ResponseEntity.ok(
                responseBuilder.success("Follow-up vendors retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching follow-up vendors: ", e);
            throw new ServerErrorException("Failed to fetch follow-up vendors");
        }
    }
    
    /**
     * Get overdue follow-ups
     */
    @GetMapping("/followups/overdue")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<List<RFQVendorDTO>>> getOverdueFollowUps(
            HttpServletRequest request) {
        
        logger.info("Fetching overdue follow-ups");
        
        try {
            List<RFQVendorDTO> vendors = rfqsService.getOverdueFollowUps();
            return ResponseEntity.ok(
                responseBuilder.success("Overdue follow-ups retrieved successfully", vendors)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching overdue follow-ups: ", e);
            throw new ServerErrorException("Failed to fetch overdue follow-ups");
        }
    }
    
    // === Notification Operations ===
    
    /**
     * Send RFQ notification
     */
    @PostMapping("/{rfqId}/notifications/send")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> sendRFQNotification(
            @PathVariable String rfqId,
            @RequestParam String notificationType,
            @RequestBody List<String> recipientIds,
            HttpServletRequest httpRequest) {
        
        logger.info("Sending RFQ notification: {} for RFQ: {}", notificationType, rfqId);
        
        try {
            rfqsService.sendRFQNotification(rfqId, notificationType, recipientIds);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ notification sent successfully", 
                    "Notification sent to " + recipientIds.size() + " recipients")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending notification: ", e);
            throw new ServerErrorException("Failed to send RFQ notification");
        }
    }
    
    /**
     * Send approval reminder
     */
    @PostMapping("/{rfqId}/notifications/approval-reminder")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> sendApprovalReminder(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Sending approval reminder for RFQ: {}", rfqId);
        
        try {
            rfqsService.sendApprovalReminder(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Approval reminder sent successfully", 
                    "Approval reminder sent for RFQ " + rfqId)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending approval reminder: ", e);
            throw new ServerErrorException("Failed to send approval reminder");
        }
    }
    
    /**
     * Send quotation due reminder
     */
    @PostMapping("/{rfqId}/notifications/quotation-due-reminder")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> sendQuotationDueReminder(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Sending quotation due reminder for RFQ: {}", rfqId);
        
        try {
            rfqsService.sendQuotationDueReminder(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Quotation due reminder sent successfully", 
                    "Quotation due reminder sent for RFQ " + rfqId)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error sending quotation due reminder: ", e);
            throw new ServerErrorException("Failed to send quotation due reminder");
        }
    }
    
    // === Validation and Utility Operations ===
    
    /**
     * Generate new RFQ number
     */
    @GetMapping("/generate-number")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> generateRFQNumber(
            HttpServletRequest request) {
        
        logger.info("Generating new RFQ number");
        
        try {
            String rfqNumber = rfqsService.generateRFQNumber();
            return ResponseEntity.ok(
                responseBuilder.success("RFQ number generated successfully", rfqNumber)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating RFQ number: ", e);
            throw new ServerErrorException("Failed to generate RFQ number");
        }
    }
    
    /**
     * Validate if RFQ number is unique
     */
    @GetMapping("/validate-number/{rfqNumber}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> validateRFQNumber(
            @PathVariable String rfqNumber,
            HttpServletRequest request) {
        
        logger.info("Validating RFQ number: {}", rfqNumber);
        
        try {
            boolean isUnique = rfqsService.isRFQNumberUnique(rfqNumber);
            Map<String, Boolean> result = Map.of(
                "isUnique", isUnique,
                "isAvailable", isUnique
            );
            return ResponseEntity.ok(
                responseBuilder.success("RFQ number validation completed", result)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating RFQ number: ", e);
            throw new ServerErrorException("Failed to validate RFQ number");
        }
    }
    
    /**
     * Check if RFQ can be edited
     */
    @GetMapping("/{rfqId}/can-edit")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Boolean>> canEditRFQ(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Checking if RFQ can be edited: {}", rfqId);
        
        try {
            boolean canEdit = rfqsService.canEditRFQ(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Edit permission checked successfully", canEdit)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error checking edit permission: ", e);
            throw new ServerErrorException("Failed to check edit permission");
        }
    }
    
    /**
     * Check if RFQ can be approved
     */
    @GetMapping("/{rfqId}/can-approve")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Boolean>> canApproveRFQ(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Checking if RFQ can be approved: {}", rfqId);
        
        try {
            boolean canApprove = rfqsService.canApproveRFQ(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Approval permission checked successfully", canApprove)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error checking approval permission: ", e);
            throw new ServerErrorException("Failed to check approval permission");
        }
    }
    
    /**
     * Check if RFQ can be sent
     */
    @GetMapping("/{rfqId}/can-send")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Boolean>> canSendRFQ(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Checking if RFQ can be sent: {}", rfqId);
        
        try {
            boolean canSend = rfqsService.canSendRFQ(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Send permission checked successfully", canSend)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error checking send permission: ", e);
            throw new ServerErrorException("Failed to check send permission");
        }
    }
    
    /**
     * Check if RFQ can be cancelled
     */
    @GetMapping("/{rfqId}/can-cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Boolean>> canCancelRFQ(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Checking if RFQ can be cancelled: {}", rfqId);
        
        try {
            boolean canCancel = rfqsService.canCancelRFQ(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Cancellation permission checked successfully", canCancel)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error checking cancellation permission: ", e);
            throw new ServerErrorException("Failed to check cancellation permission");
        }
    }
    
    /**
     * Recalculate RFQ totals
     */
    @PostMapping("/{rfqId}/recalculate")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> recalculateRFQTotals(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Recalculating totals for RFQ: {}", rfqId);
        
        try {
            rfqsService.recalculateRFQTotals(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ totals recalculated successfully", 
                    "Totals for RFQ " + rfqId + " have been recalculated")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error recalculating totals: ", e);
            throw new ServerErrorException("Failed to recalculate RFQ totals");
        }
    }
    
    /**
     * Update vendor counts
     */
    @PostMapping("/{rfqId}/update-vendor-counts")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> updateVendorCounts(
            @PathVariable String rfqId,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating vendor counts for RFQ: {}", rfqId);
        
        try {
            rfqsService.updateVendorCounts(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor counts updated successfully", 
                    "Vendor counts for RFQ " + rfqId + " have been updated")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating vendor counts: ", e);
            throw new ServerErrorException("Failed to update vendor counts");
        }
    }
    
    /**
     * Find duplicate RFQs
     */
    @GetMapping("/{rfqId}/duplicates")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getDuplicateRFQs(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Finding duplicate RFQs for: {}", rfqId);
        
        try {
            List<RFQDTO> duplicates = rfqsService.getDuplicateRFQs(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Duplicate RFQs retrieved successfully", duplicates)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error finding duplicate RFQs: ", e);
            throw new ServerErrorException("Failed to find duplicate RFQs");
        }
    }
    
    /**
     * Clone RFQ
     */
    @PostMapping("/{rfqId}/clone")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<RFQDTO>> cloneRFQ(
            @PathVariable String rfqId,
            @RequestParam String newRFQTitle,
            HttpServletRequest httpRequest) {
        
        logger.info("Cloning RFQ: {} with new title: {}", rfqId, newRFQTitle);
        
        try {
            RFQDTO clonedRFQ = rfqsService.cloneRFQ(rfqId, newRFQTitle);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("RFQ cloned successfully", clonedRFQ)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error cloning RFQ: ", e);
            throw new ServerErrorException("Failed to clone RFQ");
        }
    }
    
    // === Statistics and Analytics ===
    
    /**
     * Get RFQ statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRFQStatistics(
            @RequestParam(required = false) String projectNodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching RFQ statistics for project: {}", projectNodeId);
        
        try {
            Map<String, Object> statistics = rfqsService.getRFQStatistics(projectNodeId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching statistics: ", e);
            throw new ServerErrorException("Failed to fetch RFQ statistics");
        }
    }
    
    /**
     * Get vendor response statistics
     */
    @GetMapping("/{rfqId}/statistics/vendor-response")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVendorResponseStatistics(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Fetching vendor response statistics for RFQ: {}", rfqId);
        
        try {
            Map<String, Object> statistics = rfqsService.getVendorResponseStatistics(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor response statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching vendor response statistics: ", e);
            throw new ServerErrorException("Failed to fetch vendor response statistics");
        }
    }
    
    /**
     * Get evaluation statistics
     */
    @GetMapping("/{rfqId}/statistics/evaluation")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getEvaluationStatistics(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Fetching evaluation statistics for RFQ: {}", rfqId);
        
        try {
            Map<String, Object> statistics = rfqsService.getEvaluationStatistics(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("Evaluation statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching evaluation statistics: ", e);
            throw new ServerErrorException("Failed to fetch evaluation statistics");
        }
    }
    
    /**
     * Get dashboard metrics
     */
    @GetMapping("/dashboard")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardMetrics(
            @RequestParam(required = false) String userId,
            HttpServletRequest request) {
        
        logger.info("Fetching dashboard metrics for user: {}", userId);
        
        try {
            Map<String, Object> metrics = rfqsService.getDashboardMetrics(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Dashboard metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching dashboard metrics: ", e);
            throw new ServerErrorException("Failed to fetch dashboard metrics");
        }
    }
    
    // === Reports ===
    
    /**
     * Get RFQs for report
     */
    @PostMapping("/reports/rfqs")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<RFQDTO>>> getRFQsForReport(
            @Valid @RequestBody RFQReportRequest reportRequest,
            HttpServletRequest request) {
        
        logger.info("Generating RFQ report");
        
        try {
            List<RFQDTO> rfqs = rfqsService.getRFQsForReport(reportRequest);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ report generated successfully", rfqs)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating RFQ report: ", e);
            throw new ServerErrorException("Failed to generate RFQ report");
        }
    }
    
    /**
     * Get RFQ summary report
     */
    @GetMapping("/reports/summary")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRFQSummaryReport(
            @RequestParam(required = false) String projectNodeId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Generating RFQ summary report");
        
        try {
            Map<String, Object> report = rfqsService.getRFQSummaryReport(projectNodeId, startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ summary report generated successfully", report)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating summary report: ", e);
            throw new ServerErrorException("Failed to generate RFQ summary report");
        }
    }
    
    /**
     * Get vendor performance report
     */
    @GetMapping("/reports/vendor-performance/{vendorId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVendorPerformanceReport(
            @PathVariable String vendorId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Generating vendor performance report for vendor: {}", vendorId);
        
        try {
            Map<String, Object> report = rfqsService.getVendorPerformanceReport(vendorId, startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor performance report generated successfully", report)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating vendor performance report: ", e);
            throw new ServerErrorException("Failed to generate vendor performance report");
        }
    }
    
    /**
     * Get RFQ comparison report
     */
    @GetMapping("/{rfqId}/reports/comparison")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRFQComparisonReport(
            @PathVariable String rfqId,
            HttpServletRequest request) {
        
        logger.info("Generating RFQ comparison report for RFQ: {}", rfqId);
        
        try {
            Map<String, Object> report = rfqsService.getRFQComparisonReport(rfqId);
            return ResponseEntity.ok(
                responseBuilder.success("RFQ comparison report generated successfully", report)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error generating comparison report: ", e);
            throw new ServerErrorException("Failed to generate RFQ comparison report");
        }
    }
    
    // === Export Operations ===
    
    /**
     * Export RFQs
     */
    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<Resource> exportRFQs(
            @RequestParam List<String> ids,
            @RequestParam(defaultValue = "excel") String format,
            HttpServletRequest request) {
        
        logger.info("Exporting {} RFQs to format: {}", ids.size(), format);
        
        try {
        	@SuppressWarnings("unused")
            Map<String, Object> exportResult = rfqsService.exportRFQs(ids, format);
            
            // TODO: Convert exportResult to actual Resource (file)
            // For now, returning placeholder
            throw new UnsupportedOperationException("Export functionality not yet implemented");
            
        } catch (Exception e) {
            logger.error("Error exporting RFQs: ", e);
            throw new ServerErrorException("Failed to export RFQs");
        }
    }
    
    /**
     * Export RFQ items
     */
    @GetMapping("/{rfqId}/items/export")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<Resource> exportRFQItems(
            @PathVariable String rfqId,
            @RequestParam(defaultValue = "excel") String format,
            HttpServletRequest request) {
        
        logger.info("Exporting RFQ items to format: {}", format);
        
        try {
            @SuppressWarnings("unused")
			Map<String, Object> exportResult = rfqsService.exportRFQItems(rfqId, format);
            
            // TODO: Convert exportResult to actual Resource (file)
            // For now, returning placeholder
            throw new UnsupportedOperationException("Export functionality not yet implemented");
            
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error exporting RFQ items: ", e);
            throw new ServerErrorException("Failed to export RFQ items");
        }
    }
    
    /**
     * Export vendor comparison
     */
    @GetMapping("/{rfqId}/vendor-comparison/export")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<Resource> exportVendorComparison(
            @PathVariable String rfqId,
            @RequestParam(defaultValue = "excel") String format,
            HttpServletRequest request) {
        
        logger.info("Exporting vendor comparison to format: {}", format);
        
        try {
        	@SuppressWarnings("unused")
            Map<String, Object> exportResult = rfqsService.exportVendorComparison(rfqId, format);
            
            // TODO: Convert exportResult to actual Resource (file)
            // For now, returning placeholder
            throw new UnsupportedOperationException("Export functionality not yet implemented");
            
        } catch (ResourceNotFoundException e) {
            logger.error("RFQ not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error exporting vendor comparison: ", e);
            throw new ServerErrorException("Failed to export vendor comparison");
        }
    }
}