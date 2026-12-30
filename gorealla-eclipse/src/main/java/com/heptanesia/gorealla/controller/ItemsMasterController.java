package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.dto.project.BulkOperationResult;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.ItemsMasterService;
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
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/items")
public class ItemsMasterController {
    
    private static final Logger logger = LoggerFactory.getLogger(ItemsMasterController.class);
    
    private final ItemsMasterService itemsMasterService;
    private final ApiResponseBuilder responseBuilder;
    
    public ItemsMasterController(ItemsMasterService itemsMasterService, 
                                ApiResponseBuilder responseBuilder) {
        this.itemsMasterService = itemsMasterService;
        this.responseBuilder = responseBuilder;
    }
    
    // === CRUD Operations ===
    
    /**
     * Create new item
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<ItemsMasterDTO>> createItem(
            @Valid @RequestBody CreateItemsMasterRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new item: {}", request.getItemName());
        
        try {
            ItemsMasterDTO createdItem = itemsMasterService.createItem(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Item created successfully", createdItem)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate item: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating item: ", e);
            throw new ServerErrorException("Failed to create item");
        }
    }
    
    /**
     * Get item by ID
     */
    @GetMapping("/{itemId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ItemsMasterDTO>> getItemById(
            @PathVariable String itemId,
            HttpServletRequest request) {
        
        logger.info("Fetching item with ID: {}", itemId);
        
        try {
            ItemsMasterDTO item = itemsMasterService.getItemById(itemId);
            return ResponseEntity.ok(
                responseBuilder.success("Item retrieved successfully", item)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching item: ", e);
            throw new ServerErrorException("Failed to fetch item");
        }
    }
    
    /**
     * Update item
     */
    @PutMapping("/{itemId}")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<ItemsMasterDTO>> updateItem(
            @PathVariable String itemId,
            @Valid @RequestBody ItemsMasterDTO itemDTO,
            HttpServletRequest request) {
        
        logger.info("Updating item with ID: {}", itemId);
        
        try {
            ItemsMasterDTO updatedItem = itemsMasterService.updateItem(itemId, itemDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Item updated successfully", updatedItem)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Item not found: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate item data: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating item: ", e);
            throw new ServerErrorException("Failed to update item");
        }
    }
    
    /**
     * Delete item
     */
    @DeleteMapping("/{itemId}")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @PathVariable String itemId,
            HttpServletRequest request) {
        
        logger.info("Deleting item with ID: {}", itemId);
        
        try {
            itemsMasterService.deleteItem(itemId);
            return ResponseEntity.ok(
                responseBuilder.success("Item deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Item not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete item: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting item: ", e);
            throw new ServerErrorException("Failed to delete item");
        }
    }
    
    // === Search and Filtering ===
    
    /**
     * Get all items with optional filters
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ItemsMasterDTO>>> getAllItems(
            @RequestParam(required = false) String itemStatus,
            @PageableDefault(size = 20, sort = "itemName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all items with status filter: {}", itemStatus);
        
        try {
            Page<ItemsMasterDTO> items;
            if (itemStatus != null) {
                ItemsMasterSearchRequest searchRequest = new ItemsMasterSearchRequest();
                searchRequest.setItemStatus(itemStatus);
                items = itemsMasterService.searchItems("", searchRequest, pageable);
            } else {
                items = itemsMasterService.getAllItems(pageable);
            }
            
            return ResponseEntity.ok(
                responseBuilder.success("Items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items: ", e);
            throw new ServerErrorException("Failed to fetch items");
        }
    }
    
    /**
     * Search items with multiple filters
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ItemsMasterDTO>>> searchItems(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String itemCategoryId,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) String itemStatus,
            @RequestParam(required = false) String isiStandard,
            @RequestParam(required = false) String bisStandard,
            @RequestParam(required = false) String hsnCode,
            @RequestParam(required = false) Boolean isTestingRequired,
            @RequestParam(required = false) Boolean isSampleRequired,
            @RequestParam(required = false) Boolean isQRTrackingRequired,
            @RequestParam(required = false) Boolean isSerialNumberRequired,
            @RequestParam(required = false) String preferredVendorId,
            @RequestParam(required = false) BigDecimal minCost,
            @RequestParam(required = false) BigDecimal maxCost,
            @RequestParam(required = false) BigDecimal minWeight,
            @RequestParam(required = false) BigDecimal maxWeight,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) BigDecimal minReorderLevel,
            @RequestParam(required = false) BigDecimal maxReorderLevel,
            @RequestParam(required = false) Boolean isSystemItem,
            @RequestParam(defaultValue = "false") Boolean includeInactive,
            @PageableDefault(size = 20, sort = "itemName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching items with term: '{}' and filters", searchTerm);
        
        try {
            ItemsMasterSearchRequest searchRequest = new ItemsMasterSearchRequest();
            searchRequest.setItemCategoryId(itemCategoryId);
            searchRequest.setMaterial(material);
            searchRequest.setGrade(grade);
            searchRequest.setItemStatus(itemStatus);
            searchRequest.setIsiStandard(isiStandard);
            searchRequest.setBisStandard(bisStandard);
            searchRequest.setHsnCode(hsnCode);
            searchRequest.setIsTestingRequired(isTestingRequired);
            searchRequest.setIsSampleRequired(isSampleRequired);
            searchRequest.setIsQRTrackingRequired(isQRTrackingRequired);
            searchRequest.setIsSerialNumberRequired(isSerialNumberRequired);
            searchRequest.setPreferredVendorId(preferredVendorId);
            searchRequest.setMinCost(minCost);
            searchRequest.setMaxCost(maxCost);
            searchRequest.setMinWeight(minWeight);
            searchRequest.setMaxWeight(maxWeight);
            searchRequest.setColor(color);
            searchRequest.setMinReorderLevel(minReorderLevel);
            searchRequest.setMaxReorderLevel(maxReorderLevel);
            searchRequest.setIsSystemItem(isSystemItem);
            searchRequest.setIncludeInactive(includeInactive);
            
            Page<ItemsMasterDTO> items = itemsMasterService.searchItems(searchTerm, searchRequest, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching items: ", e);
            throw new ServerErrorException("Failed to search items");
        }
    }
    
    /**
     * Get items by category
     */
    @GetMapping("/category/{categoryId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsByCategory(
            @PathVariable String categoryId,
            HttpServletRequest request) {
        
        logger.info("Fetching items for category: {}", categoryId);
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsByCategory(categoryId);
            return ResponseEntity.ok(
                responseBuilder.success("Items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items by category: ", e);
            throw new ServerErrorException("Failed to fetch items by category");
        }
    }
    
    /**
     * Get items by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsByStatus(
            @PathVariable String status,
            HttpServletRequest request) {
        
        logger.info("Fetching items with status: {}", status);
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsByStatus(status);
            return ResponseEntity.ok(
                responseBuilder.success("Items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items by status: ", e);
            throw new ServerErrorException("Failed to fetch items by status");
        }
    }
    
    /**
     * Get items by material and grade
     */
    @GetMapping("/material/{material}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsByMaterial(
            @PathVariable String material,
            @RequestParam(required = false) String grade,
            HttpServletRequest request) {
        
        logger.info("Fetching items by material: {} and grade: {}", material, grade);
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsByMaterialAndGrade(material, grade);
            return ResponseEntity.ok(
                responseBuilder.success("Items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items by material: ", e);
            throw new ServerErrorException("Failed to fetch items by material");
        }
    }
    
    /**
     * Get items by HSN code
     */
    @GetMapping("/hsn/{hsnCode}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsByHsnCode(
            @PathVariable String hsnCode,
            HttpServletRequest request) {
        
        logger.info("Fetching items by HSN code: {}", hsnCode);
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsByHsnCode(hsnCode);
            return ResponseEntity.ok(
                responseBuilder.success("Items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items by HSN code: ", e);
            throw new ServerErrorException("Failed to fetch items by HSN code");
        }
    }
    
    /**
     * Get items by preferred vendor
     */
    @GetMapping("/vendor/{vendorId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsByPreferredVendor(
            @PathVariable String vendorId,
            HttpServletRequest request) {
        
        logger.info("Fetching items for preferred vendor: {}", vendorId);
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsByPreferredVendor(vendorId);
            return ResponseEntity.ok(
                responseBuilder.success("Items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items by vendor: ", e);
            throw new ServerErrorException("Failed to fetch items by vendor");
        }
    }
    
    // === Testing and Quality Requirements ===
    
    /**
     * Get items requiring testing
     */
    @GetMapping("/testing/required")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsRequiringTesting(
            HttpServletRequest request) {
        
        logger.info("Fetching items requiring testing");
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsRequiringTesting();
            return ResponseEntity.ok(
                responseBuilder.success("Items requiring testing retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items requiring testing: ", e);
            throw new ServerErrorException("Failed to fetch items requiring testing");
        }
    }
    
    /**
     * Get items requiring samples
     */
    @GetMapping("/samples/required")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsRequiringSamples(
            HttpServletRequest request) {
        
        logger.info("Fetching items requiring samples");
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsRequiringSamples();
            return ResponseEntity.ok(
                responseBuilder.success("Items requiring samples retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items requiring samples: ", e);
            throw new ServerErrorException("Failed to fetch items requiring samples");
        }
    }
    
    /**
     * Get items requiring QR tracking
     */
    @GetMapping("/qr-tracking/required")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsRequiringQRTracking(
            HttpServletRequest request) {
        
        logger.info("Fetching items requiring QR tracking");
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsRequiringQRTracking();
            return ResponseEntity.ok(
                responseBuilder.success("Items requiring QR tracking retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items requiring QR tracking: ", e);
            throw new ServerErrorException("Failed to fetch items requiring QR tracking");
        }
    }
    
    /**
     * Get items requiring serial numbers
     */
    @GetMapping("/serial-numbers/required")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsRequiringSerialNumbers(
            HttpServletRequest request) {
        
        logger.info("Fetching items requiring serial numbers");
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsRequiringSerialNumbers();
            return ResponseEntity.ok(
                responseBuilder.success("Items requiring serial numbers retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items requiring serial numbers: ", e);
            throw new ServerErrorException("Failed to fetch items requiring serial numbers");
        }
    }
    
    // === Inventory Management ===
    
    /**
     * Get items requiring reorder
     */
    @GetMapping("/reorder/required")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsRequiringReorder(
            HttpServletRequest request) {
        
        logger.info("Fetching items requiring reorder");
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsRequiringReorder();
            return ResponseEntity.ok(
                responseBuilder.success("Items requiring reorder retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items requiring reorder: ", e);
            throw new ServerErrorException("Failed to fetch items requiring reorder");
        }
    }
    
    /**
     * Get items by cost range
     */
    @GetMapping("/cost-range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsByCostRange(
            @RequestParam(required = false) BigDecimal minCost,
            @RequestParam(required = false) BigDecimal maxCost,
            HttpServletRequest request) {
        
        logger.info("Fetching items by cost range: {} to {}", minCost, maxCost);
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsByCostRange(minCost, maxCost);
            return ResponseEntity.ok(
                responseBuilder.success("Items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items by cost range: ", e);
            throw new ServerErrorException("Failed to fetch items by cost range");
        }
    }
    
    /**
     * Get items with missing information
     */
    @GetMapping("/missing-info")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getItemsWithMissingInformation(
            HttpServletRequest request) {
        
        logger.info("Fetching items with missing information");
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getItemsWithMissingInformation();
            return ResponseEntity.ok(
                responseBuilder.success("Items with missing information retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching items with missing information: ", e);
            throw new ServerErrorException("Failed to fetch items with missing information");
        }
    }
    
    /**
     * Get recently added items
     */
    @GetMapping("/recent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ItemsMasterDTO>>> getRecentlyAddedItems(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching {} recently added items", limit);
        
        try {
            List<ItemsMasterDTO> items = itemsMasterService.getRecentlyAddedItems(limit);
            return ResponseEntity.ok(
                responseBuilder.success("Recently added items retrieved successfully", items)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recently added items: ", e);
            throw new ServerErrorException("Failed to fetch recently added items");
        }
    }
    
    // === Bulk Operations ===
    
    /**
     * Bulk create items
     */
    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<ItemsMasterDTO>>> bulkCreateItems(
            @Valid @RequestBody BulkItemCreateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk creating {} items", request.getItems().size());
        
        try {
            BulkOperationResult<ItemsMasterDTO> result = itemsMasterService.bulkCreateItems(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.CREATED : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All items created successfully" : 
                "Bulk create completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk create operation: ", e);
            throw new ServerErrorException("Failed to create items in bulk");
        }
    }
    
    /**
     * Bulk update item status
     */
    @PutMapping("/bulk/status")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<ItemsMasterDTO>>> bulkUpdateItemStatus(
            @Valid @RequestBody BulkItemStatusUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating status for {} items to: {}", request.getItemIds().size(), request.getNewStatus());
        
        try {
            BulkOperationResult<ItemsMasterDTO> result = itemsMasterService.bulkUpdateItemStatus(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All item statuses updated successfully" : 
                "Bulk status update completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk status update: ", e);
            throw new ServerErrorException("Failed to update item statuses in bulk");
        }
    }
    
    /**
     * Bulk update item category
     */
    @PutMapping("/bulk/category")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<ItemsMasterDTO>>> bulkUpdateItemCategory(
            @Valid @RequestBody BulkItemCategoryUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating category for {} items to: {}", request.getItemIds().size(), request.getNewCategoryId());
        
        try {
            BulkOperationResult<ItemsMasterDTO> result = itemsMasterService.bulkUpdateItemCategory(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All item categories updated successfully" : 
                "Bulk category update completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk category update: ", e);
            throw new ServerErrorException("Failed to update item categories in bulk");
        }
    }
    
    /**
     * Bulk update testing requirements
     */
    @PutMapping("/bulk/testing-requirements")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<ItemsMasterDTO>>> bulkUpdateTestingRequirements(
            @Valid @RequestBody BulkItemTestingUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating testing requirements for {} items", request.getItemIds().size());
        
        try {
            BulkOperationResult<ItemsMasterDTO> result = itemsMasterService.bulkUpdateTestingRequirements(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All testing requirements updated successfully" : 
                "Bulk testing requirements update completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk testing requirements update: ", e);
            throw new ServerErrorException("Failed to update testing requirements in bulk");
        }
    }
    
    /**
     * Bulk update inventory properties
     */
    @PutMapping("/bulk/inventory-properties")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<ItemsMasterDTO>>> bulkUpdateInventoryProperties(
            @Valid @RequestBody BulkItemInventoryUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating inventory properties for {} items", request.getItemIds().size());
        
        try {
            BulkOperationResult<ItemsMasterDTO> result = itemsMasterService.bulkUpdateInventoryProperties(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All inventory properties updated successfully" : 
                "Bulk inventory properties update completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk inventory properties update: ", e);
            throw new ServerErrorException("Failed to update inventory properties in bulk");
        }
    }
    
    /**
     * Bulk update preferred vendor
     */
    @PutMapping("/bulk/preferred-vendor")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<ItemsMasterDTO>>> bulkUpdatePreferredVendor(
            @Valid @RequestBody BulkItemVendorUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating preferred vendor for {} items to: {}", request.getItemIds().size(), request.getPreferredVendorId());
        
        try {
            BulkOperationResult<ItemsMasterDTO> result = itemsMasterService.bulkUpdatePreferredVendor(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All preferred vendors updated successfully" : 
                "Bulk preferred vendor update completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk preferred vendor update: ", e);
            throw new ServerErrorException("Failed to update preferred vendors in bulk");
        }
    }
    
    /**
     * Bulk delete items
     */
    @DeleteMapping("/bulk")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<BulkOperationResult<String>>> bulkDeleteItems(
            @Valid @RequestBody BulkItemDeleteRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk deleting {} items, force: {}", request.getItemIds().size(), request.getForce());
        
        try {
            BulkOperationResult<String> result = itemsMasterService.bulkDeleteItems(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All items deleted successfully" : 
                "Bulk delete completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk delete operation: ", e);
            throw new ServerErrorException("Failed to delete items in bulk");
        }
    }
    
    // === Advanced Features ===
    
    /**
     * Update item metadata
     */
    @PutMapping("/{itemId}/metadata")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<Void>> updateItemMetadata(
            @PathVariable String itemId,
            @RequestBody Map<String, Object> metadata,
            HttpServletRequest request) {
        
        logger.info("Updating metadata for item: {}", itemId);
        
        try {
            itemsMasterService.updateItemMetadata(itemId, metadata);
            return ResponseEntity.ok(
                responseBuilder.success("Item metadata updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating item metadata: ", e);
            throw new ServerErrorException("Failed to update item metadata");
        }
    }
    
    /**
     * Get item metadata
     */
    @GetMapping("/{itemId}/metadata")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getItemMetadata(
            @PathVariable String itemId,
            HttpServletRequest request) {
        
        logger.info("Fetching metadata for item: {}", itemId);
        
        try {
            Map<String, Object> metadata = itemsMasterService.getItemMetadata(itemId);
            return ResponseEntity.ok(
                responseBuilder.success("Item metadata retrieved successfully", metadata)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching item metadata: ", e);
            throw new ServerErrorException("Failed to fetch item metadata");
        }
    }
    
    /**
     * Update alternate units
     */
    @PutMapping("/{itemId}/alternate-units")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<Void>> updateAlternateUnits(
            @PathVariable String itemId,
            @RequestBody List<Map<String, Object>> alternateUnits,
            HttpServletRequest request) {
        
        logger.info("Updating alternate units for item: {}", itemId);
        
        try {
            itemsMasterService.updateAlternateUnits(itemId, alternateUnits);
            return ResponseEntity.ok(
                responseBuilder.success("Alternate units updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating alternate units: ", e);
            throw new ServerErrorException("Failed to update alternate units");
        }
    }
    
    /**
     * Get alternate units
     */
    @GetMapping("/{itemId}/alternate-units")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAlternateUnits(
            @PathVariable String itemId,
            HttpServletRequest request) {
        
        logger.info("Fetching alternate units for item: {}", itemId);
        
        try {
            List<Map<String, Object>> alternateUnits = itemsMasterService.getAlternateUnits(itemId);
            return ResponseEntity.ok(
                responseBuilder.success("Alternate units retrieved successfully", alternateUnits)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching alternate units: ", e);
            throw new ServerErrorException("Failed to fetch alternate units");
        }
    }
    
    // === Analytics and Reporting ===
    
    /**
     * Get item statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getItemStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching item statistics");
        
        try {
            Map<String, Object> statistics = itemsMasterService.getItemStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Item statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching item statistics: ", e);
            throw new ServerErrorException("Failed to fetch item statistics");
        }
    }
    
    /**
     * Get item statistics by category
     */
    @GetMapping("/analytics/category")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getItemStatisticsByCategory(
            HttpServletRequest request) {
        
        logger.info("Fetching item statistics by category");
        
        try {
            Map<String, Object> statistics = itemsMasterService.getItemStatisticsByCategory();
            return ResponseEntity.ok(
                responseBuilder.success("Category statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching category statistics: ", e);
            throw new ServerErrorException("Failed to fetch category statistics");
        }
    }
    
    /**
     * Get item statistics by material
     */
    @GetMapping("/analytics/material")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getItemStatisticsByMaterial(
            HttpServletRequest request) {
        
        logger.info("Fetching item statistics by material");
        
        try {
            Map<String, Object> statistics = itemsMasterService.getItemStatisticsByMaterial();
            return ResponseEntity.ok(
                responseBuilder.success("Material statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching material statistics: ", e);
            throw new ServerErrorException("Failed to fetch material statistics");
        }
    }
    
    /**
     * Get testing requirement statistics
     */
    @GetMapping("/analytics/testing-requirements")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTestingRequirementStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching testing requirement statistics");
        
        try {
            Map<String, Object> statistics = itemsMasterService.getTestingRequirementStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Testing requirement statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching testing requirement statistics: ", e);
            throw new ServerErrorException("Failed to fetch testing requirement statistics");
        }
    }
    
    /**
     * Get inventory analytics
     */
    @GetMapping("/analytics/inventory")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getInventoryAnalytics(
            HttpServletRequest request) {
        
        logger.info("Fetching inventory analytics");
        
        try {
            Map<String, Object> analytics = itemsMasterService.getInventoryAnalytics();
            return ResponseEntity.ok(
                responseBuilder.success("Inventory analytics retrieved successfully", analytics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching inventory analytics: ", e);
            throw new ServerErrorException("Failed to fetch inventory analytics");
        }
    }
    
    /**
     * Get cost analytics
     */
    @GetMapping("/analytics/cost")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCostAnalytics(
            HttpServletRequest request) {
        
        logger.info("Fetching cost analytics");
        
        try {
            Map<String, Object> analytics = itemsMasterService.getCostAnalytics();
            return ResponseEntity.ok(
                responseBuilder.success("Cost analytics retrieved successfully", analytics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching cost analytics: ", e);
            throw new ServerErrorException("Failed to fetch cost analytics");
        }
    }
    
    // === Validation ===
    
    /**
     * Check item code uniqueness
     */
    @GetMapping("/validate/item-code/{itemCode}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkItemCodeUniqueness(
            @PathVariable String itemCode,
            @RequestParam(required = false) String excludeId,
            HttpServletRequest request) {
        
        logger.info("Checking uniqueness for item code: {}", itemCode);
        
        try {
            boolean isUnique = itemsMasterService.isItemCodeUnique(itemCode, excludeId);
            Map<String, Boolean> response = Map.of("isUnique", isUnique);
            return ResponseEntity.ok(
                responseBuilder.success("Item code validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating item code: ", e);
            throw new ServerErrorException("Failed to validate item code");
        }
    }
    
    /**
     * Check if item can be deleted
     */
    @GetMapping("/{itemId}/can-delete")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canDeleteItem(
            @PathVariable String itemId,
            HttpServletRequest request) {
        
        logger.info("Checking if item {} can be deleted", itemId);
        
        try {
            boolean canDelete = itemsMasterService.canDeleteItem(itemId);
            Map<String, Boolean> response = Map.of("canDelete", canDelete);
            return ResponseEntity.ok(
                responseBuilder.success("Delete validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating item deletion: ", e);
            throw new ServerErrorException("Failed to validate item deletion");
        }
    }
    
    /**
     * Generate item code
     */
    @GetMapping("/generate-code")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager', 'ProcurementOfficer')")
    public ResponseEntity<ApiResponse<Map<String, String>>> generateItemCode(
            HttpServletRequest request) {
        
        logger.info("Generating new item code");
        
        try {
            String itemCode = itemsMasterService.generateItemCode();
            Map<String, String> response = Map.of("itemCode", itemCode);
            return ResponseEntity.ok(
                responseBuilder.success("Item code generated successfully", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating item code: ", e);
            throw new ServerErrorException("Failed to generate item code");
        }
    }
    
    // === Export and Import ===
    
    /**
     * Export items
     */
    @PostMapping("/export")
    @PreAuthorize("hasAnyRole('Admin', 'InventoryManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exportItems(
            @RequestBody(required = false) List<String> itemIds,
            @RequestParam(defaultValue = "EXCEL") String exportFormat,
            @RequestParam(defaultValue = "true") boolean includeMetadata,
            HttpServletRequest request) {
        
        logger.info("Exporting items in {} format", exportFormat);
        
        try {
            Map<String, Object> exportResult = itemsMasterService.exportItems(itemIds, exportFormat, includeMetadata);
            return ResponseEntity.ok(
                responseBuilder.success("Export initiated successfully", exportResult)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error exporting items: ", e);
            throw new ServerErrorException("Failed to export items");
        }
    }
    
    // === Utility Endpoints ===
    
    /**
     * Get all materials
     */
    @GetMapping("/materials")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getAllMaterials(
            HttpServletRequest request) {
        
        logger.info("Fetching all materials");
        
        try {
            List<String> materials = itemsMasterService.getAllMaterials();
            return ResponseEntity.ok(
                responseBuilder.success("Materials retrieved successfully", materials)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching materials: ", e);
            throw new ServerErrorException("Failed to fetch materials");
        }
    }
    
    /**
     * Get all grades
     */
    @GetMapping("/grades")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getAllGrades(
            HttpServletRequest request) {
        
        logger.info("Fetching all grades");
        
        try {
            List<String> grades = itemsMasterService.getAllGrades();
            return ResponseEntity.ok(
                responseBuilder.success("Grades retrieved successfully", grades)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching grades: ", e);
            throw new ServerErrorException("Failed to fetch grades");
        }
    }
    
    /**
     * Get all HSN codes
     */
    @GetMapping("/hsn-codes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getAllHSNCodes(
            HttpServletRequest request) {
        
        logger.info("Fetching all HSN codes");
        
        try {
            List<String> hsnCodes = itemsMasterService.getAllHSNCodes();
            return ResponseEntity.ok(
                responseBuilder.success("HSN codes retrieved successfully", hsnCodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching HSN codes: ", e);
            throw new ServerErrorException("Failed to fetch HSN codes");
        }
    }
    
    /**
     * Validate item data
     */
    @GetMapping("/{itemId}/validate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateItemData(
            @PathVariable String itemId,
            HttpServletRequest request) {
        
        logger.info("Validating data for item: {}", itemId);
        
        try {
            Map<String, Object> validation = itemsMasterService.validateItemData(itemId);
            return ResponseEntity.ok(
                responseBuilder.success("Item validation completed", validation)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Item not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error validating item data: ", e);
            throw new ServerErrorException("Failed to validate item data");
        }
    }
}