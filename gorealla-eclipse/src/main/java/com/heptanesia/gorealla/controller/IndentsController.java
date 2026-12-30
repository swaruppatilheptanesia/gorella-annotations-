package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.procurement.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.IndentsService;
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
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/indents")
public class IndentsController {
    
    private static final Logger logger = LoggerFactory.getLogger(IndentsController.class);
    
    private final IndentsService indentsService;
    private final ApiResponseBuilder responseBuilder;
    
    public IndentsController(IndentsService indentsService, 
                            ApiResponseBuilder responseBuilder) {
        this.indentsService = indentsService;
        this.responseBuilder = responseBuilder;
    }
    
    // === CRUD Operations ===
    
    /**
     * Create new indent with items
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<IndentsDTO>> createIndent(
            @Valid @RequestBody CreateIndentRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new indent: {}", request.getIndentTitle());
        
        try {
            IndentsDTO createdIndent = indentsService.createIndent(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Indent created successfully", createdIndent)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate indent: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating indent: ", e);
            throw new ServerErrorException("Failed to create indent");
        }
    }
    
    /**
     * Get indent by ID with items
     */
    @GetMapping("/{indentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<IndentsDTO>> getIndentById(
            @PathVariable String indentId,
            HttpServletRequest request) {
        
        logger.info("Fetching indent with ID: {}", indentId);
        
        try {
            IndentsDTO indent = indentsService.getIndentById(indentId);
            return ResponseEntity.ok(
                responseBuilder.success("Indent retrieved successfully", indent)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching indent: ", e);
            throw new ServerErrorException("Failed to fetch indent");
        }
    }
    
    /**
     * Get indent by number
     */
    @GetMapping("/number/{indentNumber}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<IndentsDTO>> getIndentByNumber(
            @PathVariable String indentNumber,
            HttpServletRequest request) {
        
        logger.info("Fetching indent with number: {}", indentNumber);
        
        try {
            IndentsDTO indent = indentsService.getIndentByNumber(indentNumber);
            return ResponseEntity.ok(
                responseBuilder.success("Indent retrieved successfully", indent)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching indent: ", e);
            throw new ServerErrorException("Failed to fetch indent");
        }
    }
    
    /**
     * Update indent
     */
    @PutMapping("/{indentId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<IndentsDTO>> updateIndent(
            @PathVariable String indentId,
            @Valid @RequestBody IndentsDTO indentDTO,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating indent: {}", indentId);
        
        try {
            IndentsDTO updatedIndent = indentsService.updateIndent(indentId, indentDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Indent updated successfully", updatedIndent)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Business rule violation: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating indent: ", e);
            throw new ServerErrorException("Failed to update indent");
        }
    }
    
    /**
     * Delete indent (soft delete)
     */
    @DeleteMapping("/{indentId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> deleteIndent(
            @PathVariable String indentId,
            HttpServletRequest httpRequest) {
        
        logger.info("Deleting indent: {}", indentId);
        
        try {
            indentsService.deleteIndent(indentId);
            return ResponseEntity.ok(
                responseBuilder.success("Indent deleted successfully", "Indent " + indentId + " has been deleted")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete indent: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting indent: ", e);
            throw new ServerErrorException("Failed to delete indent");
        }
    }
    
    // === Search and Listing Operations ===
    
    /**
     * Get all indents with pagination
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<IndentsDTO>>> getAllIndents(
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all indents with pagination");
        
        try {
            Page<IndentsDTO> indents = indentsService.getAllIndents(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching indents: ", e);
            throw new ServerErrorException("Failed to fetch indents");
        }
    }
    
    /**
     * Search indents
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<IndentsDTO>>> searchIndents(
            @RequestParam(required = false) String searchTerm,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching indents with term: {}", searchTerm);
        
        try {
            Page<IndentsDTO> indents = indentsService.searchIndents(searchTerm, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Indents search completed", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching indents: ", e);
            throw new ServerErrorException("Failed to search indents");
        }
    }
    
    /**
     * Advanced search with filters
     */
    @PostMapping("/search/advanced")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<IndentsDTO>>> searchIndentsWithFilters(
            @Valid @RequestBody IndentSearchRequest searchRequest,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Advanced search for indents with filters");
        
        try {
            Page<IndentsDTO> indents = indentsService.getIndentsWithFilters(searchRequest, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Advanced search completed", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in advanced search: ", e);
            throw new ServerErrorException("Failed to perform advanced search");
        }
    }
    
    /**
     * Get indents by project
     */
    @GetMapping("/project/{projectNodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<IndentsDTO>>> getIndentsByProject(
            @PathVariable String projectNodeId,
            @PageableDefault(size = 20, sort = "requestedDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching indents for project: {}", projectNodeId);
        
        try {
            Page<IndentsDTO> indents = indentsService.getIndentsByProject(projectNodeId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Project indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project indents: ", e);
            throw new ServerErrorException("Failed to fetch project indents");
        }
    }
    
    /**
     * Get indents by requestor
     */
    @GetMapping("/requestor/{requestorId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<IndentsDTO>>> getIndentsByRequestor(
            @PathVariable String requestorId,
            @PageableDefault(size = 20, sort = "requestedDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching indents for requestor: {}", requestorId);
        
        try {
            Page<IndentsDTO> indents = indentsService.getIndentsByRequestor(requestorId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Requestor indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching requestor indents: ", e);
            throw new ServerErrorException("Failed to fetch requestor indents");
        }
    }
    
    // === Status-based Operations ===
    
    /**
     * Get indents by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getIndentsByStatus(
            @PathVariable String status,
            HttpServletRequest request) {
        
        logger.info("Fetching indents with status: {}", status);
        
        try {
            List<IndentsDTO> indents = indentsService.getIndentsByStatus(status);
            return ResponseEntity.ok(
                responseBuilder.success("Indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching indents by status: ", e);
            throw new ServerErrorException("Failed to fetch indents by status");
        }
    }
    
    /**
     * Get indents by approval status
     */
    @GetMapping("/status/approval/{approvalStatus}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getIndentsByApprovalStatus(
            @PathVariable String approvalStatus,
            HttpServletRequest request) {
        
        logger.info("Fetching indents with approval status: {}", approvalStatus);
        
        try {
            List<IndentsDTO> indents = indentsService.getIndentsByApprovalStatus(approvalStatus);
            return ResponseEntity.ok(
                responseBuilder.success("Indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching indents by approval status: ", e);
            throw new ServerErrorException("Failed to fetch indents by approval status");
        }
    }
    
    /**
     * Get indents by procurement status
     */
    @GetMapping("/status/procurement/{procurementStatus}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getIndentsByProcurementStatus(
            @PathVariable String procurementStatus,
            HttpServletRequest request) {
        
        logger.info("Fetching indents with procurement status: {}", procurementStatus);
        
        try {
            List<IndentsDTO> indents = indentsService.getIndentsByProcurementStatus(procurementStatus);
            return ResponseEntity.ok(
                responseBuilder.success("Indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching indents by procurement status: ", e);
            throw new ServerErrorException("Failed to fetch indents by procurement status");
        }
    }
    
    /**
     * Get pending indents
     */
    @GetMapping("/status/approval/pending")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getPendingIndents(
            HttpServletRequest request) {
        
        logger.info("Fetching pending indents");
        
        try {
            List<IndentsDTO> indents = indentsService.getPendingIndents();
            return ResponseEntity.ok(
                responseBuilder.success("Pending indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching pending indents: ", e);
            throw new ServerErrorException("Failed to fetch pending indents");
        }
    }
    
    /**
     * Get approved indents
     */
    @GetMapping("/status/approval/approved")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getApprovedIndents(
            HttpServletRequest request) {
        
        logger.info("Fetching approved indents");
        
        try {
            List<IndentsDTO> indents = indentsService.getApprovedIndents();
            return ResponseEntity.ok(
                responseBuilder.success("Approved indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching approved indents: ", e);
            throw new ServerErrorException("Failed to fetch approved indents");
        }
    }
    
    /**
     * Get urgent indents
     */
    @GetMapping("/urgent")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getUrgentIndents(
            HttpServletRequest request) {
        
        logger.info("Fetching urgent indents");
        
        try {
            List<IndentsDTO> indents = indentsService.getUrgentIndents();
            return ResponseEntity.ok(
                responseBuilder.success("Urgent indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching urgent indents: ", e);
            throw new ServerErrorException("Failed to fetch urgent indents");
        }
    }
    
    /**
     * Get overdue indents
     */
    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getOverdueIndents(
            HttpServletRequest request) {
        
        logger.info("Fetching overdue indents");
        
        try {
            List<IndentsDTO> indents = indentsService.getOverdueIndents();
            return ResponseEntity.ok(
                responseBuilder.success("Overdue indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching overdue indents: ", e);
            throw new ServerErrorException("Failed to fetch overdue indents");
        }
    }
    
    // === Approval Operations ===
    
    /**
     * Submit indent for approval
     */
    @PostMapping("/{indentId}/submit")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<IndentsDTO>> submitForApproval(
            @PathVariable String indentId,
            HttpServletRequest httpRequest) {
        
        logger.info("Submitting indent for approval: {}", indentId);
        
        try {
            IndentsDTO indent = indentsService.submitForApproval(indentId);
            return ResponseEntity.ok(
                responseBuilder.success("Indent submitted for approval successfully", indent)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot submit indent: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error submitting indent: ", e);
            throw new ServerErrorException("Failed to submit indent for approval");
        }
    }
    
    /**
     * Approve indent
     */
    @PostMapping("/{indentId}/approve")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<IndentsDTO>> approveIndent(
            @PathVariable String indentId,
            @RequestParam(required = false) String approvalNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Approving indent: {}", indentId);
        
        try {
            IndentsDTO indent = indentsService.approveIndent(indentId, approvalNotes);
            return ResponseEntity.ok(
                responseBuilder.success("Indent approved successfully", indent)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot approve indent: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error approving indent: ", e);
            throw new ServerErrorException("Failed to approve indent");
        }
    }
    
    /**
     * Reject indent
     */
    @PostMapping("/{indentId}/reject")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<IndentsDTO>> rejectIndent(
            @PathVariable String indentId,
            @RequestParam String rejectionReason,
            HttpServletRequest httpRequest) {
        
        logger.info("Rejecting indent: {}", indentId);
        
        try {
            IndentsDTO indent = indentsService.rejectIndent(indentId, rejectionReason);
            return ResponseEntity.ok(
                responseBuilder.success("Indent rejected successfully", indent)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot reject indent: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error rejecting indent: ", e);
            throw new ServerErrorException("Failed to reject indent");
        }
    }
    
    /**
     * Cancel indent
     */
    @PostMapping("/{indentId}/cancel")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<IndentsDTO>> cancelIndent(
            @PathVariable String indentId,
            @RequestParam String cancellationReason,
            HttpServletRequest httpRequest) {
        
        logger.info("Cancelling indent: {}", indentId);
        
        try {
            IndentsDTO indent = indentsService.cancelIndent(indentId, cancellationReason);
            return ResponseEntity.ok(
                responseBuilder.success("Indent cancelled successfully", indent)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot cancel indent: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error cancelling indent: ", e);
            throw new ServerErrorException("Failed to cancel indent");
        }
    }
    
    // === Workflow Operations ===
    
    /**
     * Move indent to next approval step
     */
    @PostMapping("/{indentId}/workflow/next-step")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<IndentsDTO>> moveToNextApprovalStep(
            @PathVariable String indentId,
            HttpServletRequest httpRequest) {
        
        logger.info("Moving indent {} to next approval step", indentId);
        
        try {
            IndentsDTO indent = indentsService.moveToNextApprovalStep(indentId);
            return ResponseEntity.ok(
                responseBuilder.success("Indent moved to next approval step successfully", indent)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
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
     * Assign approval workflow to indent
     */
    @PutMapping("/{indentId}/workflow/assign")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<IndentsDTO>> assignApprovalWorkflow(
            @PathVariable String indentId,
            @RequestParam String workflowId,
            HttpServletRequest httpRequest) {
        
        logger.info("Assigning workflow {} to indent {}", workflowId, indentId);
        
        try {
            IndentsDTO indent = indentsService.assignApprovalWorkflow(indentId, workflowId);
            return ResponseEntity.ok(
                responseBuilder.success("Approval workflow assigned successfully", indent)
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
     * Get indents pending approval for specific user
     */
    @GetMapping("/pending-approval/user/{userId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getIndentsPendingApprovalForUser(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Fetching indents pending approval for user: {}", userId);
        
        try {
            List<IndentsDTO> indents = indentsService.getIndentsPendingApprovalForUser(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Pending approval indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching pending approval indents: ", e);
            throw new ServerErrorException("Failed to fetch pending approval indents");
        }
    }
    
    // === Budget Operations ===
    
    /**
     * Approve budget for indent
     */
    @PostMapping("/{indentId}/budget/approve")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'FinanceManager')")
    public ResponseEntity<ApiResponse<IndentsDTO>> approveBudget(
            @PathVariable String indentId,
            @RequestParam(required = false) String budgetApprovalNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Approving budget for indent: {}", indentId);
        
        try {
            IndentsDTO indent = indentsService.approveBudget(indentId, budgetApprovalNotes);
            return ResponseEntity.ok(
                responseBuilder.success("Budget approved successfully", indent)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error approving budget: ", e);
            throw new ServerErrorException("Failed to approve budget");
        }
    }
    
    /**
     * Update budget information
     */
    @PutMapping("/{indentId}/budget")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<IndentsDTO>> updateBudgetInformation(
            @PathVariable String indentId,
            @RequestParam(required = false) BigDecimal estimatedBudget,
            @RequestParam(required = false) String budgetCode,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating budget for indent: {}", indentId);
        
        try {
            IndentsDTO indent = indentsService.updateBudgetInformation(indentId, estimatedBudget, budgetCode);
            return ResponseEntity.ok(
                responseBuilder.success("Budget information updated successfully", indent)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating budget: ", e);
            throw new ServerErrorException("Failed to update budget information");
        }
    }
    
    // === Indent Items Operations ===
    
    /**
     * Get indent items
     */
    @GetMapping("/{indentId}/items")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<IndentItemsDTO>>> getIndentItems(
            @PathVariable String indentId,
            HttpServletRequest request) {
        
        logger.info("Fetching items for indent: {}", indentId);
        
        try {
            List<IndentItemsDTO> items = indentsService.getIndentItems(indentId);
            return ResponseEntity.ok(
                responseBuilder.success("Indent items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching indent items: ", e);
            throw new ServerErrorException("Failed to fetch indent items");
        }
    }
    
    /**
     * Add item to indent
     */
    @PostMapping("/{indentId}/items")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<IndentItemsDTO>> addIndentItem(
            @PathVariable String indentId,
            @Valid @RequestBody CreateIndentItemRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Adding item to indent: {}", indentId);
        
        try {
            IndentItemsDTO item = indentsService.addIndentItem(indentId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Indent item added successfully", item)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot add item: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error adding indent item: ", e);
            throw new ServerErrorException("Failed to add indent item");
        }
    }
    
    /**
     * Update indent item
     */
    @PutMapping("/{indentId}/items/{itemId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<IndentItemsDTO>> updateIndentItem(
            @PathVariable String indentId,
            @PathVariable String itemId,
            @Valid @RequestBody IndentItemsDTO itemDTO,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating item: {} in indent: {}", itemId, indentId);
        
        try {
            IndentItemsDTO item = indentsService.updateIndentItem(indentId, itemId, itemDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Indent item updated successfully", item)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot update item: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating indent item: ", e);
            throw new ServerErrorException("Failed to update indent item");
        }
    }
    
    /**
     * Remove item from indent
     */
    @DeleteMapping("/{indentId}/items/{itemId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> removeIndentItem(
            @PathVariable String indentId,
            @PathVariable String itemId,
            HttpServletRequest httpRequest) {
        
        logger.info("Removing item: {} from indent: {}", itemId, indentId);
        
        try {
            indentsService.removeIndentItem(indentId, itemId);
            return ResponseEntity.ok(
                responseBuilder.success("Indent item removed successfully", 
                    "Item " + itemId + " has been removed from indent " + indentId)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot remove item: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error removing indent item: ", e);
            throw new ServerErrorException("Failed to remove indent item");
        }
    }
    
    /**
     * Get individual indent item by ID
     */
    @GetMapping("/items/{itemId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<IndentItemsDTO>> getIndentItemById(
            @PathVariable String itemId,
            HttpServletRequest request) {
        
        logger.info("Fetching indent item with ID: {}", itemId);
        
        try {
            IndentItemsDTO item = indentsService.getIndentItemById(itemId);
            return ResponseEntity.ok(
                responseBuilder.success("Indent item retrieved successfully", item)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching indent item: ", e);
            throw new ServerErrorException("Failed to fetch indent item");
        }
    }
    
    // === Item-specific Operations ===
    
    /**
     * Approve specific indent item
     */
    @PostMapping("/items/{itemId}/approve")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<IndentItemsDTO>> approveIndentItem(
            @PathVariable String itemId,
            @RequestParam(required = false) String approvedQuantity,
            @RequestParam(required = false) String approvalNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Approving indent item: {}", itemId);
        
        try {
            BigDecimal quantity = approvedQuantity != null ? new BigDecimal(approvedQuantity) : null;
            IndentItemsDTO item = indentsService.approveIndentItem(itemId, quantity, approvalNotes);
            return ResponseEntity.ok(
                responseBuilder.success("Indent item approved successfully", item)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error approving indent item: ", e);
            throw new ServerErrorException("Failed to approve indent item");
        }
    }
    
    /**
     * Update item processing status
     */
    @PutMapping("/items/{itemId}/status")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<IndentItemsDTO>> updateItemProcessingStatus(
            @PathVariable String itemId,
            @RequestParam String processingStatus,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating processing status for item: {} to: {}", itemId, processingStatus);
        
        try {
            IndentItemsDTO item = indentsService.updateItemProcessingStatus(itemId, processingStatus);
            return ResponseEntity.ok(
                responseBuilder.success("Item processing status updated successfully", item)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating item status: ", e);
            throw new ServerErrorException("Failed to update item processing status");
        }
    }
    
    /**
     * Update item quantities
     */
    @PutMapping("/items/{itemId}/quantities")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<IndentItemsDTO>> updateItemQuantities(
            @PathVariable String itemId,
            @RequestParam(required = false) BigDecimal quantityOrdered,
            @RequestParam(required = false) BigDecimal quantityReceived,
            @RequestParam(required = false) BigDecimal quantityPending,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating quantities for item: {}", itemId);
        
        try {
            IndentItemsDTO item = indentsService.updateItemQuantities(itemId, quantityOrdered, 
                                                                     quantityReceived, quantityPending);
            return ResponseEntity.ok(
                responseBuilder.success("Item quantities updated successfully", item)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating item quantities: ", e);
            throw new ServerErrorException("Failed to update item quantities");
        }
    }
    
    // === Bulk Operations ===
    
    /**
     * Bulk approve items
     */
    @PostMapping("/{indentId}/items/bulk-approve")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> bulkApproveItems(
            @PathVariable String indentId,
            @RequestBody List<String> itemIds,
            @RequestParam(required = false) String approvalNotes,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk approving {} items in indent: {}", itemIds.size(), indentId);
        
        try {
            indentsService.bulkApproveItems(indentId, itemIds, approvalNotes);
            return ResponseEntity.ok(
                responseBuilder.success("Items approved successfully", 
                    itemIds.size() + " items have been approved")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error bulk approving items: ", e);
            throw new ServerErrorException("Failed to bulk approve items");
        }
    }
    
    /**
     * Bulk update item status
     */
    @PutMapping("/{indentId}/items/bulk-status")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> bulkUpdateItemStatus(
            @PathVariable String indentId,
            @RequestBody List<String> itemIds,
            @RequestParam String processingStatus,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating status for {} items in indent: {} to: {}", 
                   itemIds.size(), indentId, processingStatus);
        
        try {
            indentsService.bulkUpdateItemStatus(indentId, itemIds, processingStatus);
            return ResponseEntity.ok(
                responseBuilder.success("Item statuses updated successfully", 
                    itemIds.size() + " items have been updated to " + processingStatus)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error bulk updating item status: ", e);
            throw new ServerErrorException("Failed to bulk update item status");
        }
    }
    
    /**
     * Bulk assign vendor to items
     */
    @PutMapping("/items/bulk-assign-vendor")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> bulkAssignVendor(
            @RequestBody List<String> itemIds,
            @RequestParam String vendorId,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk assigning vendor {} to {} items", vendorId, itemIds.size());
        
        try {
            indentsService.bulkAssignVendor(itemIds, vendorId);
            return ResponseEntity.ok(
                responseBuilder.success("Vendor assigned successfully", 
                    "Vendor has been assigned to " + itemIds.size() + " items")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error bulk assigning vendor: ", e);
            throw new ServerErrorException("Failed to bulk assign vendor");
        }
    }
    
    // === Validation and Utility Operations ===
    
    /**
     * Generate new indent number
     */
    @GetMapping("/generate-number")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<String>> generateIndentNumber(
            HttpServletRequest request) {
        
        logger.info("Generating new indent number");
        
        try {
            String indentNumber = indentsService.generateIndentNumber();
            return ResponseEntity.ok(
                responseBuilder.success("Indent number generated successfully", indentNumber)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating indent number: ", e);
            throw new ServerErrorException("Failed to generate indent number");
        }
    }
    
    /**
     * Validate if indent number is unique
     */
    @GetMapping("/validate-number/{indentNumber}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> validateIndentNumber(
            @PathVariable String indentNumber,
            HttpServletRequest request) {
        
        logger.info("Validating indent number: {}", indentNumber);
        
        try {
            boolean isUnique = indentsService.isIndentNumberUnique(indentNumber);
            Map<String, Boolean> result = Map.of(
                "isUnique", isUnique,
                "isAvailable", isUnique
            );
            return ResponseEntity.ok(
                responseBuilder.success("Indent number validation completed", result)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating indent number: ", e);
            throw new ServerErrorException("Failed to validate indent number");
        }
    }
    
    /**
     * Check if indent can be edited
     */
    @GetMapping("/{indentId}/can-edit")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Boolean>> canEditIndent(
            @PathVariable String indentId,
            HttpServletRequest request) {
        
        logger.info("Checking if indent can be edited: {}", indentId);
        
        try {
            boolean canEdit = indentsService.canEditIndent(indentId);
            return ResponseEntity.ok(
                responseBuilder.success("Edit permission checked successfully", canEdit)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error checking edit permission: ", e);
            throw new ServerErrorException("Failed to check edit permission");
        }
    }
    
    /**
     * Check if indent can be approved
     */
    @GetMapping("/{indentId}/can-approve")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Boolean>> canApproveIndent(
            @PathVariable String indentId,
            HttpServletRequest request) {
        
        logger.info("Checking if indent can be approved: {}", indentId);
        
        try {
            boolean canApprove = indentsService.canApproveIndent(indentId);
            return ResponseEntity.ok(
                responseBuilder.success("Approval permission checked successfully", canApprove)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error checking approval permission: ", e);
            throw new ServerErrorException("Failed to check approval permission");
        }
    }
    
    /**
     * Check if indent can be cancelled
     */
    @GetMapping("/{indentId}/can-cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Boolean>> canCancelIndent(
            @PathVariable String indentId,
            HttpServletRequest request) {
        
        logger.info("Checking if indent can be cancelled: {}", indentId);
        
        try {
            boolean canCancel = indentsService.canCancelIndent(indentId);
            return ResponseEntity.ok(
                responseBuilder.success("Cancellation permission checked successfully", canCancel)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error checking cancellation permission: ", e);
            throw new ServerErrorException("Failed to check cancellation permission");
        }
    }
    
    /**
     * Recalculate indent totals
     */
    @PostMapping("/{indentId}/recalculate")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<String>> recalculateIndentTotals(
            @PathVariable String indentId,
            HttpServletRequest httpRequest) {
        
        logger.info("Recalculating totals for indent: {}", indentId);
        
        try {
            indentsService.recalculateIndentTotals(indentId);
            return ResponseEntity.ok(
                responseBuilder.success("Indent totals recalculated successfully", 
                    "Totals for indent " + indentId + " have been recalculated")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Indent not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error recalculating totals: ", e);
            throw new ServerErrorException("Failed to recalculate indent totals");
        }
    }
    
    // === Statistics and Analytics ===
    
    /**
     * Get indent statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getIndentStatistics(
            @RequestParam(required = false) String projectNodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching indent statistics for project: {}", projectNodeId);
        
        try {
            Map<String, Object> statistics = indentsService.getIndentStatistics(projectNodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Indent statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching statistics: ", e);
            throw new ServerErrorException("Failed to fetch indent statistics");
        }
    }
    
    /**
     * Get approval statistics
     */
    @GetMapping("/statistics/approval")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getApprovalStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching approval statistics");
        
        try {
            Map<String, Object> statistics = indentsService.getApprovalStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Approval statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching approval statistics: ", e);
            throw new ServerErrorException("Failed to fetch approval statistics");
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
            Map<String, Object> metrics = indentsService.getDashboardMetrics(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Dashboard metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching dashboard metrics: ", e);
            throw new ServerErrorException("Failed to fetch dashboard metrics");
        }
    }
    
    // === Date-based Queries ===
    
    /**
     * Get indents by date range
     */
    @GetMapping("/date-range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getIndentsByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching indents between {} and {}", startDate, endDate);
        
        try {
            List<IndentsDTO> indents = indentsService.getIndentsByDateRange(startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching indents by date range: ", e);
            throw new ServerErrorException("Failed to fetch indents by date range");
        }
    }
    
    /**
     * Get recent indents
     */
    @GetMapping("/recent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getRecentIndents(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching recent {} indents", limit);
        
        try {
            List<IndentsDTO> indents = indentsService.getRecentIndents(limit);
            return ResponseEntity.ok(
                responseBuilder.success("Recent indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recent indents: ", e);
            throw new ServerErrorException("Failed to fetch recent indents");
        }
    }
    
    /**
     * Get indents by location
     */
    @GetMapping("/location/{locationId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getIndentsByLocation(
            @PathVariable String locationId,
            HttpServletRequest request) {
        
        logger.info("Fetching indents for location: {}", locationId);
        
        try {
            List<IndentsDTO> indents = indentsService.getIndentsByLocation(locationId);
            return ResponseEntity.ok(
                responseBuilder.success("Location indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching location indents: ", e);
            throw new ServerErrorException("Failed to fetch location indents");
        }
    }
    
    /**
     * Get indents by budget code
     */
    @GetMapping("/budget/{budgetCode}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<IndentsDTO>>> getIndentsByBudgetCode(
            @PathVariable String budgetCode,
            HttpServletRequest request) {
        
        logger.info("Fetching indents for budget code: {}", budgetCode);
        
        try {
            List<IndentsDTO> indents = indentsService.getIndentsByBudgetCode(budgetCode);
            return ResponseEntity.ok(
                responseBuilder.success("Budget indents retrieved successfully", indents)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching budget indents: ", e);
            throw new ServerErrorException("Failed to fetch budget indents");
        }
    }
}