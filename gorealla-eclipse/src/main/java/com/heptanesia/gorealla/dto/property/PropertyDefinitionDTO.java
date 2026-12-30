package com.heptanesia.gorealla.dto.property;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PropertyDefinitionDTO extends BaseDTO {
    private String nodeTypeId;
    private String nodeTypeName;
    
    @NotBlank(message = "Property name is required")
    @Size(max = 100, message = "Property name must not exceed 100 characters")
    private String propertyName;
    
    @Size(max = 150, message = "Property display name must not exceed 150 characters")
    private String propertyDisplayName;
    
    @NotBlank(message = "Property type is required")
    @Pattern(regexp = "Text|Number|Date|Boolean|Dropdown|Currency|Email|Phone", 
             message = "Invalid property type")
    private String propertyType;
    
    private Boolean isRequired;
    private Boolean isSearchable;
    private Boolean isSystemProperty;
    private String defaultValue;
    private Map<String, Object> validationRules;
    private Integer displayOrder;
    private String propertyGroup;
    private String helpText;
    private String propertyUnit;
    
    // Getters and Setters
    public String getNodeTypeId() {
        return nodeTypeId;
    }
    
    public void setNodeTypeId(String nodeTypeId) {
        this.nodeTypeId = nodeTypeId;
    }
    
    public String getNodeTypeName() {
        return nodeTypeName;
    }
    
    public void setNodeTypeName(String nodeTypeName) {
        this.nodeTypeName = nodeTypeName;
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
    
    public Boolean getIsRequired() {
        return isRequired;
    }
    
    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }
    
    public Boolean getIsSearchable() {
        return isSearchable;
    }
    
    public void setIsSearchable(Boolean isSearchable) {
        this.isSearchable = isSearchable;
    }
    
    public Boolean getIsSystemProperty() {
        return isSystemProperty;
    }
    
    public void setIsSystemProperty(Boolean isSystemProperty) {
        this.isSystemProperty = isSystemProperty;
    }
    
    public String getDefaultValue() {
        return defaultValue;
    }
    
    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }
    
    public Map<String, Object> getValidationRules() {
        return validationRules;
    }
    
    public void setValidationRules(Map<String, Object> validationRules) {
        this.validationRules = validationRules;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public String getPropertyGroup() {
        return propertyGroup;
    }
    
    public void setPropertyGroup(String propertyGroup) {
        this.propertyGroup = propertyGroup;
    }
    
    public String getHelpText() {
        return helpText;
    }
    
    public void setHelpText(String helpText) {
        this.helpText = helpText;
    }
    
    public String getPropertyUnit() {
        return propertyUnit;
    }
    
    public void setPropertyUnit(String propertyUnit) {
        this.propertyUnit = propertyUnit;
    }
}