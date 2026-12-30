package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.LocationService;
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
@RequestMapping("/api/v1/locations")
public class LocationController {
    
    private static final Logger logger = LoggerFactory.getLogger(LocationController.class);
    
    private final LocationService locationService;
    private final ApiResponseBuilder responseBuilder;
    
    public LocationController(LocationService locationService, 
                             ApiResponseBuilder responseBuilder) {
        this.locationService = locationService;
        this.responseBuilder = responseBuilder;
    }
    
    // === CRUD Operations ===
    
    /**
     * Create new location
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'LocationManager', 'ProjectManager')")
    public ResponseEntity<ApiResponse<LocationDTO>> createLocation(
            @Valid @RequestBody CreateLocationRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new location: {}", request.getLocationName());
        
        try {
            LocationDTO createdLocation = locationService.createLocation(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Location created successfully", createdLocation)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate location: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating location: ", e);
            throw new ServerErrorException("Failed to create location");
        }
    }
    
    /**
     * Get location by ID
     */
    @GetMapping("/{locationId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<LocationDTO>> getLocationById(
            @PathVariable String locationId,
            HttpServletRequest request) {
        
        logger.info("Fetching location with ID: {}", locationId);
        
        try {
            LocationDTO location = locationService.getLocationById(locationId);
            return ResponseEntity.ok(
                responseBuilder.success("Location retrieved successfully", location)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Location not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching location: ", e);
            throw new ServerErrorException("Failed to fetch location");
        }
    }
    
    /**
     * Update location
     */
    @PutMapping("/{locationId}")
    @PreAuthorize("hasAnyRole('Admin', 'LocationManager', 'ProjectManager')")
    public ResponseEntity<ApiResponse<LocationDTO>> updateLocation(
            @PathVariable String locationId,
            @Valid @RequestBody LocationDTO locationDTO,
            HttpServletRequest request) {
        
        logger.info("Updating location with ID: {}", locationId);
        
        try {
            LocationDTO updatedLocation = locationService.updateLocation(locationId, locationDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Location updated successfully", updatedLocation)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Location not found: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate location data: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating location: ", e);
            throw new ServerErrorException("Failed to update location");
        }
    }
    
    /**
     * Delete location
     */
    @DeleteMapping("/{locationId}")
    @PreAuthorize("hasAnyRole('Admin', 'LocationManager')")
    public ResponseEntity<ApiResponse<Void>> deleteLocation(
            @PathVariable String locationId,
            HttpServletRequest request) {
        
        logger.info("Deleting location with ID: {}", locationId);
        
        try {
            locationService.deleteLocation(locationId);
            return ResponseEntity.ok(
                responseBuilder.success("Location deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Location not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete location: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting location: ", e);
            throw new ServerErrorException("Failed to delete location");
        }
    }
    
    // === Search and Listing Operations ===
    
    /**
     * Search locations with filters
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<LocationDTO>>> searchLocations(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String locationType,
            @RequestParam(required = false) String locationStatus,
            @RequestParam(required = false) String parentLocationId,
            @RequestParam(required = false) String projectNodeId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String pinCode,
            @RequestParam(required = false) String securityLevel,
            @RequestParam(required = false) Boolean isInventoryLocation,
            @RequestParam(required = false) Boolean isReceivingLocation,
            @RequestParam(required = false) Boolean isIssuingLocation,
            @RequestParam(defaultValue = "false") Boolean includeInactive,
            @PageableDefault(size = 20, sort = "locationName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching locations with term: '{}' and filters", searchTerm);
        
        try {
            LocationSearchRequest searchRequest = new LocationSearchRequest();
            searchRequest.setLocationType(locationType);
            searchRequest.setLocationStatus(locationStatus);
            searchRequest.setParentLocationId(parentLocationId);
            searchRequest.setTreeNodeId(projectNodeId);
            searchRequest.setCity(city);
            searchRequest.setState(state);
            searchRequest.setPinCode(pinCode);
            searchRequest.setSecurityLevel(securityLevel);
            searchRequest.setIsInventoryLocation(isInventoryLocation);
            searchRequest.setIsReceivingLocation(isReceivingLocation);
            searchRequest.setIsIssuingLocation(isIssuingLocation);
            searchRequest.setIncludeInactive(includeInactive);
            
            Page<LocationDTO> locations = locationService.searchLocations(searchTerm, searchRequest, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching locations: ", e);
            throw new ServerErrorException("Failed to search locations");
        }
    }
    
    /**
     * Get all locations
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<LocationDTO>>> getAllLocations(
            @PageableDefault(size = 20, sort = "locationName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all locations");
        
        try {
            Page<LocationDTO> locations = locationService.getAllLocations(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching locations: ", e);
            throw new ServerErrorException("Failed to fetch locations");
        }
    }
    
    // === Type-based Operations ===
    
    /**
     * Get locations by type
     */
    @GetMapping("/type/{locationType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getLocationsByType(
            @PathVariable String locationType,
            HttpServletRequest request) {
        
        logger.info("Fetching locations by type: {}", locationType);
        
        try {
            List<LocationDTO> locations = locationService.getLocationsByType(locationType);
            return ResponseEntity.ok(
                responseBuilder.success("Locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching locations by type: ", e);
            throw new ServerErrorException("Failed to fetch locations by type");
        }
    }
    
    /**
     * Get locations by status
     */
    @GetMapping("/status/{locationStatus}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getLocationsByStatus(
            @PathVariable String locationStatus,
            HttpServletRequest request) {
        
        logger.info("Fetching locations by status: {}", locationStatus);
        
        try {
            List<LocationDTO> locations = locationService.getLocationsByStatus(locationStatus);
            return ResponseEntity.ok(
                responseBuilder.success("Locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching locations by status: ", e);
            throw new ServerErrorException("Failed to fetch locations by status");
        }
    }
    
    /**
     * Get locations by city
     */
    @GetMapping("/city/{city}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getLocationsByCity(
            @PathVariable String city,
            HttpServletRequest request) {
        
        logger.info("Fetching locations by city: {}", city);
        
        try {
            List<LocationDTO> locations = locationService.getLocationsByCity(city);
            return ResponseEntity.ok(
                responseBuilder.success("Locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching locations by city: ", e);
            throw new ServerErrorException("Failed to fetch locations by city");
        }
    }
    
    /**
     * Get locations by state
     */
    @GetMapping("/state/{state}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getLocationsByState(
            @PathVariable String state,
            HttpServletRequest request) {
        
        logger.info("Fetching locations by state: {}", state);
        
        try {
            List<LocationDTO> locations = locationService.getLocationsByState(state);
            return ResponseEntity.ok(
                responseBuilder.success("Locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching locations by state: ", e);
            throw new ServerErrorException("Failed to fetch locations by state");
        }
    }
    
    /**
     * Get locations by pin code
     */
    @GetMapping("/pincode/{pinCode}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getLocationsByPinCode(
            @PathVariable String pinCode,
            HttpServletRequest request) {
        
        logger.info("Fetching locations by pin code: {}", pinCode);
        
        try {
            List<LocationDTO> locations = locationService.getLocationsByPinCode(pinCode);
            return ResponseEntity.ok(
                responseBuilder.success("Locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching locations by pin code: ", e);
            throw new ServerErrorException("Failed to fetch locations by pin code");
        }
    }
    
    // === Operational Capabilities ===
    
    /**
     * Get inventory locations
     */
    @GetMapping("/capabilities/inventory")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getInventoryLocations(
            HttpServletRequest request) {
        
        logger.info("Fetching inventory locations");
        
        try {
            List<LocationDTO> locations = locationService.getInventoryLocations();
            return ResponseEntity.ok(
                responseBuilder.success("Inventory locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching inventory locations: ", e);
            throw new ServerErrorException("Failed to fetch inventory locations");
        }
    }
    
    /**
     * Get receiving locations
     */
    @GetMapping("/capabilities/receiving")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getReceivingLocations(
            HttpServletRequest request) {
        
        logger.info("Fetching receiving locations");
        
        try {
            List<LocationDTO> locations = locationService.getReceivingLocations();
            return ResponseEntity.ok(
                responseBuilder.success("Receiving locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching receiving locations: ", e);
            throw new ServerErrorException("Failed to fetch receiving locations");
        }
    }
    
    /**
     * Get issuing locations
     */
    @GetMapping("/capabilities/issuing")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getIssuingLocations(
            HttpServletRequest request) {
        
        logger.info("Fetching issuing locations");
        
        try {
            List<LocationDTO> locations = locationService.getIssuingLocations();
            return ResponseEntity.ok(
                responseBuilder.success("Issuing locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching issuing locations: ", e);
            throw new ServerErrorException("Failed to fetch issuing locations");
        }
    }
    
    // === Hierarchy Operations ===
    
    /**
     * Get root locations (locations without parent)
     */
    @GetMapping("/hierarchy/roots")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getRootLocations(
            HttpServletRequest request) {
        
        logger.info("Fetching root locations");
        
        try {
            List<LocationDTO> locations = locationService.getRootLocations();
            return ResponseEntity.ok(
                responseBuilder.success("Root locations retrieved successfully", locations)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching root locations: ", e);
            throw new ServerErrorException("Failed to fetch root locations");
        }
    }
    
    /**
     * Get children of a location
     */
    @GetMapping("/{locationId}/children")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<LocationDTO>>> getLocationChildren(
            @PathVariable String locationId,
            HttpServletRequest request) {
        
        logger.info("Fetching children for location: {}", locationId);
        
        try {
            List<LocationDTO> children = locationService.getLocationChildren(locationId);
            return ResponseEntity.ok(
                responseBuilder.success("Location children retrieved successfully", children)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching location children: ", e);
            throw new ServerErrorException("Failed to fetch location children");
        }
    }
    
    // === Statistics and Reporting ===
    
    /**
     * Get location statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('Admin', 'LocationManager', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLocationStatistics(
            HttpServletRequest request) {
        
        logger.info("Fetching location statistics");
        
        try {
            Map<String, Object> statistics = locationService.getLocationStatistics();
            return ResponseEntity.ok(
                responseBuilder.success("Location statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching location statistics: ", e);
            throw new ServerErrorException("Failed to fetch location statistics");
        }
    }
    
    /**
     * Get location count by type
     */
    @GetMapping("/statistics/count-by-type")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getLocationCountByType(
            HttpServletRequest request) {
        
        logger.info("Fetching location count by type");
        
        try {
            Map<String, Long> counts = locationService.getLocationCountByType();
            return ResponseEntity.ok(
                responseBuilder.success("Location count by type retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching location count by type: ", e);
            throw new ServerErrorException("Failed to fetch location count by type");
        }
    }
    
    /**
     * Get location count by status
     */
    @GetMapping("/statistics/count-by-status")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getLocationCountByStatus(
            HttpServletRequest request) {
        
        logger.info("Fetching location count by status");
        
        try {
            Map<String, Long> counts = locationService.getLocationCountByStatus();
            return ResponseEntity.ok(
                responseBuilder.success("Location count by status retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching location count by status: ", e);
            throw new ServerErrorException("Failed to fetch location count by status");
        }
    }
}