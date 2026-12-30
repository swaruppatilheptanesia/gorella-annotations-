package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "NodeTypes", indexes = {
    @Index(name = "idx_system_types", columnList = "IsSystemType,DisplayOrder")
})
public class NodeTypes extends BaseEntity {
    
    @Column(name = "TypeName", length = 100, nullable = false)
    private String typeName;
    
    @Column(name = "TypeDescription", columnDefinition = "TEXT")
    private String typeDescription;
    
    @Column(name = "IconName", length = 50)
    private String iconName;
    
    @Column(name = "ColorCode", length = 7)
    private String colorCode;
    
    @Column(name = "DefaultProperties", columnDefinition = "JSON")
    private String defaultProperties;
    
    @Column(name = "IsSystemType")
    private Boolean isSystemType = false;
    
    @Column(name = "DisplayOrder")
    private Integer displayOrder = 0;
    
    // Constructors
    public NodeTypes() {
        super();
    }
    
    // Getters and Setters
    public String getTypeName() {
        return typeName;
    }
    
    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
    
    public String getTypeDescription() {
        return typeDescription;
    }
    
    public void setTypeDescription(String typeDescription) {
        this.typeDescription = typeDescription;
    }
    
    public String getIconName() {
        return iconName;
    }
    
    public void setIconName(String iconName) {
        this.iconName = iconName;
    }
    
    public String getColorCode() {
        return colorCode;
    }
    
    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }
    
    public String getDefaultProperties() {
        return defaultProperties;
    }
    
    public void setDefaultProperties(String defaultProperties) {
        this.defaultProperties = defaultProperties;
    }
    
    public Boolean getIsSystemType() {
        return isSystemType;
    }
    
    public void setIsSystemType(Boolean isSystemType) {
        this.isSystemType = isSystemType;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}