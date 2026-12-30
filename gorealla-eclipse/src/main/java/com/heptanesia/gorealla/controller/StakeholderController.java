package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.stakeholder.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.StakeholderService;
import com.heptanesia.gorealla.service.impl.StakeholderServiceImpl;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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

import java.util.List;

@RestController
@RequestMapping("/api/v1/stakeholders")
public class StakeholderController {
    
    private static final Logger logger = LoggerFactory.getLogger(StakeholderController.class);
    
    private final StakeholderService stakeholderService;
    private final StakeholderServiceImpl stakeholderServiceImpl; // For new methods
    private final ApiResponseBuilder responseBuilder;
    
    public StakeholderController(StakeholderService stakeholderService,
                                StakeholderServiceImpl stakeholderServiceImpl,
                                ApiResponseBuilder responseBuilder) {
        this.stakeholderService = stakeholderService;
        this.stakeholderServiceImpl = stakeholderServiceImpl;
        this.responseBuilder = responseBuilder;
    }
    
    @GetMapping("/nodes/{nodeId}/assignments/with-inheritance")
    public ResponseEntity<List<NodeAssignmentDTO>> getNodeAssignmentsWithInheritance(
            @PathVariable String nodeId) {
        logger.info("Getting assignments with inheritance for node: {}", nodeId);
        List<NodeAssignmentDTO> assignments = stakeholderService.getAssignmentsWithInheritance(nodeId);
        return ResponseEntity.ok(assignments);
    }
    
    // ===== EXISTING STAKEHOLDER CRUD ENDPOINTS =====
    
