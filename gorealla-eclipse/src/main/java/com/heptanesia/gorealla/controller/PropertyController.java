package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.property.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.PropertyService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/properties")
public class PropertyController {
    
    private static final Logger logger = LoggerFactory.getLogger(PropertyController.class);
    
    private final PropertyService propertyService;
    private final ApiResponseBuilder responseBuilder;
    
    public PropertyController(PropertyService propertyService, 
                            ApiResponseBuilder responseBuilder) {
        this.propertyService = propertyService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== Property Definition Management =====
    
    /**
     * Create property definition
     */
    @PostMapping("/definitions")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<PropertyDefinitionDTO>> createPropertyDefinition(
            @Valid @RequestBody PropertyDefinitionDTO propertyDefinitionDTO,
            HttpServletRequest request) {
        
        logger.info("Creating property definition: {}", propertyDefinitionDTO.getPropertyName());
        
        try {
            PropertyDefinitionDTO created = propertyService.createPropertyDefinition(propertyDefinitionDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Property definition created successfully", created)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate property definition: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating property definition: ", e);
            throw new ServerErrorException("Failed to create property definition");
        }
    }
    
    /**
     * Get property definition by ID
     */
    @GetMapping("/definitions/{propertyDefId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PropertyDefinitionDTO>> getPropertyDefinitionById(
            @PathVariable String propertyDefId,
            HttpServletRequest request) {
        
        logger.info("Fetching property definition with ID: {}", propertyDefId);
        
        try {
            PropertyDefinitionDTO propertyDef = propertyService.getPropertyDefinitionById(propertyDefId);
            return ResponseEntity.ok(
                responseBuilder.success("Property definition retrieved successfully", propertyDef)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Property definition not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching property definition: ", e);
            throw new ServerErrorException("Failed to fetch property definition");
        }
    }
    
    /**
     * Update property definition
     */
    @PutMapping("/definitions/{propertyDefId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<PropertyDefinitionDTO>> updatePropertyDefinition(
            @PathVariable String propertyDefId,
            @Valid @RequestBody PropertyDefinitionDTO propertyDefinitionDTO,
            HttpServletRequest request) {
        
        logger.info("Updating property definition: {}", propertyDefId);
        
        try {
            PropertyDefinitionDTO updated = propertyService.updatePropertyDefinition(propertyDefId, propertyDefinitionDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Property definition updated successfully", updated)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Property definition not found: {}", e.getMessage());
            throw e;
        } catch (DuplicateResourceException e) {
            logger.error("Duplicate property name: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating property definition: ", e);
            throw new ServerErrorException("Failed to update property definition");
        }
    }
    
    /**
     * Delete property definition
     */
    @DeleteMapping("/definitions/{propertyDefId}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> deletePropertyDefinition(
            @PathVariable String propertyDefId,
            HttpServletRequest request) {
        
        logger.info("Deleting property definition: {}", propertyDefId);
        
        try {
            propertyService.deletePropertyDefinition(propertyDefId);
            return ResponseEntity.ok(
                responseBuilder.success("Property definition deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Property definition not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete property definition: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting property definition: ", e);
            throw new ServerErrorException("Failed to delete property definition");
        }
    }
    
    /**
     * Get global property definitions
     */
    @GetMapping("/definitions/global")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<PropertyDefinitionDTO>>> getGlobalPropertyDefinitions(
            HttpServletRequest request) {
        
        logger.info("Fetching global property definitions");
        
        try {
            List<PropertyDefinitionDTO> properties = propertyService.getGlobalPropertyDefinitions();
            return ResponseEntity.ok(
                responseBuilder.success("Global property definitions retrieved successfully", properties)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching global properties: ", e);
            throw new ServerErrorException("Failed to fetch global properties");
        }
    }
    
    /**
     * Get property definitions by node type
     */
    @GetMapping("/definitions/node-type/{nodeTypeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<PropertyDefinitionDTO>>> getPropertyDefinitionsByNodeType(
            @PathVariable String nodeTypeId,
            HttpServletRequest request) {
        
        logger.info("Fetching property definitions for node type: {}", nodeTypeId);
        
        try {
            List<PropertyDefinitionDTO> properties = propertyService.getPropertyDefinitionsByNodeType(nodeTypeId);
            return ResponseEntity.ok(
                responseBuilder.success("Property definitions retrieved successfully", properties)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching property definitions: ", e);
            throw new ServerErrorException("Failed to fetch property definitions");
        }
    }
    
    /**
     * Get all properties for a node type (including global)
     */
    @GetMapping("/node-type/{nodeTypeId}/all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<PropertyDefinitionDTO>>> getPropertiesForNodeType(
            @PathVariable String nodeTypeId,
            HttpServletRequest request) {
        
        logger.info("Fetching all properties for node type: {}", nodeTypeId);
        
        try {
            List<PropertyDefinitionDTO> properties = propertyService.getPropertiesForNodeType(nodeTypeId);
            return ResponseEntity.ok(
                responseBuilder.success("Properties retrieved successfully", properties)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching properties: ", e);
            throw new ServerErrorException("Failed to fetch properties");
        }
    }
    
    /**
     * Get grouped properties for node type
     */
    @GetMapping("/node-type/{nodeTypeId}/grouped")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<PropertyGroupDTO>>> getGroupedPropertiesForNodeType(
            @PathVariable String nodeTypeId,
            HttpServletRequest request) {
        
        logger.info("Fetching grouped properties for node type: {}", nodeTypeId);
        
        try {
            List<PropertyGroupDTO> groups = propertyService.getGroupedPropertiesForNodeType(nodeTypeId);
            return ResponseEntity.ok(
                responseBuilder.success("Grouped properties retrieved successfully", groups)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching grouped properties: ", e);
            throw new ServerErrorException("Failed to fetch grouped properties");
        }
    }
    
    // ===== Node Property Management =====
    
    /**
     * Set single node property
     */
    @PostMapping("/nodes/{nodeId}/property")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodePropertyDTO>> setNodeProperty(
            @PathVariable String nodeId,
            @RequestParam String propertyDefId,
            @RequestBody Object value,
            HttpServletRequest request) {
        
        logger.info("Setting property {} for node: {}", propertyDefId, nodeId);
        
        try {
            NodePropertyDTO nodeProperty = propertyService.setNodeProperty(nodeId, propertyDefId, value);
            return ResponseEntity.ok(
                responseBuilder.success("Node property set successfully", nodeProperty)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error setting node property: ", e);
            throw new ServerErrorException("Failed to set node property");
        }
    }
    
    /**
     * Set multiple node properties
     */
    @PostMapping("/nodes/{nodeId}/properties/bulk")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<Void>> setNodeProperties(
            @PathVariable String nodeId,
            @Valid @RequestBody BulkPropertyUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Setting {} properties for node: {}", request.getProperties().size(), nodeId);
        
        try {
            propertyService.setNodeProperties(nodeId, request);
            return ResponseEntity.ok(
                responseBuilder.success("Node properties set successfully")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error setting node properties: ", e);
            throw new ServerErrorException("Failed to set node properties");
        }
    }
    
    /**
     * Get specific node property
     */
    @GetMapping("/nodes/{nodeId}/property/{propertyDefId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodePropertyDTO>> getNodeProperty(
            @PathVariable String nodeId,
            @PathVariable String propertyDefId,
            HttpServletRequest request) {
        
        logger.info("Fetching property {} for node: {}", propertyDefId, nodeId);
        
        try {
            NodePropertyDTO property = propertyService.getNodeProperty(nodeId, propertyDefId);
            return ResponseEntity.ok(
                responseBuilder.success("Node property retrieved successfully", property)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Property not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node property: ", e);
            throw new ServerErrorException("Failed to fetch node property");
        }
    }
    
    /**
     * Get all properties for a node
     */
    @GetMapping("/nodes/{nodeId}/properties")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodePropertyDTO>>> getNodeProperties(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching all properties for node: {}", nodeId);
        
        try {
            List<NodePropertyDTO> properties = propertyService.getNodeProperties(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node properties retrieved successfully", properties)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node properties: ", e);
            throw new ServerErrorException("Failed to fetch node properties");
        }
    }
    
    /**
     * Get node properties as map
     */
    @GetMapping("/nodes/{nodeId}/properties/map")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNodePropertiesAsMap(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching properties as map for node: {}", nodeId);
        
        try {
            Map<String, Object> propertiesMap = propertyService.getNodePropertiesAsMap(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node properties map retrieved successfully", propertiesMap)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node properties map: ", e);
            throw new ServerErrorException("Failed to fetch properties map");
        }
    }
    
    /**
     * Delete node property
     */
    @DeleteMapping("/nodes/{nodeId}/property/{propertyDefId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> deleteNodeProperty(
            @PathVariable String nodeId,
            @PathVariable String propertyDefId,
            HttpServletRequest request) {
        
        logger.info("Deleting property {} from node: {}", propertyDefId, nodeId);
        
        try {
            propertyService.deleteNodeProperty(nodeId, propertyDefId);
            return ResponseEntity.ok(
                responseBuilder.success("Node property deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Property not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting node property: ", e);
            throw new ServerErrorException("Failed to delete node property");
        }
    }
    
    // ===== Property Validation =====
    
    /**
     * Validate property value
     */
    @PostMapping("/validate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> validatePropertyValue(
            @RequestParam String propertyDefId,
            @RequestBody Object value,
            HttpServletRequest request) {
        
        logger.info("Validating value for property: {}", propertyDefId);
        
        try {
            boolean isValid = propertyService.validatePropertyValue(propertyDefId, value);
            Map<String, Boolean> response = Map.of("isValid", isValid);
            return ResponseEntity.ok(
                responseBuilder.success("Validation completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Property definition not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error validating property value: ", e);
            throw new ServerErrorException("Failed to validate property value");
        }
    }
    
    /**
     * Validate all node properties
     */
    @GetMapping("/nodes/{nodeId}/validate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PropertyValidationResultDTO>> validateNodeProperties(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Validating all properties for node: {}", nodeId);
        
        try {
            Map<String, List<String>> validationErrors = propertyService.validateNodeProperties(nodeId);
            boolean hasAllRequired = propertyService.hasAllRequiredProperties(nodeId);
            
            PropertyValidationResultDTO result = new PropertyValidationResultDTO();
            result.setIsValid(validationErrors.isEmpty() && hasAllRequired);
            result.setValidationErrors(validationErrors);
            result.setHasAllRequiredProperties(hasAllRequired);
            
            return ResponseEntity.ok(
                responseBuilder.success("Node properties validated", result)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error validating node properties: ", e);
            throw new ServerErrorException("Failed to validate node properties");
        }
    }
    
    /**
     * Check if node has all required properties
     */
    @GetMapping("/nodes/{nodeId}/has-required")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> hasAllRequiredProperties(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Checking required properties for node: {}", nodeId);
        
        try {
            boolean hasAll = propertyService.hasAllRequiredProperties(nodeId);
            Map<String, Boolean> response = Map.of("hasAllRequired", hasAll);
            return ResponseEntity.ok(
                responseBuilder.success("Required properties check completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking required properties: ", e);
            throw new ServerErrorException("Failed to check required properties");
        }
    }
    
    // ===== Property Search =====
    
    /**
     * Search properties by value
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodePropertyDTO>>> searchPropertiesByValue(
            @RequestParam String propertyType,
            @RequestParam String value,
            HttpServletRequest request) {
        
        logger.info("Searching properties of type {} with value: {}", propertyType, value);
        
        try {
            List<NodePropertyDTO> properties = propertyService.searchPropertiesByValue(propertyType, value);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", properties)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching properties: ", e);
            throw new ServerErrorException("Failed to search properties");
        }
    }
    
    /**
     * Check property name uniqueness
     */
    @GetMapping("/check-name")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkPropertyNameUniqueness(
            @RequestParam String propertyName,
            @RequestParam(required = false) String nodeTypeId,
            HttpServletRequest request) {
        
        logger.info("Checking uniqueness of property name: {} for node type: {}", 
                    propertyName, nodeTypeId);
        
        try {
            boolean isUnique = propertyService.isPropertyNameUnique(propertyName, nodeTypeId);
            Map<String, Boolean> response = Map.of("isUnique", isUnique);
            return ResponseEntity.ok(
                responseBuilder.success("Property name check completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking property name: ", e);
            throw new ServerErrorException("Failed to check property name");
        }
    }
}

// Additional DTOs

class PropertyValidationResultDTO {
    private boolean isValid;
    private Map<String, List<String>> validationErrors;
    private boolean hasAllRequiredProperties;
    
    // Getters and setters
    public boolean isValid() {
        return isValid;
    }
    
    public void setIsValid(boolean isValid) {
        this.isValid = isValid;
    }
    
    public Map<String, List<String>> getValidationErrors() {
        return validationErrors;
    }
    
    public void setValidationErrors(Map<String, List<String>> validationErrors) {
        this.validationErrors = validationErrors;
    }
    
    public boolean isHasAllRequiredProperties() {
        return hasAllRequiredProperties;
    }
    
    public void setHasAllRequiredProperties(boolean hasAllRequiredProperties) {
        this.hasAllRequiredProperties = hasAllRequiredProperties;
    }
}