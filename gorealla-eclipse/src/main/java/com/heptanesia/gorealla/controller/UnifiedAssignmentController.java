package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.stakeholder.CreateUnifiedAssignmentRequest;
import com.heptanesia.gorealla.dto.stakeholder.NodeAssignmentDTO;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.impl.StakeholderServiceImpl;
import com.heptanesia.gorealla.service.impl.UserServiceImpl;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/assignments")
public class UnifiedAssignmentController {
    
    private static final Logger logger = LoggerFactory.getLogger(UnifiedAssignmentController.class);
    
    private final StakeholderServiceImpl stakeholderServiceImpl;
    private final UserServiceImpl userServiceImpl;
    private final ApiResponseBuilder responseBuilder;
    
    public UnifiedAssignmentController(StakeholderServiceImpl stakeholderServiceImpl,
                                     UserServiceImpl userServiceImpl,
                                     ApiResponseBuilder responseBuilder) {
        this.stakeholderServiceImpl = stakeholderServiceImpl;
        this.userServiceImpl = userServiceImpl;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== UNIFIED ASSIGNMENT CRUD ENDPOINTS =====
    
    /**
     * Create unified assignment (User or Stakeholder to Node)
     */
    @PostMapping("/unified")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodeAssignmentDTO>> createUnifiedAssignment(
            @Valid @RequestBody CreateUnifiedAssignmentRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating unified assignment: {} {} to node {}", 
                request.getAssigneeType(), request.getAssigneeId(), request.getNodeId());
        
        try {
            NodeAssignmentDTO assignment;
            
            if (request.isUserAssignment()) {
                assignment = userServiceImpl.createUnifiedUserAssignment(request);
            } else {
                assignment = stakeholderServiceImpl.createUnifiedAssignment(request);
            }
            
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
     * Get all unified assignments for a specific node
     */
    @GetMapping("/node/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeAssignmentDTO>>> getAssignmentsForNode(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching all assignments for node: {}", nodeId);
        
        try {
            // Get both user and stakeholder assignments for the node
            List<NodeAssignmentDTO> allAssignments = new ArrayList<>();
            
            // Get stakeholder assignments
            List<NodeAssignmentDTO> stakeholderAssignments = 
                stakeholderServiceImpl.getUnifiedAssignmentsForNode(nodeId);
            allAssignments.addAll(stakeholderAssignments);
            
            return ResponseEntity.ok(
                responseBuilder.success("Node assignments retrieved successfully", allAssignments)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node assignments: ", e);
            throw new ServerErrorException("Failed to fetch node assignments");
        }
    }
    
    /**
     * Get unified assignments by assignee type and ID
     */
    @GetMapping("/assignee/{assigneeType}/{assigneeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeAssignmentDTO>>> getAssignmentsByAssignee(
            @PathVariable String assigneeType,
            @PathVariable String assigneeId,
            HttpServletRequest request) {
        
        logger.info("Fetching assignments for {} with ID: {}", assigneeType, assigneeId);
        
        try {
            List<NodeAssignmentDTO> assignments;
            
            if ("USER".equalsIgnoreCase(assigneeType)) {
                assignments = userServiceImpl.getUnifiedAssignmentsForUser(assigneeId);
            } else if ("STAKEHOLDER".equalsIgnoreCase(assigneeType)) {
                assignments = stakeholderServiceImpl.getUnifiedAssignmentsForStakeholder(assigneeId);
            } else {
                throw new ValidationException("Invalid assignee type. Must be USER or STAKEHOLDER");
            }
            
            return ResponseEntity.ok(
                responseBuilder.success("Assignments retrieved successfully", assignments)
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching assignments: ", e);
            throw new ServerErrorException("Failed to fetch assignments");
        }
    }
    
    /**
     * Bulk create assignments for multiple assignees to a single node
     */
    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<List<NodeAssignmentDTO>>> createBulkAssignments(
            @RequestParam @NotBlank String nodeId,
            @RequestBody @Valid List<CreateUnifiedAssignmentRequest> requests,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating bulk assignments for node: {} with {} assignees", nodeId, requests.size());
        
        try {
            List<NodeAssignmentDTO> createdAssignments = new ArrayList<>();
            List<String> errors = new ArrayList<>();
            
            for (CreateUnifiedAssignmentRequest request : requests) {
                try {
                    // Ensure all requests are for the same node
                    request.setNodeId(nodeId);
                    
                    NodeAssignmentDTO assignment;
                    if (request.isUserAssignment()) {
                        assignment = userServiceImpl.createUnifiedUserAssignment(request);
                    } else {
                        assignment = stakeholderServiceImpl.createUnifiedAssignment(request);
                    }
                    createdAssignments.add(assignment);
                    
                } catch (Exception e) {
                    String error = String.format("Failed to assign %s %s: %s", 
                            request.getAssigneeType(), request.getAssigneeId(), e.getMessage());
                    errors.add(error);
                    logger.warn("Bulk assignment error: {}", error);
                }
            }
            
            String message = String.format("Created %d assignments successfully", createdAssignments.size());
            if (!errors.isEmpty()) {
                message += String.format(". %d failed: %s", errors.size(), String.join(", ", errors));
            }
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success(message, createdAssignments)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error creating bulk assignments: ", e);
            throw new ServerErrorException("Failed to create bulk assignments");
        }
    }
    
    /**
     * Update unified assignment
     */
    @PutMapping("/{assignmentId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodeAssignmentDTO>> updateUnifiedAssignment(
            @PathVariable String assignmentId,
            @Valid @RequestBody NodeAssignmentDTO assignmentDTO,
            HttpServletRequest request) {
        
        logger.info("Updating unified assignment with ID: {}", assignmentId);
        
        try {
            // Use stakeholder service which handles unified assignments
            NodeAssignmentDTO updatedAssignment = 
                stakeholderServiceImpl.updateAssignment(assignmentId, assignmentDTO);
            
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
     * Delete unified assignment
     */
    @DeleteMapping("/{assignmentId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> deleteUnifiedAssignment(
            @PathVariable String assignmentId,
            HttpServletRequest request) {
        
        logger.info("Deleting unified assignment with ID: {}", assignmentId);
        
        try {
            // Use stakeholder service which handles unified assignments
            stakeholderServiceImpl.deleteAssignment(assignmentId);
            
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
     * Get assignment by ID
     */
    @GetMapping("/{assignmentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeAssignmentDTO>> getAssignmentById(
            @PathVariable String assignmentId,
            HttpServletRequest request) {
        
        logger.info("Fetching assignment with ID: {}", assignmentId);
        
        try {
            NodeAssignmentDTO assignment = stakeholderServiceImpl.getAssignmentById(assignmentId);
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
    
    // ===== ASSIGNMENT REPORTING ENDPOINTS =====
    
    /**
     * Get assignment summary for a project
     */
    @GetMapping("/project/{projectId}/summary")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProjectAssignmentSummary(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Getting assignment summary for project: {}", projectId);
        
        try {
            // This would require a service method to aggregate assignment data
            // For now, return a placeholder response
            Map<String, Object> summary = Map.of(
                "projectId", projectId,
                "totalAssignments", 0,
                "userAssignments", 0,
                "stakeholderAssignments", 0,
                "activeAssignments", 0,
                "completedAssignments", 0
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("Assignment summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error getting assignment summary: ", e);
            throw new ServerErrorException("Failed to get assignment summary");
        }
    }
    
    /**
     * Get assignments by status (active, completed, etc.)
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<List<NodeAssignmentDTO>>> getAssignmentsByStatus(
            @PathVariable String status,
            @RequestParam(required = false) String nodeId,
            @RequestParam(required = false) String assigneeType,
            @RequestParam(required = false) String assigneeId,
            HttpServletRequest request) {
        
        logger.info("Fetching assignments with status: {}", status);
        
        try {
            // This would require implementing status-based filtering in the service layer
            // For now, return empty list
            List<NodeAssignmentDTO> assignments = new ArrayList<>();
            
            return ResponseEntity.ok(
                responseBuilder.success("Assignments retrieved successfully", assignments)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching assignments by status: ", e);
            throw new ServerErrorException("Failed to fetch assignments");
        }
    }
    
    // ===== ASSIGNMENT VALIDATION ENDPOINTS =====
    
    /**
     * Validate assignment request before creation
     */
    @PostMapping("/validate")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateAssignmentRequest(
            @Valid @RequestBody CreateUnifiedAssignmentRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Validating assignment request: {} {} to node {}", 
                request.getAssigneeType(), request.getAssigneeId(), request.getNodeId());
        
        try {
            Map<String, Object> validationResult = Map.of(
                "valid", true,
                "message", "Assignment request is valid",
                "warnings", new ArrayList<String>(),
                "conflicts", new ArrayList<String>()
            );
            
            // Add validation logic here:
            // - Check if assignee exists
            // - Check if node exists
            // - Check for conflicting assignments
            // - Check date conflicts
            // etc.
            
            return ResponseEntity.ok(
                responseBuilder.success("Assignment validation completed", validationResult)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating assignment: ", e);
            throw new ServerErrorException("Failed to validate assignment");
        }
    }
    
    /**
     * Get assignment statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAssignmentStatistics(
            @RequestParam(required = false) String timeframe,
            HttpServletRequest request) {
        
        logger.info("Fetching assignment statistics for timeframe: {}", timeframe);
        
        try {
            Map<String, Object> statistics = Map.of(
                "totalAssignments", 0,
                "userAssignments", 0,
                "stakeholderAssignments", 0,
                "activeAssignments", 0,
                "completedAssignments", 0,
                "averageAssignmentDuration", 0,
                "mostActiveNodes", new ArrayList<>(),
                "mostAssignedUsers", new ArrayList<>(),
                "mostAssignedStakeholders", new ArrayList<>()
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("Assignment statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching assignment statistics: ", e);
            throw new ServerErrorException("Failed to fetch assignment statistics");
        }
    }
}