    /**
     * Create new stakeholder
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<StakeholderDTO>> createStakeholder(
            @Valid @RequestBody StakeholderDTO stakeholderDTO,
            HttpServletRequest request) {
        
        logger.info("Creating new stakeholder: {}", stakeholderDTO.getCompanyName());
        
        try {
            StakeholderDTO createdStakeholder = stakeholderService.createStakeholder(stakeholderDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Stakeholder created successfully", createdStakeholder)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate stakeholder: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating stakeholder: ", e);
            throw new ServerErrorException("Failed to create stakeholder");
        }
    }
    
    /**
     * Get stakeholder by ID
     */
    @GetMapping("/{stakeholderId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<StakeholderDTO>> getStakeholderById(
            @PathVariable String stakeholderId,
            HttpServletRequest request) {
        
        logger.info("Fetching stakeholder with ID: {}", stakeholderId);
        
        try {
            StakeholderDTO stakeholder = stakeholderService.getStakeholderById(stakeholderId);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder retrieved successfully", stakeholder)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Stakeholder not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching stakeholder: ", e);
            throw new ServerErrorException("Failed to fetch stakeholder");
        }
    }
    
    /**
     * Update stakeholder
     */
    @PutMapping("/{stakeholderId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<StakeholderDTO>> updateStakeholder(
            @PathVariable String stakeholderId,
            @Valid @RequestBody StakeholderDTO stakeholderDTO,
            HttpServletRequest request) {
        
        logger.info("Updating stakeholder with ID: {}", stakeholderId);
        
        try {
            StakeholderDTO updatedStakeholder = stakeholderService.updateStakeholder(stakeholderId, stakeholderDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder updated successfully", updatedStakeholder)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Stakeholder not found: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate email/phone: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating stakeholder: ", e);
            throw new ServerErrorException("Failed to update stakeholder");
        }
    }
    
    /**
     * Delete stakeholder
     */
    @DeleteMapping("/{stakeholderId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteStakeholder(
            @PathVariable String stakeholderId,
            HttpServletRequest request) {
        
        logger.info("Deleting stakeholder with ID: {}", stakeholderId);
        
        try {
            stakeholderService.deleteStakeholder(stakeholderId);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Stakeholder not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete stakeholder: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting stakeholder: ", e);
            throw new ServerErrorException("Failed to delete stakeholder");
        }
    }
    
    /**
     * Get all stakeholders with pagination
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<StakeholderDTO>>> getAllStakeholders(
            @PageableDefault(size = 10, sort = "companyName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all stakeholders with pagination");
        
        try {
            Page<StakeholderDTO> stakeholders = stakeholderService.getAllStakeholders(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholders retrieved successfully", stakeholders)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching stakeholders: ", e);
            throw new ServerErrorException("Failed to fetch stakeholders");
        }
    }
    
    /**
     * Search stakeholders
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<StakeholderDTO>>> searchStakeholders(
            @RequestParam @NotBlank String searchTerm,
            HttpServletRequest request) {
        
        logger.info("Searching stakeholders with term: {}", searchTerm);
        
        try {
            List<StakeholderDTO> stakeholders = stakeholderService.searchStakeholders(searchTerm);
            return ResponseEntity.ok(
                responseBuilder.success("Search completed successfully", stakeholders)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching stakeholders: ", e);
            throw new ServerErrorException("Failed to search stakeholders");
        }
    }
    
    /**
     * Get stakeholders by type
     */
    @GetMapping("/by-type/{stakeholderType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<StakeholderDTO>>> getStakeholdersByType(
            @PathVariable String stakeholderType,
            HttpServletRequest request) {
        
        logger.info("Fetching stakeholders by type: {}", stakeholderType);
        
        try {
            List<StakeholderDTO> stakeholders = stakeholderService.getStakeholdersByType(stakeholderType);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholders retrieved successfully", stakeholders)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching stakeholders by type: ", e);
            throw new ServerErrorException("Failed to fetch stakeholders");
        }
    }
    
    /**
     * Get preferred stakeholders
     */
    @GetMapping("/preferred")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<StakeholderDTO>>> getPreferredStakeholders(
            HttpServletRequest request) {
        
        logger.info("Fetching preferred stakeholders");
        
        try {
            List<StakeholderDTO> stakeholders = stakeholderService.getPreferredStakeholders();
            return ResponseEntity.ok(
                responseBuilder.success("Preferred stakeholders retrieved successfully", stakeholders)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching preferred stakeholders: ", e);
            throw new ServerErrorException("Failed to fetch preferred stakeholders");
        }
    }
    
    /**
     * Get top-rated stakeholders
     */
    @GetMapping("/top-rated")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<StakeholderDTO>>> getTopRatedStakeholders(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching top {} rated stakeholders", limit);
        
        try {
            List<StakeholderDTO> stakeholders = stakeholderService.getTopRatedStakeholders(limit);
            return ResponseEntity.ok(
                responseBuilder.success("Top rated stakeholders retrieved successfully", stakeholders)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching top rated stakeholders: ", e);
            throw new ServerErrorException("Failed to fetch stakeholders");
        }
    }
    
    // ===== NEW UNIFIED ASSIGNMENT ENDPOINTS =====
    
    /**
     * Create unified assignment (User or Stakeholder to Node)
     */
    @PostMapping("/assignments/unified")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodeAssignmentDTO>> createUnifiedAssignment(
            @Valid @RequestBody CreateUnifiedAssignmentRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating unified assignment: {} {} to node {}", 
                request.getAssigneeType(), request.getAssigneeId(), request.getNodeId());
        
        try {
            NodeAssignmentDTO assignment = stakeholderServiceImpl.createUnifiedAssignment(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Unified assignment created successfully", assignment)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate assignment: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating unified assignment: ", e);
            throw new ServerErrorException("Failed to create assignment");
        }
    }
    
    /**
     * Get unified assignments for a specific node
     */
    @GetMapping("/assignments/node/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeAssignmentDTO>>> getUnifiedAssignmentsForNode(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching unified assignments for node: {}", nodeId);
        
        try {
            List<NodeAssignmentDTO> assignments = stakeholderServiceImpl.getUnifiedAssignmentsForNode(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node assignments retrieved successfully", assignments)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node assignments: ", e);
            throw new ServerErrorException("Failed to fetch node assignments");
        }
    }
    
    /**
     * Get unified assignments for a specific stakeholder
     */
    @GetMapping("/{stakeholderId}/assignments/unified")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeAssignmentDTO>>> getUnifiedAssignmentsForStakeholder(
            @PathVariable String stakeholderId,
            HttpServletRequest request) {
        
        logger.info("Fetching unified assignments for stakeholder: {}", stakeholderId);
        
        try {
            List<NodeAssignmentDTO> assignments = stakeholderServiceImpl.getUnifiedAssignmentsForStakeholder(stakeholderId);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder assignments retrieved successfully", assignments)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching stakeholder assignments: ", e);
            throw new ServerErrorException("Failed to fetch stakeholder assignments");
        }
    }
    
    // ===== EXISTING ASSIGNMENT ENDPOINTS (Backward Compatibility) =====
    
    /**
     * Create stakeholder assignment (legacy endpoint)
     */
    @PostMapping("/assignments")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodeAssignmentDTO>> createAssignment(
            @Valid @RequestBody CreateAssignmentRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating assignment for stakeholder: {} to node: {}", 
                    request.getStakeholderId(), request.getNodeId());
        
        try {
            NodeAssignmentDTO assignment = stakeholderService.createAssignment(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Assignment created successfully", assignment)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate assignment: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating assignment: ", e);
            throw new ServerErrorException("Failed to create assignment");
        }
    }
    
    /**
     * Get assignment by ID
     */
    @GetMapping("/assignments/{assignmentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeAssignmentDTO>> getAssignmentById(
            @PathVariable String assignmentId,
            HttpServletRequest request) {
        
        logger.info("Fetching assignment with ID: {}", assignmentId);
        
        try {
            NodeAssignmentDTO assignment = stakeholderService.getAssignmentById(assignmentId);
            return ResponseEntity.ok(
                responseBuilder.success("Assignment retrieved successfully", assignment)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Assignment not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching assignment: ", e);
            throw new ServerErrorException("Failed to fetch assignment");
        }
    }
    
    /**
     * Update assignment
     */
    @PutMapping("/assignments/{assignmentId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodeAssignmentDTO>> updateAssignment(
            @PathVariable String assignmentId,
            @Valid @RequestBody NodeAssignmentDTO assignmentDTO,
            HttpServletRequest request) {
        
        logger.info("Updating assignment with ID: {}", assignmentId);
        
        try {
            NodeAssignmentDTO updatedAssignment = stakeholderService.updateAssignment(assignmentId, assignmentDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Assignment updated successfully", updatedAssignment)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Assignment not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating assignment: ", e);
            throw new ServerErrorException("Failed to update assignment");
        }
    }
    
    /**
     * Delete assignment
     */
    @DeleteMapping("/assignments/{assignmentId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> deleteAssignment(
            @PathVariable String assignmentId,
            HttpServletRequest request) {
        
        logger.info("Deleting assignment with ID: {}", assignmentId);
        
        try {
            stakeholderService.deleteAssignment(assignmentId);
            return ResponseEntity.ok(
                responseBuilder.success("Assignment deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Assignment not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting assignment: ", e);
            throw new ServerErrorException("Failed to delete assignment");
        }
    }
    
    /**
     * Get assignments for a stakeholder (legacy endpoint)
     */
    @GetMapping("/{stakeholderId}/assignments")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeAssignmentDTO>>> getStakeholderAssignments(
            @PathVariable String stakeholderId,
            HttpServletRequest request) {
        
        logger.info("Fetching assignments for stakeholder: {}", stakeholderId);
        
        try {
            List<NodeAssignmentDTO> assignments = stakeholderService.getStakeholderAssignments(stakeholderId);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder assignments retrieved successfully", assignments)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching stakeholder assignments: ", e);
            throw new ServerErrorException("Failed to fetch assignments");
        }
    }
    
    // ===== UTILITY ENDPOINTS =====
    
    /**
     * Mark stakeholder as preferred
     */
    @PostMapping("/{stakeholderId}/prefer")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> markAsPreferred(
            @PathVariable String stakeholderId,
            HttpServletRequest request) {
        
        logger.info("Marking stakeholder {} as preferred", stakeholderId);
        
        try {
            stakeholderService.markAsPreferred(stakeholderId);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder marked as preferred")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Stakeholder not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error marking stakeholder as preferred: ", e);
            throw new ServerErrorException("Failed to mark stakeholder as preferred");
        }
    }
    
    /**
     * Unmark stakeholder as preferred
     */
    @DeleteMapping("/{stakeholderId}/prefer")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> unmarkAsPreferred(
            @PathVariable String stakeholderId,
            HttpServletRequest request) {
        
        logger.info("Unmarking stakeholder {} as preferred", stakeholderId);
        
        try {
            stakeholderService.unmarkAsPreferred(stakeholderId);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder unmarked as preferred")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Stakeholder not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error unmarking stakeholder as preferred: ", e);
            throw new ServerErrorException("Failed to unmark stakeholder as preferred");
        }
    }
    
    /**
     * Check email availability across both User and Stakeholder tables
     */
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(
            @RequestParam @NotBlank String email,
            HttpServletRequest request) {
        
        logger.info("Checking email availability: {}", email);
        
        try {
            boolean isAvailable = stakeholderService.isEmailAvailable(email);
            return ResponseEntity.ok(
                responseBuilder.success("Email availability checked", isAvailable)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking email availability: ", e);
            throw new ServerErrorException("Failed to check email availability");
        }
    }
    
    /**
     * Check phone availability
     */
    @GetMapping("/check-phone")
    public ResponseEntity<ApiResponse<Boolean>> checkPhoneAvailability(
            @RequestParam @NotBlank String phone,
            HttpServletRequest request) {
        
        logger.info("Checking phone availability: {}", phone);
        
        try {
            boolean isAvailable = stakeholderService.isPhoneAvailable(phone);
            return ResponseEntity.ok(
                responseBuilder.success("Phone availability checked", isAvailable)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking phone availability: ", e);
            throw new ServerErrorException("Failed to check phone availability");
        }
    }
    
    /**
     * Get available stakeholder types
     */
    @GetMapping("/types")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getStakeholderTypes(
            HttpServletRequest request) {
        
        logger.info("Fetching stakeholder types");
        
        try {
            List<String> types = stakeholderService.getStakeholderTypes();
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder types retrieved successfully", types)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching stakeholder types: ", e);
            throw new ServerErrorException("Failed to fetch stakeholder types");
        }
    }
    
    /**
     * Get available specializations
     */
    @GetMapping("/specializations")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getAvailableSpecializations(
            HttpServletRequest request) {
        
        logger.info("Fetching available specializations");
        
        try {
            List<String> specializations = stakeholderService.getAvailableSpecializations();
            return ResponseEntity.ok(
                responseBuilder.success("Specializations retrieved successfully", specializations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching specializations: ", e);
            throw new ServerErrorException("Failed to fetch specializations");
        }
    }
}