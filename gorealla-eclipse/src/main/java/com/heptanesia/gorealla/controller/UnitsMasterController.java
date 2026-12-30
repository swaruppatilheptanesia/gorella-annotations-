package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.dto.project.BulkOperationResult;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.UnitsMasterService;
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
@RequestMapping("/api/v1/units")
public class UnitsMasterController {
    
    private static final Logger logger = LoggerFactory.getLogger(UnitsMasterController.class);
    
    private final UnitsMasterService unitsMasterService;
    private final ApiResponseBuilder responseBuilder;
    
    public UnitsMasterController(UnitsMasterService unitsMasterService, 
                                ApiResponseBuilder responseBuilder) {
        this.unitsMasterService = unitsMasterService;
        this.responseBuilder = responseBuilder;
    }
    
    // === CRUD Operations ===
    
    /**
     * Create new unit
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'SystemAdmin')")
    public ResponseEntity<ApiResponse<UnitsMasterDTO>> createUnit(
            @Valid @RequestBody CreateUnitsMasterRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new unit: {}", request.getUnitName());
        
        try {
            UnitsMasterDTO createdUnit = unitsMasterService.createUnit(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Unit created successfully", createdUnit)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate unit: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating unit: ", e);
            throw new ServerErrorException("Failed to create unit");
        }
    }
    
    /**
     * Get unit by ID
     */
    @GetMapping("/{unitId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UnitsMasterDTO>> getUnitById(
            @PathVariable String unitId,
            HttpServletRequest request) {
        
        logger.info("Fetching unit with ID: {}", unitId);
        
        try {
            UnitsMasterDTO unit = unitsMasterService.getUnitById(unitId);
            return ResponseEntity.ok(
                responseBuilder.success("Unit retrieved successfully", unit)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Unit not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching unit: ", e);
            throw new ServerErrorException("Failed to fetch unit");
        }
    }
    
    /**
     * Update unit
     */
    @PutMapping("/{unitId}")
    @PreAuthorize("hasAnyRole('Admin', 'SystemAdmin')")
    public ResponseEntity<ApiResponse<UnitsMasterDTO>> updateUnit(
            @PathVariable String unitId,
            @Valid @RequestBody UnitsMasterDTO unitDTO,
            HttpServletRequest request) {
        
        logger.info("Updating unit with ID: {}", unitId);
        
        try {
            UnitsMasterDTO updatedUnit = unitsMasterService.updateUnit(unitId, unitDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Unit updated successfully", updatedUnit)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Unit not found: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate unit data: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating unit: ", e);
            throw new ServerErrorException("Failed to update unit");
        }
    }
    
    /**
     * Delete unit
     */
    @DeleteMapping("/{unitId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deleteUnit(
            @PathVariable String unitId,
            HttpServletRequest request) {
        
        logger.info("Deleting unit with ID: {}", unitId);
        
        try {
            unitsMasterService.deleteUnit(unitId);
            return ResponseEntity.ok(
                responseBuilder.success("Unit deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Unit not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete unit: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting unit: ", e);
            throw new ServerErrorException("Failed to delete unit");
        }
    }
    
    // === Search and Filtering ===
    
    /**
     * Get all units with optional filters
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<UnitsMasterDTO>>> getAllUnits(
            @RequestParam(required = false) String unitType,
            @RequestParam(required = false) String unitCategory,
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all units with type: {}, category: {}", unitType, unitCategory);
        
        try {
            Page<UnitsMasterDTO> units;
            if (unitType != null || unitCategory != null) {
                UnitsMasterSearchRequest searchRequest = new UnitsMasterSearchRequest();
                searchRequest.setUnitType(unitType);
                searchRequest.setUnitCategory(unitCategory);
                units = unitsMasterService.searchUnits("", searchRequest, pageable);
            } else {
                units = unitsMasterService.getAllUnits(pageable);
            }
            
            return ResponseEntity.ok(
                responseBuilder.success("Units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching units: ", e);
            throw new ServerErrorException("Failed to fetch units");
        }
    }
    
    /**
     * Search units with multiple filters
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<UnitsMasterDTO>>> searchUnits(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String unitType,
            @RequestParam(required = false) String unitCategory,
            @RequestParam(required = false) String baseUnitId,
            @RequestParam(required = false) Boolean isSystemUnit,
            @RequestParam(required = false) Boolean isBaseUnit,
            @RequestParam(required = false) BigDecimal minConversionFactor,
            @RequestParam(required = false) BigDecimal maxConversionFactor,
            @RequestParam(defaultValue = "false") Boolean includeInactive,
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching units with term: '{}' and filters", searchTerm);
        
        try {
            UnitsMasterSearchRequest searchRequest = new UnitsMasterSearchRequest();
            searchRequest.setUnitType(unitType);
            searchRequest.setUnitCategory(unitCategory);
            searchRequest.setBaseUnitId(baseUnitId);
            searchRequest.setIsSystemUnit(isSystemUnit);
            searchRequest.setIsBaseUnit(isBaseUnit);
            searchRequest.setMinConversionFactor(minConversionFactor);
            searchRequest.setMaxConversionFactor(maxConversionFactor);
            searchRequest.setIncludeInactive(includeInactive);
            
            Page<UnitsMasterDTO> units = unitsMasterService.searchUnits(searchTerm, searchRequest, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching units: ", e);
            throw new ServerErrorException("Failed to search units");
        }
    }
    
    /**
     * Get units by type
     */
    @GetMapping("/type/{unitType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getUnitsByType(
            @PathVariable String unitType,
            HttpServletRequest request) {
        
        logger.info("Fetching units for type: {}", unitType);
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getUnitsByType(unitType);
            return ResponseEntity.ok(
                responseBuilder.success("Units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching units by type: ", e);
            throw new ServerErrorException("Failed to fetch units by type");
        }
    }
    
    /**
     * Get units by category
     */
    @GetMapping("/category/{unitCategory}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getUnitsByCategory(
            @PathVariable String unitCategory,
            HttpServletRequest request) {
        
        logger.info("Fetching units for category: {}", unitCategory);
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getUnitsByCategory(unitCategory);
            return ResponseEntity.ok(
                responseBuilder.success("Units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching units by category: ", e);
            throw new ServerErrorException("Failed to fetch units by category");
        }
    }
    
    /**
     * Get units by type and category
     */
    @GetMapping("/type/{unitType}/category/{unitCategory}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getUnitsByTypeAndCategory(
            @PathVariable String unitType,
            @PathVariable String unitCategory,
            HttpServletRequest request) {
        
        logger.info("Fetching units for type: {} and category: {}", unitType, unitCategory);
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getUnitsByTypeAndCategory(unitType, unitCategory);
            return ResponseEntity.ok(
                responseBuilder.success("Units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching units by type and category: ", e);
            throw new ServerErrorException("Failed to fetch units by type and category");
        }
    }
    
    // === Base and Derived Units ===
    
    /**
     * Get base units
     */
    @GetMapping("/base-units")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getBaseUnits(
            HttpServletRequest request) {
        
        logger.info("Fetching base units");
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getBaseUnits();
            return ResponseEntity.ok(
                responseBuilder.success("Base units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching base units: ", e);
            throw new ServerErrorException("Failed to fetch base units");
        }
    }
    
    /**
     * Get derived units by base unit
     */
    @GetMapping("/base-unit/{baseUnitId}/derived")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getDerivedUnitsByBaseUnit(
            @PathVariable String baseUnitId,
            HttpServletRequest request) {
        
        logger.info("Fetching derived units for base unit: {}", baseUnitId);
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getDerivedUnitsByBaseUnit(baseUnitId);
            return ResponseEntity.ok(
                responseBuilder.success("Derived units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching derived units: ", e);
            throw new ServerErrorException("Failed to fetch derived units");
        }
    }
    
    /**
     * Get convertible units
     */
    @GetMapping("/type/{unitType}/convertible")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getConvertibleUnits(
            @PathVariable String unitType,
            @RequestParam(required = false) String excludeUnitId,
            HttpServletRequest request) {
        
        logger.info("Fetching convertible units for type: {}", unitType);
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getConvertibleUnits(unitType, excludeUnitId);
            return ResponseEntity.ok(
                responseBuilder.success("Convertible units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching convertible units: ", e);
            throw new ServerErrorException("Failed to fetch convertible units");
        }
    }
    
    // === System Units ===
    
    /**
     * Get system units
     */
    @GetMapping("/system-units")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getSystemUnits(
            HttpServletRequest request) {
        
        logger.info("Fetching system units");
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getSystemUnits();
            return ResponseEntity.ok(
                responseBuilder.success("System units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching system units: ", e);
            throw new ServerErrorException("Failed to fetch system units");
        }
    }
    
    /**
     * Get user-defined units
     */
    @GetMapping("/user-defined")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getUserDefinedUnits(
            HttpServletRequest request) {
        
        logger.info("Fetching user-defined units");
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getUserDefinedUnits();
            return ResponseEntity.ok(
                responseBuilder.success("User-defined units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user-defined units: ", e);
            throw new ServerErrorException("Failed to fetch user-defined units");
        }
    }
    
    /**
     * Mark unit as system unit
     */
    @PutMapping("/{unitId}/system-unit")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> markAsSystemUnit(
            @PathVariable String unitId,
            @RequestParam Boolean isSystemUnit,
            HttpServletRequest request) {
        
        logger.info("Marking unit {} as system unit: {}", unitId, isSystemUnit);
        
        try {
            unitsMasterService.markAsSystemUnit(unitId, isSystemUnit);
            return ResponseEntity.ok(
                responseBuilder.success("Unit system flag updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Unit not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating system unit flag: ", e);
            throw new ServerErrorException("Failed to update system unit flag");
        }
    }
    
    // === Conversion Utilities ===
    
    /**
     * Convert value between units
     */
    @PostMapping("/convert")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UnitConversionResponse>> convertValue(
            @Valid @RequestBody UnitConversionRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Converting {} from {} to {}", request.getValue(), request.getFromUnitId(), request.getToUnitId());
        
        try {
            UnitConversionResponse response = unitsMasterService.convertValue(request);
            return ResponseEntity.ok(
                responseBuilder.success("Conversion completed successfully", response)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (BusinessException e) {
            logger.error("Conversion error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error performing conversion: ", e);
            throw new ServerErrorException("Failed to perform conversion");
        }
    }
    
    /**
     * Get conversion factor between units
     */
    @GetMapping("/conversion-factor")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, BigDecimal>>> getConversionFactor(
            @RequestParam String fromUnitId,
            @RequestParam String toUnitId,
            HttpServletRequest request) {
        
        logger.info("Getting conversion factor from {} to {}", fromUnitId, toUnitId);
        
        try {
            BigDecimal factor = unitsMasterService.getConversionFactor(fromUnitId, toUnitId);
            Map<String, BigDecimal> response = Map.of("conversionFactor", factor);
            return ResponseEntity.ok(
                responseBuilder.success("Conversion factor retrieved successfully", response)
                    .withPath(request.getRequestURI())
            );
        } catch (BusinessException e) {
            logger.error("Conversion factor error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error getting conversion factor: ", e);
            throw new ServerErrorException("Failed to get conversion factor");
        }
    }
    
    /**
     * Check if units are convertible
     */
    @GetMapping("/convertible")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> areUnitsConvertible(
            @RequestParam String fromUnitId,
            @RequestParam String toUnitId,
            HttpServletRequest request) {
        
        logger.info("Checking if units are convertible: {} to {}", fromUnitId, toUnitId);
        
        try {
            boolean convertible = unitsMasterService.areUnitsConvertible(fromUnitId, toUnitId);
            Map<String, Boolean> response = Map.of("areConvertible", convertible);
            return ResponseEntity.ok(
                responseBuilder.success("Convertibility check completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking convertibility: ", e);
            throw new ServerErrorException("Failed to check convertibility");
        }
    }
    
    // === Display Order Management ===
    
    /**
     * Update display order
     */
    @PutMapping("/{unitId}/display-order")
    @PreAuthorize("hasAnyRole('Admin', 'SystemAdmin')")
    public ResponseEntity<ApiResponse<Void>> updateDisplayOrder(
            @PathVariable String unitId,
            @RequestParam Integer displayOrder,
            HttpServletRequest request) {
        
        logger.info("Updating display order for unit {} to {}", unitId, displayOrder);
        
        try {
            unitsMasterService.updateDisplayOrder(unitId, displayOrder);
            return ResponseEntity.ok(
                responseBuilder.success("Display order updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Unit not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating display order: ", e);
            throw new ServerErrorException("Failed to update display order");
        }
    }
    
    /**
     * Reorder units in type
     */
    @PutMapping("/type/{unitType}/reorder")
    @PreAuthorize("hasAnyRole('Admin', 'SystemAdmin')")
    public ResponseEntity<ApiResponse<Void>> reorderUnitsInType(
            @PathVariable String unitType,
            @RequestBody List<String> orderedUnitIds,
            HttpServletRequest request) {
        
        logger.info("Reordering {} units in type: {}", orderedUnitIds.size(), unitType);
        
        try {
            unitsMasterService.reorderUnitsInType(unitType, orderedUnitIds);
            return ResponseEntity.ok(
                responseBuilder.success("Units reordered successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error reordering units: ", e);
            throw new ServerErrorException("Failed to reorder units");
        }
    }
    
    /**
     * Get next display order for type
     */
    @GetMapping("/type/{unitType}/next-display-order")
    @PreAuthorize("hasAnyRole('Admin', 'SystemAdmin')")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getNextDisplayOrder(
            @PathVariable String unitType,
            HttpServletRequest request) {
        
        logger.info("Getting next display order for type: {}", unitType);
        
        try {
            Integer nextOrder = unitsMasterService.getNextDisplayOrder(unitType);
            Map<String, Integer> response = Map.of("nextDisplayOrder", nextOrder);
            return ResponseEntity.ok(
                responseBuilder.success("Next display order retrieved successfully", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error getting next display order: ", e);
            throw new ServerErrorException("Failed to get next display order");
        }
    }
    
    /**
     * Optimize display orders for type
     */
    @PostMapping("/type/{unitType}/optimize-order")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> optimizeDisplayOrders(
            @PathVariable String unitType,
            HttpServletRequest request) {
        
        logger.info("Optimizing display orders for type: {}", unitType);
        
        try {
            unitsMasterService.optimizeDisplayOrders(unitType);
            return ResponseEntity.ok(
                responseBuilder.success("Display orders optimized successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error optimizing display orders: ", e);
            throw new ServerErrorException("Failed to optimize display orders");
        }
    }
    
    // === Bulk Operations ===
    
    /**
     * Bulk create units
     */
    @PostMapping("/bulk")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<BulkOperationResult<UnitsMasterDTO>>> bulkCreateUnits(
            @Valid @RequestBody BulkUnitCreateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk creating {} units", request.getUnits().size());
        
        try {
            BulkOperationResult<UnitsMasterDTO> result = unitsMasterService.bulkCreateUnits(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.CREATED : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All units created successfully" : 
                "Bulk create completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk create operation: ", e);
            throw new ServerErrorException("Failed to create units in bulk");
        }
    }
    
    /**
     * Bulk update display order
     */
    @PutMapping("/bulk/display-order")
    @PreAuthorize("hasAnyRole('Admin', 'SystemAdmin')")
    public ResponseEntity<ApiResponse<BulkOperationResult<UnitsMasterDTO>>> bulkUpdateDisplayOrder(
            @Valid @RequestBody BulkUnitDisplayOrderUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating display order for {} units", request.getUnits().size());
        
        try {
            BulkOperationResult<UnitsMasterDTO> result = unitsMasterService.bulkUpdateDisplayOrder(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All display orders updated successfully" : 
                "Bulk display order update completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk display order update: ", e);
            throw new ServerErrorException("Failed to update display orders in bulk");
        }
    }
    
    /**
     * Bulk update conversion properties
     */
    @PutMapping("/bulk/conversion-properties")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<BulkOperationResult<UnitsMasterDTO>>> bulkUpdateConversionProperties(
            @Valid @RequestBody BulkUnitConversionUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk updating conversion properties for {} units", request.getUnitIds().size());
        
        try {
            BulkOperationResult<UnitsMasterDTO> result = unitsMasterService.bulkUpdateConversionProperties(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All conversion properties updated successfully" : 
                "Bulk conversion properties update completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk conversion properties update: ", e);
            throw new ServerErrorException("Failed to update conversion properties in bulk");
        }
    }
    
    /**
     * Bulk delete units
     */
    @DeleteMapping("/bulk")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<BulkOperationResult<String>>> bulkDeleteUnits(
            @Valid @RequestBody BulkUnitDeleteRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Bulk deleting {} units, force: {}", request.getUnitIds().size(), request.getForce());
        
        try {
            BulkOperationResult<String> result = unitsMasterService.bulkDeleteUnits(request);
            
            HttpStatus status = result.getSuccess() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
            String message = result.getSuccess() ? 
                "All units deleted successfully" : 
                "Bulk delete completed with some errors";
            
            return ResponseEntity.status(status).body(
                responseBuilder.success(message, result)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error in bulk delete operation: ", e);
            throw new ServerErrorException("Failed to delete units in bulk");
        }
    }
    
    // === Metadata and Properties ===
    
    /**
     * Get all unit types
     */
    @GetMapping("/types")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getAllUnitTypes(
            HttpServletRequest request) {
        
        logger.info("Fetching all unit types");
        
        try {
            List<String> unitTypes = unitsMasterService.getAllUnitTypes();
            return ResponseEntity.ok(
                responseBuilder.success("Unit types retrieved successfully", unitTypes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching unit types: ", e);
            throw new ServerErrorException("Failed to fetch unit types");
        }
    }
    
    /**
     * Get all unit categories
     */
    @GetMapping("/categories")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getAllUnitCategories(
            HttpServletRequest request) {
        
        logger.info("Fetching all unit categories");
        
        try {
            List<String> categories = unitsMasterService.getAllUnitCategories();
            return ResponseEntity.ok(
                responseBuilder.success("Unit categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching unit categories: ", e);
            throw new ServerErrorException("Failed to fetch unit categories");
        }
    }
    
    /**
     * Get all unit symbols
     */
    @GetMapping("/symbols")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getAllUnitSymbols(
            HttpServletRequest request) {
        
        logger.info("Fetching all unit symbols");
        
        try {
            List<String> symbols = unitsMasterService.getAllUnitSymbols();
            return ResponseEntity.ok(
                responseBuilder.success("Unit symbols retrieved successfully", symbols)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching unit symbols: ", e);
            throw new ServerErrorException("Failed to fetch unit symbols");
        }
    }
    
    /**
     * Get units grouped by type
     */
    @GetMapping("/grouped-by-type")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, List<UnitsMasterDTO>>>> getUnitsByTypeGrouped(
            HttpServletRequest request) {
        
        logger.info("Fetching units grouped by type");
        
        try {
            Map<String, List<UnitsMasterDTO>> groupedUnits = unitsMasterService.getUnitsByTypeGrouped();
            return ResponseEntity.ok(
                responseBuilder.success("Grouped units retrieved successfully", groupedUnits)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching grouped units: ", e);
            throw new ServerErrorException("Failed to fetch grouped units");
        }
    }
    
    // === Analytics and Reporting ===
    
    /**
     * Get unit statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUnitStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching unit statistics");
        
        try {
            Map<String, Object> statistics = unitsMasterService.getUnitStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Unit statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching unit statistics: ", e);
            throw new ServerErrorException("Failed to fetch unit statistics");
        }
    }
    
    /**
     * Get unit statistics by type
     */
    @GetMapping("/analytics/type")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUnitStatisticsByType(
            HttpServletRequest request) {
        
        logger.info("Fetching unit statistics by type");
        
        try {
            Map<String, Object> statistics = unitsMasterService.getUnitStatisticsByType();
            return ResponseEntity.ok(
                responseBuilder.success("Type statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching type statistics: ", e);
            throw new ServerErrorException("Failed to fetch type statistics");
        }
    }
    
    /**
     * Get unit statistics by category
     */
    @GetMapping("/analytics/category")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUnitStatisticsByCategory(
            HttpServletRequest request) {
        
        logger.info("Fetching unit statistics by category");
        
        try {
            Map<String, Object> statistics = unitsMasterService.getUnitStatisticsByCategory();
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
     * Get conversion factor statistics
     */
    @GetMapping("/analytics/conversion-factors")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConversionFactorStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching conversion factor statistics");
        
        try {
            Map<String, Object> statistics = unitsMasterService.getConversionFactorStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Conversion factor statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching conversion factor statistics: ", e);
            throw new ServerErrorException("Failed to fetch conversion factor statistics");
        }
    }
    
    // === Data Quality and Maintenance ===
    
    /**
     * Get units with missing information
     */
    @GetMapping("/missing-info")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getUnitsWithMissingInformation(
            HttpServletRequest request) {
        
        logger.info("Fetching units with missing information");
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getUnitsWithMissingInformation();
            return ResponseEntity.ok(
                responseBuilder.success("Units with missing information retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching units with missing information: ", e);
            throw new ServerErrorException("Failed to fetch units with missing information");
        }
    }
    
    /**
     * Get units with complex conversions
     */
    @GetMapping("/complex-conversions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getUnitsWithComplexConversions(
            HttpServletRequest request) {
        
        logger.info("Fetching units with complex conversions");
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getUnitsWithComplexConversions();
            return ResponseEntity.ok(
                responseBuilder.success("Units with complex conversions retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching units with complex conversions: ", e);
            throw new ServerErrorException("Failed to fetch units with complex conversions");
        }
    }
    
    /**
     * Get recently added units
     */
    @GetMapping("/recent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getRecentlyAddedUnits(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching {} recently added units", limit);
        
        try {
            List<UnitsMasterDTO> units = unitsMasterService.getRecentlyAddedUnits(limit);
            return ResponseEntity.ok(
                responseBuilder.success("Recently added units retrieved successfully", units)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recently added units: ", e);
            throw new ServerErrorException("Failed to fetch recently added units");
        }
    }
    
    // === Hierarchy Management ===
    
    /**
     * Get unit hierarchy for type
     */
    @GetMapping("/type/{unitType}/hierarchy")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUnitHierarchy(
            @PathVariable String unitType,
            HttpServletRequest request) {
        
        logger.info("Fetching unit hierarchy for type: {}", unitType);
        
        try {
            Map<String, Object> hierarchy = unitsMasterService.getUnitHierarchy(unitType);
            return ResponseEntity.ok(
                responseBuilder.success("Unit hierarchy retrieved successfully", hierarchy)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching unit hierarchy: ", e);
            throw new ServerErrorException("Failed to fetch unit hierarchy");
        }
    }
    
    /**
     * Get unit path (from base to unit)
     */
    @GetMapping("/{unitId}/path")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> getUnitPath(
            @PathVariable String unitId,
            HttpServletRequest request) {
        
        logger.info("Fetching unit path for unit: {}", unitId);
        
        try {
            List<UnitsMasterDTO> path = unitsMasterService.getUnitPath(unitId);
            return ResponseEntity.ok(
                responseBuilder.success("Unit path retrieved successfully", path)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Unit not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching unit path: ", e);
            throw new ServerErrorException("Failed to fetch unit path");
        }
    }
    
    /**
     * Validate unit hierarchy
     */
    @PostMapping("/type/{unitType}/validate-hierarchy")
    @PreAuthorize("hasAnyRole('Admin', 'SystemAdmin')")
    public ResponseEntity<ApiResponse<Void>> validateUnitHierarchy(
            @PathVariable String unitType,
            HttpServletRequest request) {
        
        logger.info("Validating unit hierarchy for type: {}", unitType);
        
        try {
            unitsMasterService.validateUnitHierarchy(unitType);
            return ResponseEntity.ok(
                responseBuilder.success("Unit hierarchy validation completed")
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating unit hierarchy: ", e);
            throw new ServerErrorException("Failed to validate unit hierarchy");
        }
    }
    
    // === Validation ===
    
    /**
     * Check unit code uniqueness
     */
    @GetMapping("/validate/unit-code/{unitCode}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkUnitCodeUniqueness(
            @PathVariable String unitCode,
            @RequestParam(required = false) String excludeId,
            HttpServletRequest request) {
        
        logger.info("Checking uniqueness for unit code: {}", unitCode);
        
        try {
            boolean isUnique = unitsMasterService.isUnitCodeUnique(unitCode, excludeId);
            Map<String, Boolean> response = Map.of("isUnique", isUnique);
            return ResponseEntity.ok(
                responseBuilder.success("Unit code validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating unit code: ", e);
            throw new ServerErrorException("Failed to validate unit code");
        }
    }
    
    /**
     * Check unit name uniqueness
     */
    @GetMapping("/validate/unit-name/{unitName}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkUnitNameUniqueness(
            @PathVariable String unitName,
            @RequestParam(required = false) String excludeId,
            HttpServletRequest request) {
        
        logger.info("Checking uniqueness for unit name: {}", unitName);
        
        try {
            boolean isUnique = unitsMasterService.isUnitNameUnique(unitName, excludeId);
            Map<String, Boolean> response = Map.of("isUnique", isUnique);
            return ResponseEntity.ok(
                responseBuilder.success("Unit name validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating unit name: ", e);
            throw new ServerErrorException("Failed to validate unit name");
        }
    }
    
    /**
     * Check if unit can be deleted
     */
    @GetMapping("/{unitId}/can-delete")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canDeleteUnit(
            @PathVariable String unitId,
            HttpServletRequest request) {
        
        logger.info("Checking if unit {} can be deleted", unitId);
        
        try {
            boolean canDelete = unitsMasterService.canDeleteUnit(unitId);
            Map<String, Boolean> response = Map.of("canDelete", canDelete);
            return ResponseEntity.ok(
                responseBuilder.success("Delete validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating unit deletion: ", e);
            throw new ServerErrorException("Failed to validate unit deletion");
        }
    }
    
    /**
     * Check for circular dependency
     */
    @GetMapping("/validate/circular-dependency")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkCircularDependency(
            @RequestParam(required = false) String unitId,
            @RequestParam String baseUnitId,
            HttpServletRequest request) {
        
        logger.info("Checking circular dependency for unit {} with base unit {}", unitId, baseUnitId);
        
        try {
            boolean hasCircular = unitsMasterService.hasCircularDependency(unitId, baseUnitId);
            Map<String, Boolean> response = Map.of("hasCircularDependency", hasCircular);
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
     * Validate unit data
     */
    @GetMapping("/{unitId}/validate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateUnitData(
            @PathVariable String unitId,
            HttpServletRequest request) {
        
        logger.info("Validating data for unit: {}", unitId);
        
        try {
            Map<String, Object> validation = unitsMasterService.validateUnitData(unitId);
            return ResponseEntity.ok(
                responseBuilder.success("Unit validation completed", validation)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Unit not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error validating unit data: ", e);
            throw new ServerErrorException("Failed to validate unit data");
        }
    }
    
    // === Export ===
    
    /**
     * Export units
     */
    @PostMapping("/export")
    @PreAuthorize("hasAnyRole('Admin', 'SystemAdmin')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exportUnits(
            @RequestBody(required = false) List<String> unitIds,
            @RequestParam(defaultValue = "EXCEL") String exportFormat,
            HttpServletRequest request) {
        
        logger.info("Exporting units in {} format", exportFormat);
        
        try {
            Map<String, Object> exportResult = unitsMasterService.exportUnits(unitIds, exportFormat);
            return ResponseEntity.ok(
                responseBuilder.success("Export initiated successfully", exportResult)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error exporting units: ", e);
            throw new ServerErrorException("Failed to export units");
        }
    }
    
    // === Advanced Features ===
    
    /**
     * Get common conversions for a unit
     */
    @GetMapping("/{unitId}/common-conversions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, BigDecimal>>> getCommonConversions(
            @PathVariable String unitId,
            HttpServletRequest request) {
        
        logger.info("Getting common conversions for unit: {}", unitId);
        
        try {
            Map<String, BigDecimal> conversions = unitsMasterService.getCommonConversions(unitId);
            return ResponseEntity.ok(
                responseBuilder.success("Common conversions retrieved successfully", conversions)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Unit not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error getting common conversions: ", e);
            throw new ServerErrorException("Failed to get common conversions");
        }
    }
    
    /**
     * Get unit suggestions for type
     */
    @GetMapping("/type/{unitType}/suggestions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UnitsMasterDTO>>> suggestUnitsForType(
            @PathVariable String unitType,
            @RequestParam(required = false, defaultValue = "") String query,
            HttpServletRequest request) {
        
        logger.info("Getting unit suggestions for type: {} with query: {}", unitType, query);
        
        try {
            List<UnitsMasterDTO> suggestions = unitsMasterService.suggestUnitsForType(unitType, query);
            return ResponseEntity.ok(
                responseBuilder.success("Unit suggestions retrieved successfully", suggestions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error getting unit suggestions: ", e);
            throw new ServerErrorException("Failed to get unit suggestions");
        }
    }
    
    // === Conversion History and Favorites ===
    
    /**
     * Get conversion history
     */
    @GetMapping("/conversion-history")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getConversionHistory(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching conversion history with limit: {}", limit);
        
        try {
            List<Map<String, Object>> history = unitsMasterService.getConversionHistory(limit);
            return ResponseEntity.ok(
                responseBuilder.success("Conversion history retrieved successfully", history)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching conversion history: ", e);
            throw new ServerErrorException("Failed to fetch conversion history");
        }
    }
    
    /**
     * Add to favorite conversions
     */
    @PostMapping("/favorite-conversions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> addToFavoriteConversions(
            @RequestParam String fromUnitId,
            @RequestParam String toUnitId,
            HttpServletRequest request) {
        
        logger.info("Adding favorite conversion: {} to {}", fromUnitId, toUnitId);
        
        try {
            unitsMasterService.addToFavoriteConversions(fromUnitId, toUnitId);
            return ResponseEntity.ok(
                responseBuilder.success("Conversion added to favorites")
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error adding to favorite conversions: ", e);
            throw new ServerErrorException("Failed to add to favorite conversions");
        }
    }
    
    /**
     * Get favorite conversions
     */
    @GetMapping("/favorite-conversions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getFavoriteConversions(
            HttpServletRequest request) {
        
        logger.info("Fetching favorite conversions");
        
        try {
            List<Map<String, Object>> favorites = unitsMasterService.getFavoriteConversions();
            return ResponseEntity.ok(
                responseBuilder.success("Favorite conversions retrieved successfully", favorites)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching favorite conversions: ", e);
            throw new ServerErrorException("Failed to fetch favorite conversions");
        }
    }
}