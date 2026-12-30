package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.dependency.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.DependencyService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dependencies")
public class DependencyController {
    
    private static final Logger logger = LoggerFactory.getLogger(DependencyController.class);
    
    private final DependencyService dependencyService;
    private final ApiResponseBuilder responseBuilder;
    
    public DependencyController(DependencyService dependencyService, 
                              ApiResponseBuilder responseBuilder) {
        this.dependencyService = dependencyService;
        this.responseBuilder = responseBuilder;
    }
    
    /**
     * Create dependency between nodes
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodeDependencyDTO>> createDependency(
            @Valid @RequestBody CreateDependencyRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating dependency: {} depends on {}", 
                    request.getDependentNodeId(), request.getPrerequisiteNodeId());
        
        try {
            NodeDependencyDTO dependency = dependencyService.createDependency(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Dependency created successfully", dependency)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate dependency: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating dependency: ", e);
            throw new ServerErrorException("Failed to create dependency");
        }
    }
    
    /**
     * Get dependency by ID
     */
    @GetMapping("/{dependencyId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeDependencyDTO>> getDependencyById(
            @PathVariable String dependencyId,
            HttpServletRequest request) {
        
        logger.info("Fetching dependency with ID: {}", dependencyId);
        
        try {
            NodeDependencyDTO dependency = dependencyService.getDependencyById(dependencyId);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency retrieved successfully", dependency)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Dependency not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching dependency: ", e);
            throw new ServerErrorException("Failed to fetch dependency");
        }
    }
    
    /**
     * Update dependency
     */
    @PutMapping("/{dependencyId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<NodeDependencyDTO>> updateDependency(
            @PathVariable String dependencyId,
            @Valid @RequestBody NodeDependencyDTO dependencyDTO,
            HttpServletRequest request) {
        
        logger.info("Updating dependency: {}", dependencyId);
        
        try {
            NodeDependencyDTO updated = dependencyService.updateDependency(dependencyId, dependencyDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency updated successfully", updated)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Dependency not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating dependency: ", e);
            throw new ServerErrorException("Failed to update dependency");
        }
    }
    
    /**
     * Delete dependency
     */
    @DeleteMapping("/{dependencyId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> deleteDependency(
            @PathVariable String dependencyId,
            HttpServletRequest request) {
        
        logger.info("Deleting dependency: {}", dependencyId);
        
        try {
            dependencyService.deleteDependency(dependencyId);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Dependency not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting dependency: ", e);
            throw new ServerErrorException("Failed to delete dependency");
        }
    }
    
    /**
     * Deactivate dependency (soft delete)
     */
    @PostMapping("/{dependencyId}/deactivate")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> deactivateDependency(
            @PathVariable String dependencyId,
            HttpServletRequest request) {
        
        logger.info("Deactivating dependency: {}", dependencyId);
        
        try {
            dependencyService.deactivateDependency(dependencyId);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency deactivated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Dependency not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deactivating dependency: ", e);
            throw new ServerErrorException("Failed to deactivate dependency");
        }
    }
    
    /**
     * Reactivate dependency
     */
    @PostMapping("/{dependencyId}/reactivate")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> reactivateDependency(
            @PathVariable String dependencyId,
            HttpServletRequest request) {
        
        logger.info("Reactivating dependency: {}", dependencyId);
        
        try {
            dependencyService.reactivateDependency(dependencyId);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency reactivated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Dependency not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot reactivate: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error reactivating dependency: ", e);
            throw new ServerErrorException("Failed to reactivate dependency");
        }
    }
    
    /**
     * Get dependencies for a node (where node is dependent)
     */
    @GetMapping("/node/{nodeId}/dependencies")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getNodeDependencies(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching dependencies for node: {}", nodeId);
        
        try {
            List<NodeDependencyDTO> dependencies = dependencyService.getNodeDependencies(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node dependencies retrieved successfully", dependencies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node dependencies: ", e);
            throw new ServerErrorException("Failed to fetch dependencies");
        }
    }
    
    /**
     * Get prerequisites for a node (where node is prerequisite)
     */
    @GetMapping("/node/{nodeId}/prerequisites")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getNodePrerequisites(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching prerequisites for node: {}", nodeId);
        
        try {
            List<NodeDependencyDTO> prerequisites = dependencyService.getNodePrerequisites(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node prerequisites retrieved successfully", prerequisites)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node prerequisites: ", e);
            throw new ServerErrorException("Failed to fetch prerequisites");
        }
    }
    
    /**
     * Get active dependencies for a node
     */
    @GetMapping("/node/{nodeId}/active")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getActiveDependencies(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching active dependencies for node: {}", nodeId);
        
        try {
            List<NodeDependencyDTO> dependencies = dependencyService.getActiveDependencies(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Active dependencies retrieved successfully", dependencies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching active dependencies: ", e);
            throw new ServerErrorException("Failed to fetch dependencies");
        }
    }
    
    /**
     * Get dependencies by type
     */
    @GetMapping("/type/{dependencyType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getDependenciesByType(
            @PathVariable String dependencyType,
            HttpServletRequest request) {
        
        logger.info("Fetching dependencies of type: {}", dependencyType);
        
        try {
            List<NodeDependencyDTO> dependencies = dependencyService.getDependenciesByType(dependencyType);
            return ResponseEntity.ok(
                responseBuilder.success("Dependencies retrieved successfully", dependencies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching dependencies by type: ", e);
            throw new ServerErrorException("Failed to fetch dependencies");
        }
    }
    
    /**
     * Get overridable dependencies
     */
    @GetMapping("/overridable")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getOverridableDependencies(
            HttpServletRequest request) {
        
        logger.info("Fetching overridable dependencies");
        
        try {
            List<NodeDependencyDTO> dependencies = dependencyService.getOverridableDependencies();
            return ResponseEntity.ok(
                responseBuilder.success("Overridable dependencies retrieved successfully", dependencies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching overridable dependencies: ", e);
            throw new ServerErrorException("Failed to fetch dependencies");
        }
    }
    
    /**
     * Get overridden dependencies
     */
    @GetMapping("/overridden")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getOverriddenDependencies(
            HttpServletRequest request) {
        
        logger.info("Fetching overridden dependencies");
        
        try {
            List<NodeDependencyDTO> dependencies = dependencyService.getOverriddenDependencies();
            return ResponseEntity.ok(
                responseBuilder.success("Overridden dependencies retrieved successfully", dependencies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching overridden dependencies: ", e);
            throw new ServerErrorException("Failed to fetch dependencies");
        }
    }
    
    /**
     * Search dependencies
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeDependencyDTO>>> searchDependencies(
            @RequestParam String query,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching dependencies with query: {}", query);
        
        try {
            Page<NodeDependencyDTO> dependencies = dependencyService.searchDependencies(query, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", dependencies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching dependencies: ", e);
            throw new ServerErrorException("Failed to search dependencies");
        }
    }
    
    /**
     * Get dependency chain for a node
     */
    @GetMapping("/node/{nodeId}/chain")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DependencyChainDTO>> getDependencyChain(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching dependency chain for node: {}", nodeId);
        
        try {
            DependencyChainDTO chain = dependencyService.getDependencyChain(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency chain retrieved successfully", chain)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching dependency chain: ", e);
            throw new ServerErrorException("Failed to fetch dependency chain");
        }
    }
    
    /**
     * Get upstream dependencies (all prerequisites recursively)
     */
    @GetMapping("/node/{nodeId}/upstream")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getUpstreamDependencies(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching upstream dependencies for node: {}", nodeId);
        
        try {
            List<NodeDependencyDTO> dependencies = dependencyService.getUpstreamDependencies(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Upstream dependencies retrieved successfully", dependencies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching upstream dependencies: ", e);
            throw new ServerErrorException("Failed to fetch dependencies");
        }
    }
    
    /**
     * Get downstream dependencies (all dependents recursively)
     */
    @GetMapping("/node/{nodeId}/downstream")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getDownstreamDependencies(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching downstream dependencies for node: {}", nodeId);
        
        try {
            List<NodeDependencyDTO> dependencies = dependencyService.getDownstreamDependencies(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Downstream dependencies retrieved successfully", dependencies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching downstream dependencies: ", e);
            throw new ServerErrorException("Failed to fetch dependencies");
        }
    }
    
    /**
     * Get critical path for a project
     */
    @GetMapping("/project/{projectId}/critical-path")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getCriticalPath(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching critical path for project: {}", projectId);
        
        try {
            List<NodeDependencyDTO> criticalPath = dependencyService.getCriticalPath(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Critical path retrieved successfully", criticalPath)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching critical path: ", e);
            throw new ServerErrorException("Failed to fetch critical path");
        }
    }
    
    /**
     * Get blocking dependencies for a node
     */
    @GetMapping("/node/{nodeId}/blocking")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getBlockingDependencies(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching blocking dependencies for node: {}", nodeId);
        
        try {
            List<NodeDependencyDTO> dependencies = dependencyService.getBlockingDependencies(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Blocking dependencies retrieved successfully", dependencies)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching blocking dependencies: ", e);
            throw new ServerErrorException("Failed to fetch dependencies");
        }
    }
    
    /**
     * Get dependency network for a project
     */
    @GetMapping("/project/{projectId}/network")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDependencyNetwork(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching dependency network for project: {}", projectId);
        
        try {
            Map<String, Object> network = dependencyService.getDependencyNetwork(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency network retrieved successfully", network)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching dependency network: ", e);
            throw new ServerErrorException("Failed to fetch network");
        }
    }
    
    /**
     * Validate dependency before creation
     */
    @PostMapping("/validate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DependencyValidationDTO>> validateDependency(
            @Valid @RequestBody CreateDependencyRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Validating dependency: {} depends on {}", 
                    request.getDependentNodeId(), request.getPrerequisiteNodeId());
        
        try {
            DependencyValidationDTO validation = dependencyService.validateDependency(request);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency validation completed", validation)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating dependency: ", e);
            throw new ServerErrorException("Failed to validate dependency");
        }
    }
    
    /**
     * Check for circular dependency
     */
    @GetMapping("/check-circular")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkCircularDependency(
            @RequestParam String dependentNodeId,
            @RequestParam String prerequisiteNodeId,
            HttpServletRequest request) {
        
        logger.info("Checking circular dependency between {} and {}", 
                    dependentNodeId, prerequisiteNodeId);
        
        try {
            boolean hasCircular = dependencyService.hasCircularDependency(dependentNodeId, prerequisiteNodeId);
            List<String> circularPath = hasCircular ? 
                dependencyService.findCircularDependencyPath(dependentNodeId) : null;
            
            Map<String, Object> response = Map.of(
                "hasCircularDependency", hasCircular,
                "circularPath", circularPath != null ? circularPath : List.of()
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("Circular dependency check completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking circular dependency: ", e);
            throw new ServerErrorException("Failed to check circular dependency");
        }
    }
    
    /**
     * Check if dependency can be created
     */
    @GetMapping("/can-create")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canCreateDependency(
            @RequestParam String dependentNodeId,
            @RequestParam String prerequisiteNodeId,
            HttpServletRequest request) {
        
        logger.info("Checking if dependency can be created: {} depends on {}", 
                    dependentNodeId, prerequisiteNodeId);
        
        try {
            boolean canCreate = dependencyService.canCreateDependency(dependentNodeId, prerequisiteNodeId);
            Map<String, Boolean> response = Map.of("canCreate", canCreate);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency creation check completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking dependency creation: ", e);
            throw new ServerErrorException("Failed to check dependency creation");
        }
    }
    
    /**
     * Find circular dependency path
     */
    @GetMapping("/node/{nodeId}/circular-path")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> findCircularDependencyPath(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Finding circular dependency path for node: {}", nodeId);
        
        try {
            List<String> path = dependencyService.findCircularDependencyPath(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Circular dependency path retrieved", path)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error finding circular path: ", e);
            throw new ServerErrorException("Failed to find circular path");
        }
    }
    
    /**
     * Validate dependency chain
     */
    @GetMapping("/node/{nodeId}/validate-chain")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<DependencyValidationDTO.ValidationIssue>>> validateDependencyChain(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Validating dependency chain for node: {}", nodeId);
        
        try {
            List<DependencyValidationDTO.ValidationIssue> issues = 
                dependencyService.validateDependencyChain(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency chain validation completed", issues)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating dependency chain: ", e);
            throw new ServerErrorException("Failed to validate chain");
        }
    }
    
    /**
     * Override dependency
     */
    @PostMapping("/override")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<NodeDependencyDTO>> overrideDependency(
            @Valid @RequestBody OverrideDependencyRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Overriding dependency: {}", request.getDependencyId());
        
        try {
            NodeDependencyDTO overridden = dependencyService.overrideDependency(request);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency overridden successfully", overridden)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Dependency not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error overriding dependency: ", e);
            throw new ServerErrorException("Failed to override dependency");
        }
    }
    
    /**
     * Cancel dependency override
     */
    @PostMapping("/{dependencyId}/cancel-override")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> cancelOverride(
            @PathVariable String dependencyId,
            HttpServletRequest request) {
        
        logger.info("Canceling override for dependency: {}", dependencyId);
        
        try {
            dependencyService.cancelOverride(dependencyId);
            return ResponseEntity.ok(
                responseBuilder.success("Override canceled successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Dependency not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error canceling override: ", e);
            throw new ServerErrorException("Failed to cancel override");
        }
    }
    
    /**
     * Get override history for a dependency
     */
    @GetMapping("/{dependencyId}/override-history")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeDependencyDTO>>> getOverrideHistory(
            @PathVariable String dependencyId,
            HttpServletRequest request) {
        
        logger.info("Fetching override history for dependency: {}", dependencyId);
        
        try {
            List<NodeDependencyDTO> history = dependencyService.getOverrideHistory(dependencyId);
            return ResponseEntity.ok(
                responseBuilder.success("Override history retrieved successfully", history)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching override history: ", e);
            throw new ServerErrorException("Failed to fetch history");
        }
    }
    
    /**
     * Get statistics for dependencies
     */
    @GetMapping("/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDependencyStatistics(
            @RequestParam(required = false) String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching dependency statistics for project: {}", projectId);
        
        try {
            Map<String, Object> statistics = dependencyService.getDependencyStatistics(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Dependency statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching dependency statistics: ", e);
            throw new ServerErrorException("Failed to fetch statistics");
        }
    }
    
    /**
     * Get execution order for a project
     */
    @GetMapping("/project/{projectId}/execution-order")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getExecutionOrder(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching execution order for project: {}", projectId);
        
        try {
            List<String> executionOrder = dependencyService.getExecutionOrder(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Execution order retrieved successfully", executionOrder)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching execution order: ", e);
            throw new ServerErrorException("Failed to fetch execution order");
        }
    }
}