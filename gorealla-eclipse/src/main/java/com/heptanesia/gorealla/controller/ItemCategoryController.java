package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.ItemCategoryService;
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
@RequestMapping("/api/v1/item-categories")
public class ItemCategoryController {
    
    private static final Logger logger = LoggerFactory.getLogger(ItemCategoryController.class);
    
    private final ItemCategoryService itemCategoryService;
    private final ApiResponseBuilder responseBuilder;
    
    public ItemCategoryController(ItemCategoryService itemCategoryService,
                                 ApiResponseBuilder responseBuilder) {
        this.itemCategoryService = itemCategoryService;
        this.responseBuilder = responseBuilder;
    }
    
    // === CRUD Operations ===
    
    /**
     * Create new item category
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<ItemCategoryDTO>> createCategory(
            @Valid @RequestBody CreateItemCategoryRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new item category: {}", request.getCategoryName());
        
        try {
            ItemCategoryDTO createdCategory = itemCategoryService.createCategory(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Item category created successfully", createdCategory)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate category: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating category: ", e);
            throw new ServerErrorException("Failed to create item category");
        }
    }
    
    /**
     * Get category by ID
     */
    @GetMapping("/{categoryId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ItemCategoryDTO>> getCategoryById(
            @PathVariable String categoryId,
            HttpServletRequest request) {
        
        logger.info("Fetching category with ID: {}", categoryId);
        
        try {
            ItemCategoryDTO category = itemCategoryService.getCategoryById(categoryId);
            return ResponseEntity.ok(
                responseBuilder.success("Category retrieved successfully", category)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Category not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching category: ", e);
            throw new ServerErrorException("Failed to fetch category");
        }
    }
    
    /**
     * Update category
     */
    @PutMapping("/{categoryId}")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager', 'ProcurementManager')")
    public ResponseEntity<ApiResponse<ItemCategoryDTO>> updateCategory(
            @PathVariable String categoryId,
            @Valid @RequestBody ItemCategoryDTO categoryDTO,
            HttpServletRequest request) {
        
        logger.info("Updating category with ID: {}", categoryId);
        
        try {
            ItemCategoryDTO updatedCategory = itemCategoryService.updateCategory(categoryId, categoryDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Category updated successfully", updatedCategory)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Category not found: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate category data: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating category: ", e);
            throw new ServerErrorException("Failed to update category");
        }
    }
    
    /**
     * Delete category
     */
    @DeleteMapping("/{categoryId}")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @PathVariable String categoryId,
            HttpServletRequest request) {
        
        logger.info("Deleting category with ID: {}", categoryId);
        
        try {
            itemCategoryService.deleteCategory(categoryId);
            return ResponseEntity.ok(
                responseBuilder.success("Category deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Category not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete category: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting category: ", e);
            throw new ServerErrorException("Failed to delete category");
        }
    }
    
    // === Search and Filtering ===
    
    /**
     * Get all categories with pagination
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ItemCategoryDTO>>> getAllCategories(
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all categories, page: {}, size: {}", 
                    pageable.getPageNumber(), pageable.getPageSize());
        
        try {
            Page<ItemCategoryDTO> categories = itemCategoryService.getAllCategories(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching categories: ", e);
            throw new ServerErrorException("Failed to fetch categories");
        }
    }
    
    /**
     * Search categories with multiple filters
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ItemCategoryDTO>>> searchCategories(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String parentCategoryId,
            @RequestParam(required = false) Integer categoryLevel,
            @RequestParam(required = false) Boolean isTestingRequired,
            @RequestParam(required = false) Boolean isSampleRequired,
            @RequestParam(required = false) Boolean isQRTrackingRequired,
            @RequestParam(required = false) String defaultUnit,
            @RequestParam(defaultValue = "false") Boolean includeInactive,
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching categories with term: '{}' and filters", searchTerm);
        
        try {
            ItemCategorySearchRequest searchRequest = new ItemCategorySearchRequest();
            searchRequest.setParentCategoryId(parentCategoryId);
            searchRequest.setCategoryLevel(categoryLevel);
            searchRequest.setIsTestingRequired(isTestingRequired);
            searchRequest.setIsSampleRequired(isSampleRequired);
            searchRequest.setIsQRTrackingRequired(isQRTrackingRequired);
            searchRequest.setDefaultUnit(defaultUnit);
            searchRequest.setIncludeInactive(includeInactive);
            
            Page<ItemCategoryDTO> categories = itemCategoryService.searchCategories(searchTerm, searchRequest, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching categories: ", e);
            throw new ServerErrorException("Failed to search categories");
        }
    }
    
    /**
     * Get categories by requirements
     */
    @GetMapping("/requirements")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getCategoriesByRequirements(
            @RequestParam(required = false) Boolean isTestingRequired,
            @RequestParam(required = false) Boolean isSampleRequired,
            @RequestParam(required = false) Boolean isQRTrackingRequired,
            HttpServletRequest request) {
        
        logger.info("Fetching categories by requirements - testing: {}, sample: {}, QR: {}", 
                   isTestingRequired, isSampleRequired, isQRTrackingRequired);
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getCategoriesByRequirements(
                isTestingRequired, isSampleRequired, isQRTrackingRequired);
            
            return ResponseEntity.ok(
                responseBuilder.success("Categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching categories by requirements: ", e);
            throw new ServerErrorException("Failed to fetch categories by requirements");
        }
    }
    
    /**
     * Get categories by level
     */
    @GetMapping("/level/{categoryLevel}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getCategoriesByLevel(
            @PathVariable Integer categoryLevel,
            HttpServletRequest request) {
        
        logger.info("Fetching categories for level: {}", categoryLevel);
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getCategoriesByLevel(categoryLevel);
            return ResponseEntity.ok(
                responseBuilder.success("Categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching categories by level: ", e);
            throw new ServerErrorException("Failed to fetch categories by level");
        }
    }
    
    /**
     * Get root categories
     */
    @GetMapping("/root")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getRootCategories(
            HttpServletRequest request) {
        
        logger.info("Fetching root categories");
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getRootCategories();
            return ResponseEntity.ok(
                responseBuilder.success("Root categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching root categories: ", e);
            throw new ServerErrorException("Failed to fetch root categories");
        }
    }
    
    /**
     * Get subcategories by parent
     */
    @GetMapping("/{categoryId}/children")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getSubCategories(
            @PathVariable String categoryId,
            HttpServletRequest request) {
        
        logger.info("Fetching subcategories for parent: {}", categoryId);
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getSubCategories(categoryId);
            return ResponseEntity.ok(
                responseBuilder.success("Subcategories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching subcategories: ", e);
            throw new ServerErrorException("Failed to fetch subcategories");
        }
    }
    
    /**
     * Get leaf categories (categories with no children)
     */
    @GetMapping("/leaf")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getLeafCategories(
            HttpServletRequest request) {
        
        logger.info("Fetching leaf categories");
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getLeafCategories();
            return ResponseEntity.ok(
                responseBuilder.success("Leaf categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching leaf categories: ", e);
            throw new ServerErrorException("Failed to fetch leaf categories");
        }
    }
    
    // === Compliance and Standards ===
    
    /**
     * Get categories by compliance standard
     */
    @GetMapping("/compliance/{standard}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getCategoriesByComplianceStandard(
            @PathVariable String standard,
            HttpServletRequest request) {
        
        logger.info("Fetching categories for compliance standard: {}", standard);
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getCategoriesByComplianceStandard(standard);
            return ResponseEntity.ok(
                responseBuilder.success("Categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching categories by compliance standard: ", e);
            throw new ServerErrorException("Failed to fetch categories by compliance standard");
        }
    }
    
    /**
     * Get categories by default unit
     */
    @GetMapping("/unit/{unit}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getCategoriesByDefaultUnit(
            @PathVariable String unit,
            HttpServletRequest request) {
        
        logger.info("Fetching categories for default unit: {}", unit);
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getCategoriesByDefaultUnit(unit);
            return ResponseEntity.ok(
                responseBuilder.success("Categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching categories by default unit: ", e);
            throw new ServerErrorException("Failed to fetch categories by default unit");
        }
    }
    
    /**
     * Get categories requiring testing
     */
    @GetMapping("/testing-required")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getCategoriesRequiringTesting(
            HttpServletRequest request) {
        
        logger.info("Fetching categories requiring testing");
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getCategoriesRequiringTesting();
            return ResponseEntity.ok(
                responseBuilder.success("Categories requiring testing retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching categories requiring testing: ", e);
            throw new ServerErrorException("Failed to fetch categories requiring testing");
        }
    }
    
    /**
     * Get categories requiring samples
     */
    @GetMapping("/sample-required")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getCategoriesRequiringSamples(
            HttpServletRequest request) {
        
        logger.info("Fetching categories requiring samples");
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getCategoriesRequiringSamples();
            return ResponseEntity.ok(
                responseBuilder.success("Categories requiring samples retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching categories requiring samples: ", e);
            throw new ServerErrorException("Failed to fetch categories requiring samples");
        }
    }
    
    /**
     * Get categories requiring QR tracking
     */
    @GetMapping("/qr-tracking-required")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemCategoryDTO>>> getCategoriesRequiringQRTracking(
            HttpServletRequest request) {
        
        logger.info("Fetching categories requiring QR tracking");
        
        try {
            List<ItemCategoryDTO> categories = itemCategoryService.getCategoriesRequiringQRTracking();
            return ResponseEntity.ok(
                responseBuilder.success("Categories requiring QR tracking retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching categories requiring QR tracking: ", e);
            throw new ServerErrorException("Failed to fetch categories requiring QR tracking");
        }
    }
    
    // === Statistics and Analytics ===
    
    /**
     * Get category statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCategoryStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching category statistics");
        
        try {
            Map<String, Object> statistics = itemCategoryService.getCategoryStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Category statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching category statistics: ", e);
            throw new ServerErrorException("Failed to fetch category statistics");
        }
    }
    
    // === Batch Operations ===
    
    /**
     * Update display order for category
     */
    @PutMapping("/{categoryId}/display-order")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<Void>> updateDisplayOrder(
            @PathVariable String categoryId,
            @RequestParam Integer displayOrder,
            HttpServletRequest request) {
        
        logger.info("Updating display order for category {} to {}", categoryId, displayOrder);
        
        try {
            itemCategoryService.updateDisplayOrder(categoryId, displayOrder);
            return ResponseEntity.ok(
                responseBuilder.success("Display order updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Category not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating display order: ", e);
            throw new ServerErrorException("Failed to update display order");
        }
    }
    
    /**
     * Batch delete categories
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<Void>> batchDeleteCategories(
            @RequestBody List<String> categoryIds,
            HttpServletRequest request) {
        
        logger.info("Batch deleting {} categories", categoryIds.size());
        
        try {
            itemCategoryService.batchDeleteCategories(categoryIds);
            return ResponseEntity.ok(
                responseBuilder.success("Categories deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (BusinessException e) {
            logger.error("Cannot delete categories: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error in batch delete: ", e);
            throw new ServerErrorException("Failed to delete categories");
        }
    }
    
    // === Validation ===
    
    /**
     * Check category code uniqueness
     */
    @GetMapping("/validate/category-code/{categoryCode}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkCategoryCodeUniqueness(
            @PathVariable String categoryCode,
            @RequestParam(required = false) String excludeId,
            HttpServletRequest request) {
        
        logger.info("Checking uniqueness for category code: {}", categoryCode);
        
        try {
            boolean isUnique = itemCategoryService.isCategoryCodeUnique(categoryCode, excludeId);
            Map<String, Boolean> response = Map.of("isUnique", isUnique);
            return ResponseEntity.ok(
                responseBuilder.success("Category code validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating category code: ", e);
            throw new ServerErrorException("Failed to validate category code");
        }
    }
    
    /**
     * Check category name uniqueness under parent
     */
    @GetMapping("/validate/category-name")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkCategoryNameUniqueness(
            @RequestParam String categoryName,
            @RequestParam(required = false) String parentCategoryId,
            @RequestParam(required = false) String excludeId,
            HttpServletRequest request) {
        
        logger.info("Checking uniqueness for category name: {} under parent: {}", categoryName, parentCategoryId);
        
        try {
            boolean isUnique = itemCategoryService.isCategoryNameUniqueUnderParent(categoryName, parentCategoryId, excludeId);
            Map<String, Boolean> response = Map.of("isUnique", isUnique);
            return ResponseEntity.ok(
                responseBuilder.success("Category name validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating category name: ", e);
            throw new ServerErrorException("Failed to validate category name");
        }
    }
    
    /**
     * Check if category can be deleted
     */
    @GetMapping("/{categoryId}/can-delete")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canDeleteCategory(
            @PathVariable String categoryId,
            HttpServletRequest request) {
        
        logger.info("Checking if category {} can be deleted", categoryId);
        
        try {
            boolean canDelete = itemCategoryService.canDeleteCategory(categoryId);
            Map<String, Boolean> response = Map.of("canDelete", canDelete);
            return ResponseEntity.ok(
                responseBuilder.success("Delete validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating category deletion: ", e);
            throw new ServerErrorException("Failed to validate category deletion");
        }
    }
    
    /**
     * Check if category has children
     */
    @GetMapping("/{categoryId}/has-children")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkCategoryHasChildren(
            @PathVariable String categoryId,
            HttpServletRequest request) {
        
        logger.info("Checking if category {} has children", categoryId);
        
        try {
            boolean hasChildren = itemCategoryService.hasChildren(categoryId);
            Long childrenCount = itemCategoryService.getChildrenCount(categoryId);
            
            Map<String, Object> response = Map.of(
                "hasChildren", hasChildren,
                "childrenCount", childrenCount
            );
            
            return ResponseEntity.ok(
                responseBuilder.success("Children check completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking category children: ", e);
            throw new ServerErrorException("Failed to check category children");
        }
    }
}