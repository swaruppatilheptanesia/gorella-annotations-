package com.heptanesia.gorealla.dto.project;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TreeCategoryDTO extends BaseDTO {
    private String categoryName;
    private String categoryDescription;
    private String iconName;
    private String colorCode;
    private Boolean isSystemCategory;
    private Integer displayOrder;
    private Map<String, Object> categoryMetadata;
    
    // Getters and Setters
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getCategoryDescription() {
        return categoryDescription;
    }
    
    public void setCategoryDescription(String categoryDescription) {
        this.categoryDescription = categoryDescription;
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
    
    public Boolean getIsSystemCategory() {
        return isSystemCategory;
    }
    
    public void setIsSystemCategory(Boolean isSystemCategory) {
        this.isSystemCategory = isSystemCategory;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public Map<String, Object> getCategoryMetadata() {
        return categoryMetadata;
    }
    
    public void setCategoryMetadata(Map<String, Object> categoryMetadata) {
        this.categoryMetadata = categoryMetadata;
    }
}