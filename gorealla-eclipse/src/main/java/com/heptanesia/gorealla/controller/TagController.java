package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.tag.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.TagService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tags")
public class TagController {
    
    private static final Logger logger = LoggerFactory.getLogger(TagController.class);
    
    private final TagService tagService;
    private final ApiResponseBuilder responseBuilder;
    
    public TagController(TagService tagService, ApiResponseBuilder responseBuilder) {
        this.tagService = tagService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== Tag Category Management =====
    
    @PostMapping("/categories")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<TagCategoryDTO>> createTagCategory(
            @Valid @RequestBody TagCategoryDTO tagCategoryDTO,
            HttpServletRequest request) {
        
        logger.info("Creating tag category: {}", tagCategoryDTO.getCategoryName());
        
        try {
            TagCategoryDTO created = tagService.createTagCategory(tagCategoryDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Tag category created successfully", created)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate tag category: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating tag category: ", e);
            throw new ServerErrorException("Failed to create tag category");
        }
    }
    
    @GetMapping("/categories/{categoryId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TagCategoryDTO>> getTagCategoryById(
            @PathVariable String categoryId,
            HttpServletRequest request) {
        
        logger.info("Fetching tag category: {}", categoryId);
        
        try {
            TagCategoryDTO category = tagService.getTagCategoryById(categoryId);
            return ResponseEntity.ok(
                responseBuilder.success("Tag category retrieved successfully", category)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Tag category not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching tag category: ", e);
            throw new ServerErrorException("Failed to fetch tag category");
        }
    }
    
    @PutMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<TagCategoryDTO>> updateTagCategory(
            @PathVariable String categoryId,
            @Valid @RequestBody TagCategoryDTO tagCategoryDTO,
            HttpServletRequest request) {
        
        logger.info("Updating tag category: {}", categoryId);
        
        try {
            TagCategoryDTO updated = tagService.updateTagCategory(categoryId, tagCategoryDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Tag category updated successfully", updated)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Tag category not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating tag category: ", e);
            throw new ServerErrorException("Failed to update tag category");
        }
    }
    
    @DeleteMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteTagCategory(
            @PathVariable String categoryId,
            HttpServletRequest request) {
        
        logger.info("Deleting tag category: {}", categoryId);
        
        try {
            tagService.deleteTagCategory(categoryId);
            return ResponseEntity.ok(
                responseBuilder.success("Tag category deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Tag category not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete tag category: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting tag category: ", e);
            throw new ServerErrorException("Failed to delete tag category");
        }
    }
    
    @GetMapping("/categories")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TagCategoryDTO>>> getAllTagCategories(
            HttpServletRequest request) {
        
        logger.info("Fetching all tag categories");
        
        try {
            List<TagCategoryDTO> categories = tagService.getAllTagCategories();
            return ResponseEntity.ok(
                responseBuilder.success("Tag categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching tag categories: ", e);
            throw new ServerErrorException("Failed to fetch tag categories");
        }
    }
    
    @GetMapping("/categories/type/{categoryType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TagCategoryDTO>>> getTagCategoriesByType(
            @PathVariable String categoryType,
            HttpServletRequest request) {
        
        logger.info("Fetching tag categories of type: {}", categoryType);
        
        try {
            List<TagCategoryDTO> categories = tagService.getTagCategoriesByType(categoryType);
            return ResponseEntity.ok(
                responseBuilder.success("Tag categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching tag categories by type: ", e);
            throw new ServerErrorException("Failed to fetch tag categories");
        }
    }
    
    // ===== Tag Definition Management =====
    
    @PostMapping("/categories/{categoryId}/definitions")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<TagDefinitionDTO>> createTagDefinition(
            @PathVariable String categoryId,
            @Valid @RequestBody TagDefinitionDTO tagDefinitionDTO,
            HttpServletRequest request) {
        
        logger.info("Creating tag definition in category: {}", categoryId);
        
        try {
            TagDefinitionDTO created = tagService.createTagDefinition(categoryId, tagDefinitionDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Tag definition created successfully", created)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Category not found: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate tag: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating tag definition: ", e);
            throw new ServerErrorException("Failed to create tag definition");
        }
    }
    
    @GetMapping("/definitions/{definitionId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TagDefinitionDTO>> getTagDefinitionById(
            @PathVariable String definitionId,
            HttpServletRequest request) {
        
        logger.info("Fetching tag definition: {}", definitionId);
        
        try {
            TagDefinitionDTO definition = tagService.getTagDefinitionById(definitionId);
            return ResponseEntity.ok(
                responseBuilder.success("Tag definition retrieved successfully", definition)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Tag definition not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching tag definition: ", e);
            throw new ServerErrorException("Failed to fetch tag definition");
        }
    }
    
    @PutMapping("/definitions/{definitionId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<TagDefinitionDTO>> updateTagDefinition(
            @PathVariable String definitionId,
            @Valid @RequestBody TagDefinitionDTO tagDefinitionDTO,
            HttpServletRequest request) {
        
        logger.info("Updating tag definition: {}", definitionId);
        
        try {
            TagDefinitionDTO updated = tagService.updateTagDefinition(definitionId, tagDefinitionDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Tag definition updated successfully", updated)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Tag definition not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating tag definition: ", e);
            throw new ServerErrorException("Failed to update tag definition");
        }
    }
    
    @DeleteMapping("/definitions/{definitionId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteTagDefinition(
            @PathVariable String definitionId,
            HttpServletRequest request) {
        
        logger.info("Deleting tag definition: {}", definitionId);
        
        try {
            tagService.deleteTagDefinition(definitionId);
            return ResponseEntity.ok(
                responseBuilder.success("Tag definition deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Tag definition not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete tag: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting tag definition: ", e);
            throw new ServerErrorException("Failed to delete tag definition");
        }
    }
    
    @GetMapping("/categories/{categoryId}/definitions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TagDefinitionDTO>>> getTagDefinitionsByCategory(
            @PathVariable String categoryId,
            HttpServletRequest request) {
        
        logger.info("Fetching tag definitions for category: {}", categoryId);
        
        try {
            List<TagDefinitionDTO> definitions = tagService.getTagDefinitionsByCategory(categoryId);
            return ResponseEntity.ok(
                responseBuilder.success("Tag definitions retrieved successfully", definitions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching tag definitions: ", e);
            throw new ServerErrorException("Failed to fetch tag definitions");
        }
    }
    
    @GetMapping("/definitions/default")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TagDefinitionDTO>>> getDefaultTags(
            HttpServletRequest request) {
        
        logger.info("Fetching default tags");
        
        try {
            List<TagDefinitionDTO> tags = tagService.getDefaultTags();
            return ResponseEntity.ok(
                responseBuilder.success("Default tags retrieved successfully", tags)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching default tags: ", e);
            throw new ServerErrorException("Failed to fetch default tags");
        }
    }
    
    // ===== Tag Permission Management =====
    
    @PostMapping("/permissions")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<TagPermissionDTO>> createTagPermission(
            @Valid @RequestBody TagPermissionDTO tagPermissionDTO,
            HttpServletRequest request) {
        
        logger.info("Creating tag permission for role: {}", tagPermissionDTO.getUserRole());
        
        try {
            TagPermissionDTO created = tagService.createTagPermission(tagPermissionDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Tag permission created successfully", created)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate permission: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating tag permission: ", e);
            throw new ServerErrorException("Failed to create tag permission");
        }
    }
    
    @PutMapping("/permissions/{permissionId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<TagPermissionDTO>> updateTagPermission(
            @PathVariable String permissionId,
            @Valid @RequestBody TagPermissionDTO tagPermissionDTO,
            HttpServletRequest request) {
        
        logger.info("Updating tag permission: {}", permissionId);
        
        try {
            TagPermissionDTO updated = tagService.updateTagPermission(permissionId, tagPermissionDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Tag permission updated successfully", updated)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Permission not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating tag permission: ", e);
            throw new ServerErrorException("Failed to update tag permission");
        }
    }
    
    @DeleteMapping("/permissions/{permissionId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteTagPermission(
            @PathVariable String permissionId,
            HttpServletRequest request) {
        
        logger.info("Deleting tag permission: {}", permissionId);
        
        try {
            tagService.deleteTagPermission(permissionId);
            return ResponseEntity.ok(
                responseBuilder.success("Tag permission deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Permission not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting tag permission: ", e);
            throw new ServerErrorException("Failed to delete tag permission");
        }
    }
    
    @GetMapping("/permissions/role/{userRole}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TagPermissionDTO>>> getPermissionsForRole(
            @PathVariable String userRole,
            HttpServletRequest request) {
        
        logger.info("Fetching permissions for role: {}", userRole);
        
        try {
            List<TagPermissionDTO> permissions = tagService.getPermissionsByRole(userRole);
            return ResponseEntity.ok(
                responseBuilder.success("Permissions retrieved successfully", permissions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching permissions: ", e);
            throw new ServerErrorException("Failed to fetch permissions");
        }
    }
    
    // ===== Node Tagging =====
    
    @PostMapping("/nodes/{nodeId}/tag")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeTagDTO>> tagNode(
            @PathVariable String nodeId,
            @Valid @RequestBody TagAssignmentRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        logger.info("Tagging node {} with tag: {}", nodeId, 
                   request.getTagDefinitionId() != null ? request.getTagDefinitionId() : request.getFreeFormTagValue());
        
        try {
            request.setNodeId(nodeId); // Set nodeId from path parameter
            NodeTagDTO nodeTag = tagService.assignTagToNode(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Node tagged successfully", nodeTag)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot tag node: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error tagging node: ", e);
            throw new ServerErrorException("Failed to tag node");
        }
    }
    
    @PostMapping("/nodes/tag-multiple")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> tagMultipleNodes(
            @Valid @RequestBody BulkTagAssignmentRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        
        logger.info("Tagging {} nodes", request.getNodeIds().size());
        
        try {
            tagService.assignTagsToNodes(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Nodes tagged successfully")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error tagging multiple nodes: ", e);
            throw new ServerErrorException("Failed to tag nodes");
        }
    }
    
    @DeleteMapping("/nodes/{nodeId}/tags/{tagId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager') or @tagService.isTagOwner(#tagId, authentication.name)")
    public ResponseEntity<ApiResponse<Void>> removeNodeTag(
            @PathVariable String nodeId,
            @PathVariable String tagId,
            HttpServletRequest request) {
        
        logger.info("Removing tag {} from node {}", tagId, nodeId);
        
        try {
            tagService.removeTagFromNode(nodeId, tagId);
            return ResponseEntity.ok(
                responseBuilder.success("Tag removed successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node tag not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error removing node tag: ", e);
            throw new ServerErrorException("Failed to remove tag");
        }
    }
    
    @GetMapping("/nodes/{nodeId}/tags")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeTagDTO>>> getNodeTags(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching tags for node: {}", nodeId);
        
        try {
            List<NodeTagDTO> tags = tagService.getNodeTags(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node tags retrieved successfully", tags)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node tags: ", e);
            throw new ServerErrorException("Failed to fetch node tags");
        }
    }
    
    @GetMapping("/definitions/{tagDefinitionId}/nodes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeTagDTO>>> getNodesByTag(
            @PathVariable String tagDefinitionId,
            @PageableDefault(size = 20, sort = "taggedDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching nodes with tag: {}", tagDefinitionId);
        
        try {
            Page<NodeTagDTO> nodes = tagService.getNodesByTag(tagDefinitionId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Tagged nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching nodes by tag: ", e);
            throw new ServerErrorException("Failed to fetch nodes");
        }
    }
    
    @GetMapping("/categories/{categoryId}/nodes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeTagDTO>>> getNodesByCategory(
            @PathVariable String categoryId,
            @PageableDefault(size = 20, sort = "taggedDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching nodes tagged with category: {}", categoryId);
        
        try {
            Page<NodeTagDTO> nodes = tagService.getNodesByCategory(categoryId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Tagged nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching nodes by category: ", e);
            throw new ServerErrorException("Failed to fetch nodes");
        }
    }
    
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeTagDTO>>> searchNodeTags(
            @RequestParam String query,
            @PageableDefault(size = 20, sort = "taggedDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching tags with query: {}", query);
        
        try {
            Page<NodeTagDTO> tags = tagService.searchNodeTags(query, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", tags)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching tags: ", e);
            throw new ServerErrorException("Failed to search tags");
        }
    }
    
    @GetMapping("/popular")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TagDefinitionDTO>>> getPopularTags(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching top {} popular tags", limit);
        
        try {
            List<TagDefinitionDTO> popularTags = tagService.getPopularTags(limit);
            return ResponseEntity.ok(
                responseBuilder.success("Popular tags retrieved successfully", popularTags)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching popular tags: ", e);
            throw new ServerErrorException("Failed to fetch popular tags");
        }
    }
    
    @GetMapping("/tag-cloud")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TagCloudDTO>>> getTagCloud(
            @RequestParam(required = false) String tagType,
            @RequestParam(defaultValue = "20") int limit,
            HttpServletRequest request) {
        
        logger.info("Generating tag cloud for type: {}", tagType);
        
        try {
            List<TagCloudDTO> tagCloud = tagService.getTagCloud(tagType, limit);
            return ResponseEntity.ok(
                responseBuilder.success("Tag cloud generated successfully", tagCloud)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating tag cloud: ", e);
            throw new ServerErrorException("Failed to generate tag cloud");
        }
    }
}