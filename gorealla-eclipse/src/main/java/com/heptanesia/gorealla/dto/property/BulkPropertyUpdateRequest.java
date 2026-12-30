package com.heptanesia.gorealla.dto.property;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public class BulkPropertyUpdateRequest {
    @NotBlank(message = "Node ID is required")
    private String nodeId;
    
    @NotEmpty(message = "Properties list cannot be empty")
    @Valid
    private List<PropertyValueRequest> properties;
    
    // Inner class for property values
    public static class PropertyValueRequest {
        @NotBlank(message = "Property definition ID is required")
        private String propertyDefinitionId;
        
        @NotNull(message = "Value is required")
        private Object value;
        
        // Getters and Setters
        public String getPropertyDefinitionId() {
            return propertyDefinitionId;
        }
        
        public void setPropertyDefinitionId(String propertyDefinitionId) {
            this.propertyDefinitionId = propertyDefinitionId;
        }
        
        public Object getValue() {
            return value;
        }
        
        public void setValue(Object value) {
            this.value = value;
        }
    }
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public List<PropertyValueRequest> getProperties() {
        return properties;
    }
    
    public void setProperties(List<PropertyValueRequest> properties) {
        this.properties = properties;
    }
}