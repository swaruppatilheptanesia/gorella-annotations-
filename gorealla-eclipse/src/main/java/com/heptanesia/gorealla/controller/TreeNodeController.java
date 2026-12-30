package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.project.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.TreeNodeService;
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
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/projects")
public class TreeNodeController {
    
    private static final Logger logger = LoggerFactory.getLogger(TreeNodeController.class);
    
    private final TreeNodeService projectNodeService;
    private final ApiResponseBuilder responseBuilder;
    
    public TreeNodeController(TreeNodeService projectNodeService, 
                                ApiResponseBuilder responseBuilder) {
        this.projectNodeService = projectNodeService;
        this.responseBuilder = responseBuilder;
    }
    
    /**
     * Move node to new parent
     */
    @PutMapping("/nodes/{nodeId}/move")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<Void>> moveNode(
            @PathVariable String nodeId,
            @Valid @RequestBody MoveNodeRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Moving node {} to new parent {}", nodeId, request.getNewParentNodeId());
        
        try {
            projectNodeService.moveNode(nodeId, request.getNewParentNodeId());
            
            return ResponseEntity.ok(
                responseBuilder.success("Node moved successfully")
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node or parent not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot move node: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error moving node: ", e);
            throw new ServerErrorException("Failed to move node");
        }
    }
    
    /**
     * Bulk create nodes
     */
    @PostMapping("/nodes/bulk")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<BulkOperationResult<TreeNodeDTO>>> bulkCreateNodes(
            @Valid @RequestBody BulkNodeCreateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk creating {} nodes", request.getNodes().size());
        
        try {
            BulkOperationResult<TreeNodeDTO> result = projectNodeService.bulkCreateNodes(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.CREATED : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All nodes created successfully" : 
                "Bulk create completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ValidationException e) {
            logger.error("Validation error in bulk create: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error in bulk create operation: ", e);
            throw new ServerErrorException("Failed to create nodes in bulk");
        }
    }
    
    /**
     * Bulk update nodes
     */
    @PutMapping("/nodes/bulk")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<BulkOperationResult<TreeNodeDTO>>> bulkUpdateNodes(
            @Valid @RequestBody BulkNodeUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating {} nodes", request.getUpdates().size());
        
        try {
            BulkOperationResult<TreeNodeDTO> result = projectNodeService.bulkUpdateNodes(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All nodes updated successfully" : 
                "Bulk update completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error in bulk update operation: ", e);
            throw new ServerErrorException("Failed to update nodes in bulk");
        }
    }
    
    /**
     * Bulk delete nodes
     */
    @DeleteMapping("/nodes/bulk")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<String>>> bulkDeleteNodes(
            @Valid @RequestBody BulkNodeDeleteRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk deleting {} nodes, force: {}", 
                   request.getNodeIds().size(), request.getForce());
        
        try {
            BulkOperationResult<String> result = projectNodeService.bulkDeleteNodes(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All nodes deleted successfully" : 
                "Bulk delete completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (BusinessException e) {
            logger.error("Business rule violation in bulk delete: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error in bulk delete operation: ", e);
            throw new ServerErrorException("Failed to delete nodes in bulk");
        }
    }
    
    /**
     * Validate bulk delete operation
     */
    @PostMapping("/nodes/bulk/validate-delete")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<BulkDeleteValidationResult>> validateBulkDelete(
            @RequestBody List<String> nodeIds,
            HttpServletRequest request) {
        
        logger.info("Validating bulk delete for {} nodes", nodeIds.size());
        
        try {
            BulkDeleteValidationResult result = projectNodeService.validateBulkDelete(nodeIds);
            return ResponseEntity.ok(
                responseBuilder.success("Bulk delete validation completed", result)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating bulk delete: ", e);
            throw new ServerErrorException("Failed to validate bulk delete operation");
        }
    }
    
    /**
     * Hierarchical search with multiple keywords
     */
    @GetMapping("/nodes/search/searchNodesArray")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<TreeNodeDTO>>> searchNodesWithPathsArray(
            @RequestParam String keywords,  // Changed to single string
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) String nodeTypeId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(defaultValue = "false") Boolean includePaths,
            @RequestParam(defaultValue = "false") Boolean includeStakeholders,
            @RequestParam(defaultValue = "false") Boolean includeProperties,
            @PageableDefault(size = 20, sort = "nodeName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        // Convert comma-separated string to list
        List<String> keywordsList = Arrays.stream(keywords.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        
        logger.info("Hierarchical search with {} keywords: {}", keywordsList.size(), keywordsList);
        
        try {
            SearchNodesRequest searchRequest = new SearchNodesRequest();
            searchRequest.setProjectId(projectId);
            searchRequest.setNodeTypeId(nodeTypeId);
            searchRequest.setStatus(status);
            searchRequest.setPriority(priority);
            searchRequest.setIncludePaths(includePaths);
            searchRequest.setIncludeStakeholders(includeStakeholders);
            searchRequest.setIncludeProperties(includeProperties);
            
            Page<TreeNodeDTO> nodes = projectNodeService.searchNodesWithPathsArray(keywordsList, searchRequest, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Hierarchical search results retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in hierarchical search: ", e);
            throw new ServerErrorException("Failed to perform hierarchical search");
        }
    }
    
    /**
     * Get project nodes with detailed information
     */
    @GetMapping("/{projectId}/nodes/detailed")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<TreeNodeDTO>>> getTreeNodesDetailed(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "false") Boolean includeStakeholders,
            @RequestParam(defaultValue = "false") Boolean includePaths,
            @RequestParam(defaultValue = "false") Boolean includeProperties,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching detailed nodes for project: {}", projectId);
        
        try {
            SearchNodesRequest searchRequest = new SearchNodesRequest();
            searchRequest.setProjectId(projectId);
            searchRequest.setIncludeStakeholders(includeStakeholders);
            searchRequest.setIncludePaths(includePaths);
            searchRequest.setIncludeProperties(includeProperties);
            
            Page<TreeNodeDTO> nodes = projectNodeService.searchNodesWithDetails("", searchRequest, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Project nodes with details retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Project not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching detailed project nodes: ", e);
            throw new ServerErrorException("Failed to fetch detailed project nodes");
        }
    }
    
    /**
     * Get nodes with children count
     */
    @GetMapping("/nodes/with-children")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TreeNodeDTO>>> getNodesWithChildren(
            @RequestParam(required = false) String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching nodes with children for project: {}", projectId);
        
        try {
            // This would be implemented as a new service method
            // For now, we'll use the existing search
            SearchNodesRequest searchRequest = new SearchNodesRequest();
            searchRequest.setProjectId(projectId);
            
            Page<TreeNodeDTO> nodesPage = projectNodeService.searchNodesWithDetails("", searchRequest, 
                    Pageable.unpaged());
            
            List<TreeNodeDTO> nodesWithChildren = nodesPage.getContent().stream()
                    .filter(node -> node.getChildCount() != null && node.getChildCount() > 0)
                    .collect(java.util.stream.Collectors.toList());
            
            return ResponseEntity.ok(
                responseBuilder.success("Nodes with children retrieved successfully", nodesWithChildren)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching nodes with children: ", e);
            throw new ServerErrorException("Failed to fetch nodes with children");
        }
    }
    
    /**
     * Get orphan nodes (nodes without proper parent references)
     */
    @GetMapping("/nodes/orphans")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<List<TreeNodeDTO>>> getOrphanNodes(
            @RequestParam(required = false) String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching orphan nodes for project: {}", projectId);
        
        try {
            // This would need a specific repository method to find orphan nodes
            // For now, return empty list with appropriate message
            List<TreeNodeDTO> orphanNodes = List.of();
            
            return ResponseEntity.ok(
                responseBuilder.success("Orphan nodes retrieved successfully", orphanNodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching orphan nodes: ", e);
            throw new ServerErrorException("Failed to fetch orphan nodes");
        }
    }
    
    /**
     * Get node statistics for bulk operations
     */
    @GetMapping("/nodes/bulk/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<BulkOperationStatistics>> getBulkOperationStatistics(
            @RequestParam(required = false) String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching bulk operation statistics for project: {}", projectId);
        
        try {
            BulkOperationStatistics stats = new BulkOperationStatistics();
            
            if (projectId != null) {
                // Get project-specific statistics
                List<TreeNodeDTO> allNodes = projectNodeService.getNodesByStatus(projectId, null);
                stats.setTotalNodes(allNodes.size());
                stats.setTotalProjects(1);
                
                // Count by status
                Map<String, Long> statusCounts = allNodes.stream()
                        .collect(java.util.stream.Collectors.groupingBy(
                            TreeNodeDTO::getStatus, 
                            java.util.stream.Collectors.counting()
                        ));
                stats.setStatusCounts(statusCounts);
                
                // Count deletable nodes
                List<String> nodeIds = allNodes.stream()
                        .map(TreeNodeDTO::getRecCode)
                        .collect(java.util.stream.Collectors.toList());
                
                BulkDeleteValidationResult validation = projectNodeService.validateBulkDelete(nodeIds);
                stats.setDeletableNodes(validation.getDeletableCount());
                stats.setNonDeletableNodes(validation.getNonDeletableCount());
            } else {
                // Get global statistics
                Page<TreeNodeDTO> projects = projectNodeService.getAllProjects(Pageable.unpaged());
                stats.setTotalProjects((int) projects.getTotalElements());
                stats.setTotalNodes(0); // Would need additional query for total nodes across all projects
            }
            
            return ResponseEntity.ok(
                responseBuilder.success("Bulk operation statistics retrieved successfully", stats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching bulk operation statistics: ", e);
            throw new ServerErrorException("Failed to fetch bulk operation statistics");
        }
    }
    
    /**
     * Create new project (root node)
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<TreeNodeDTO>> createProject(
            @Valid @RequestBody CreateTreeNodeRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new project: {}", request.getNodeName());
        
        try {
            TreeNodeDTO project = projectNodeService.createProject(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Project created successfully", project)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate project: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating project: ", e);
            throw new ServerErrorException("Failed to create project");
        }
    }
    
    /**
     * Get all projects with pagination
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<TreeNodeDTO>>> getAllProjects(
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all projects, page: {}, size: {}", 
                    pageable.getPageNumber(), pageable.getPageSize());
        
        try {
            Page<TreeNodeDTO> projects = projectNodeService.getAllProjects(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Projects retrieved successfully", projects)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching projects: ", e);
            throw new ServerErrorException("Failed to fetch projects");
        }
    }
    
    /**
     * Get projects by category
     */
    @GetMapping("/category/{categoryId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<TreeNodeDTO>>> getProjectsByCategory(
            @PathVariable String categoryId,
            @PageableDefault(size = 20, sort = "nodeName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching projects for category: {}", categoryId);
        
        try {
            Page<TreeNodeDTO> projects = projectNodeService.getProjectsByCategory(categoryId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Projects retrieved successfully", projects)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching projects by category: ", e);
            throw new ServerErrorException("Failed to fetch projects");
        }
    }
    
    /**
     * Get projects by manager
     */
    @GetMapping("/manager/{managerId}")
    @PreAuthorize("hasRole('Admin') or #managerId == authentication.name")
    public ResponseEntity<ApiResponse<Page<TreeNodeDTO>>> getProjectsByManager(
            @PathVariable String managerId,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching projects for manager: {}", managerId);
        
        try {
            Page<TreeNodeDTO> projects = projectNodeService.getProjectsByManager(managerId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Projects retrieved successfully", projects)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching projects by manager: ", e);
            throw new ServerErrorException("Failed to fetch projects");
        }
    }
    
    /**
     * Select distinct node names for NLP (flexsearch)
     */
    @GetMapping("/nodes/distinctNodeNames")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TreeNodeDTO>>> getDistinctNodeNames(HttpServletRequest request) {
    	logger.info("Fetching distinct node names");
        
        try {
            List<TreeNodeDTO> nodes = projectNodeService.getDistinctNodeNames();
            return ResponseEntity.ok(
                responseBuilder.success("Node names retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node: ", e);
            throw new ServerErrorException("Failed to fetch node names");
        }
    }
    /**
     * Get project/node by ID
     */
    @GetMapping("/nodes/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TreeNodeDTO>> getNodeById(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching node with ID: {}", nodeId);
        
        try {
            TreeNodeDTO node = projectNodeService.getNodeById(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node retrieved successfully", node)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node: ", e);
            throw new ServerErrorException("Failed to fetch node");
        }
    }
    
    /**
     * Create child node
     */
    @PostMapping("/nodes")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<TreeNodeDTO>> createNode(
            @Valid @RequestBody CreateTreeNodeRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new node: {} under parent: {}", 
                    request.getNodeName(), request.getParentNodeId());
        
        try {
            TreeNodeDTO node = projectNodeService.createNode(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Node created successfully", node)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Parent node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating node: ", e);
            throw new ServerErrorException("Failed to create node");
        }
    }
    
    /**
     * Update node
     */
    @PutMapping("/nodes/{nodeId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<TreeNodeDTO>> updateNode(
            @PathVariable String nodeId,
            @Valid @RequestBody TreeNodeDTO nodeDTO,
            HttpServletRequest request) {
        
        logger.info("Updating node with ID: {}", nodeId);
        
        try {
            TreeNodeDTO updatedNode = projectNodeService.updateNode(nodeId, nodeDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Node updated successfully", updatedNode)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating node: ", e);
            throw new ServerErrorException("Failed to update node");
        }
    }
    
    /**
     * Delete node
     */
    @DeleteMapping("/nodes/{nodeId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> deleteNode(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Deleting node with ID: {}", nodeId);
        
        try {
            projectNodeService.deleteNode(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete node: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting node: ", e);
            throw new ServerErrorException("Failed to delete node");
        }
    }
    
    /**
     * Get project tree structure
     */
    @GetMapping("/{projectId}/tree")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TreeNodeTreeDTO>>> getProjectTree(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching project tree for project: {}", projectId);
        
        try {
            List<TreeNodeTreeDTO> tree = projectNodeService.getProjectTree(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Project tree retrieved successfully", tree)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Project not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching project tree: ", e);
            throw new ServerErrorException("Failed to fetch project tree");
        }
    }
    
    /**
     * Get node children
     */
    @GetMapping("/nodes/{nodeId}/children")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TreeNodeTreeDTO>>> getNodeChildren(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching children for node: {}", nodeId);
        
        try {
            List<TreeNodeTreeDTO> children = projectNodeService.getNodeChildren(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node children retrieved successfully", children)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node children: ", e);
            throw new ServerErrorException("Failed to fetch node children");
        }
    }
    
    /**
     * Get node ancestors (path from root)
     */
    @GetMapping("/nodes/{nodeId}/ancestors")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TreeNodeDTO>>> getNodeAncestors(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching ancestors for node: {}", nodeId);
        
        try {
            List<TreeNodeDTO> ancestors = projectNodeService.getNodeAncestors(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node ancestors retrieved successfully", ancestors)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node ancestors: ", e);
            throw new ServerErrorException("Failed to fetch node ancestors");
        }
    }
    
    /**
     * Get node tree path
     */
    @GetMapping("/nodes/{nodeId}/path")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TreeNodeTreeDTO>> getNodeTreePath(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching tree path for node: {}", nodeId);
        
        try {
            TreeNodeTreeDTO path = projectNodeService.getNodeTreePath(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node path retrieved successfully", path)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node path: ", e);
            throw new ServerErrorException("Failed to fetch node path");
        }
    }
    
    /**
     * Search nodes
     */
    @GetMapping("/nodes/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<TreeNodeDTO>>> searchNodes(
            @RequestParam String query,
            @PageableDefault(size = 20, sort = "nodeName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching nodes with query: {}", query);
        
        try {
            Page<TreeNodeDTO> nodes = projectNodeService.searchNodes(query, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching nodes: ", e);
            throw new ServerErrorException("Failed to search nodes");
        }
    }
    
    /**
     * Get nodes by status within a project
     */
    @GetMapping("/{projectId}/nodes/status/{status}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TreeNodeDTO>>> getNodesByStatus(
            @PathVariable String projectId,
            @PathVariable String status,
            HttpServletRequest request) {
        
        logger.info("Fetching nodes with status {} for project: {}", status, projectId);
        
        try {
            List<TreeNodeDTO> nodes = projectNodeService.getNodesByStatus(projectId, status);
            return ResponseEntity.ok(
                responseBuilder.success("Nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching nodes by status: ", e);
            throw new ServerErrorException("Failed to fetch nodes");
        }
    }
    
    /**
     * Get critical nodes
     */
    @GetMapping("/{projectId}/nodes/critical")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TreeNodeDTO>>> getCriticalNodes(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "0.9") BigDecimal threshold,
            HttpServletRequest request) {
        
        logger.info("Fetching critical nodes for project: {} with threshold: {}", projectId, threshold);
        
        try {
            List<TreeNodeDTO> nodes = projectNodeService.getCriticalNodes(projectId, threshold);
            return ResponseEntity.ok(
                responseBuilder.success("Critical nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching critical nodes: ", e);
            throw new ServerErrorException("Failed to fetch critical nodes");
        }
    }
    
    /**
     * Update node progress
     */
    @PutMapping("/nodes/{nodeId}/progress")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<Void>> updateNodeProgress(
            @PathVariable String nodeId,
            @RequestParam BigDecimal completionPercentage,
            HttpServletRequest request) {
        
        logger.info("Updating progress for node: {} to {}%", nodeId, completionPercentage);
        
        try {
            projectNodeService.updateNodeProgress(nodeId, completionPercentage);
            return ResponseEntity.ok(
                responseBuilder.success("Node progress updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Invalid progress value: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating node progress: ", e);
            throw new ServerErrorException("Failed to update node progress");
        }
    }
    
    /**
     * Update node status
     */
    @PutMapping("/nodes/{nodeId}/status")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<Void>> updateNodeStatus(
            @PathVariable String nodeId,
            @RequestParam String status,
            HttpServletRequest request) {
        
        logger.info("Updating status for node: {} to {}", nodeId, status);
        
        try {
            projectNodeService.updateNodeStatus(nodeId, status);
            return ResponseEntity.ok(
                responseBuilder.success("Node status updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot change status: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating node status: ", e);
            throw new ServerErrorException("Failed to update node status");
        }
    }
    
    /**
     * Get progress summary for a project
     */
    @GetMapping("/{projectId}/progress-summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, BigDecimal>>> getProgressSummary(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching progress summary for project: {}", projectId);
        
        try {
            Map<String, BigDecimal> summary = projectNodeService.getProgressSummary(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Progress summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Project not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching progress summary: ", e);
            throw new ServerErrorException("Failed to fetch progress summary");
        }
    }
    
    /**
     * Update custom properties for a node
     */
    @PutMapping("/nodes/{nodeId}/properties")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<Void>> updateCustomProperties(
            @PathVariable String nodeId,
            @RequestBody Map<String, Object> properties,
            HttpServletRequest request) {
        
        logger.info("Updating custom properties for node: {}", nodeId);
        
        try {
            projectNodeService.updateCustomProperties(nodeId, properties);
            return ResponseEntity.ok(
                responseBuilder.success("Custom properties updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating custom properties: ", e);
            throw new ServerErrorException("Failed to update custom properties");
        }
    }
    
    /**
     * Get custom properties for a node
     */
    @GetMapping("/nodes/{nodeId}/properties")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCustomProperties(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching custom properties for node: {}", nodeId);
        
        try {
            Map<String, Object> properties = projectNodeService.getCustomProperties(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Custom properties retrieved successfully", properties)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching custom properties: ", e);
            throw new ServerErrorException("Failed to fetch custom properties");
        }
    }
    
    /**
     * Get all tree categories
     */
    @GetMapping("/categories")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TreeCategoryDTO>>> getAllTreeCategories(
            HttpServletRequest request) {
        
        logger.info("Fetching all tree categories");
        
        try {
            List<TreeCategoryDTO> categories = projectNodeService.getAllTreeCategories();
            return ResponseEntity.ok(
                responseBuilder.success("Tree categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching tree categories: ", e);
            throw new ServerErrorException("Failed to fetch tree categories");
        }
    }
    
    /**
     * Get all node types
     */
    @GetMapping("/node-types")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeTypeDTO>>> getAllNodeTypes(
            HttpServletRequest request) {
        
        logger.info("Fetching all node types");
        
        try {
            List<NodeTypeDTO> nodeTypes = projectNodeService.getAllNodeTypes();
            return ResponseEntity.ok(
                responseBuilder.success("Node types retrieved successfully", nodeTypes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node types: ", e);
            throw new ServerErrorException("Failed to fetch node types");
        }
    }
    
    /**
     * Check if node can be deleted
     */
    @GetMapping("/nodes/{nodeId}/can-delete")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canDeleteNode(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Checking if node {} can be deleted", nodeId);
        
        try {
            boolean canDelete = projectNodeService.canDeleteNode(nodeId);
            Map<String, Boolean> response = Map.of("canDelete", canDelete);
            return ResponseEntity.ok(
                responseBuilder.success("Delete check completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking node deletion: ", e);
            throw new ServerErrorException("Failed to check node deletion");
        }
    }
}