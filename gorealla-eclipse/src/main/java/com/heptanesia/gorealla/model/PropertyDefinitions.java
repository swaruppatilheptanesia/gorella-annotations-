package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "PropertyDefinitions", indexes = {
    @Index(name = "idx_property_type", columnList = "PropertyType,IsSearchable"),
    @Index(name = "idx_system_properties", columnList = "IsSystemProperty,DisplayOrder"),
    @Index(name = "idx_property_group", columnList = "PropertyGroup,DisplayOrder")
})
public class PropertyDefinitions extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeTypeId")
    private NodeTypes nodeType;
    
    @Column(name = "PropertyName", length = 100, nullable = false)
    private String propertyName;
    
    @Column(name = "PropertyDisplayName", length = 150)
    private String propertyDisplayName;
    
    @Column(name = "PropertyType", length = 20, nullable = false)
    private String propertyType;
    
    @Column(name = "IsRequired")
    private Boolean isRequired = false;
    
    @Column(name = "IsSearchable")
    private Boolean isSearchable = true;
    
    @Column(name = "IsSystemProperty")
    private Boolean isSystemProperty = false;
    
    @Column(name = "DefaultValue", columnDefinition = "TEXT")
    private String defaultValue;
    
    @Column(name = "ValidationRules", columnDefinition = "JSON")
    private String validationRules;
    
    @Column(name = "DisplayOrder")
    private Integer displayOrder = 0;
    
    @Column(name = "PropertyGroup", length = 50)
    private String propertyGroup;
    
    @Column(name = "HelpText", columnDefinition = "TEXT")
    private String helpText;
    
    @Column(name = "PropertyUnit", length = 20)
    private String propertyUnit;
    
    // Constructors
    public PropertyDefinitions() {
        super();
    }
    
    // Getters and Setters
    public NodeTypes getNodeType() {
        return nodeType;
    }
    
    public void setNodeType(NodeTypes nodeType) {
        this.nodeType = nodeType;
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
    
    public String getValidationRules() {
        return validationRules;
    }
    
    public void setValidationRules(String validationRules) {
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