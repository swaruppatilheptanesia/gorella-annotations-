package com.heptanesia.gorealla.dto.property;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodePropertyDTO extends BaseDTO {
    private String nodeId;
    private String propertyDefinitionId;
    private String propertyName;
    private String propertyDisplayName;
    private String propertyType;
    private Object value; // Can be string, number, date, boolean
    private LocalDateTime lastValidatedDate;
    private String validationStatus;
    private List<String> validationErrors;
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getPropertyDefinitionId() {
        return propertyDefinitionId;
    }
    
    public void setPropertyDefinitionId(String propertyDefinitionId) {
        this.propertyDefinitionId = propertyDefinitionId;
    }
    
    public String getPropertyName() {
        return propertyName;
    }
    
    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }
    
    public String getPropertyDisplayName() {
        return propertyDisplayName;
    }
    
    public void setPropertyDisplayName(String propertyDisplayName) {
        this.propertyDisplayName = propertyDisplayName;
    }
    
    public String getPropertyType() {
        return propertyType;
    }
    
    public void setPropertyType(String propertyType) {
        this.propertyType = propertyType;
    }
    
    public Object getValue() {
        return value;
    }
    
    public void setValue(Object value) {
        this.value = value;
    }
    
    public LocalDateTime getLastValidatedDate() {
        return lastValidatedDate;
    }
    
    public void setLastValidatedDate(LocalDateTime lastValidatedDate) {
        this.lastValidatedDate = lastValidatedDate;
    }
    
    public String getValidationStatus() {
        return validationStatus;
    }
    
    public void setValidationStatus(String validationStatus) {
        this.validationStatus = validationStatus;
    }
    
    public List<String> getValidationErrors() {
        return validationErrors;
    }
    
    public void setValidationErrors(List<String> validationErrors) {
        this.validationErrors = validationErrors;
    }
}