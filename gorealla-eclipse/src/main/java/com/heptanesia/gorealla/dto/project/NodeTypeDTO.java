package com.heptanesia.gorealla.dto.project;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeTypeDTO extends BaseDTO {
    private String typeName;
    private String typeDescription;
    private String iconName;
    private String colorCode;
    private Map<String, Object> defaultProperties;
    private Boolean isSystemType;
    private Integer displayOrder;
    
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
    
    public Map<String, Object> getDefaultProperties() {
        return defaultProperties;
    }
    
    public void setDefaultProperties(Map<String, Object> defaultProperties) {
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