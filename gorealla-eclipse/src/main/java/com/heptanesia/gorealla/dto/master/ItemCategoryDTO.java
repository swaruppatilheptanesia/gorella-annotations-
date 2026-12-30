package com.heptanesia.gorealla.dto.master;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemCategoryDTO extends BaseDTO {
    
    @NotBlank(message = "Category code is required")
    @Size(max = 50, message = "Category code must not exceed 50 characters")
    private String categoryCode;
    
    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Category name must not exceed 100 characters")
    private String categoryName;
    
    private String parentCategoryId;
    private String parentCategoryName;
    
    @Size(max = 1000, message = "Category description must not exceed 1000 characters")
    private String categoryDescription;
    
    @Min(value = 0, message = "Category level cannot be negative")
    @Max(value = 10, message = "Category level cannot exceed 10")
    private Integer categoryLevel;
    
    // Category Properties
    @Size(max = 50, message = "Icon name must not exceed 50 characters")
    private String iconName;
    
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color code must be in hex format (#RRGGBB)")
    private String colorCode;
    
    private Boolean isTestingRequired;
    private Boolean isSampleRequired;
    private Boolean isQRTrackingRequired;
    
    @Size(max = 20, message = "Default unit must not exceed 20 characters")
    private String defaultUnit;
    
    // Compliance and Quality
    @Size(max = 1000, message = "Compliance standards must not exceed 1000 characters")
    private String complianceStandards;
    
    @Size(max = 1000, message = "Quality check points must not exceed 1000 characters")
    private String qualityCheckPoints;
    
    @Size(max = 1000, message = "Storage requirements must not exceed 1000 characters")
    private String storageRequirements;
    
    @Min(value = 0, message = "Display order cannot be negative")
    private Integer displayOrder;
    
    // Additional computed fields
    private Integer childCount;
    private Boolean hasChildren;
    
    // Getters and Setters
    public String getCategoryCode() {
        return categoryCode;
    }
    
    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getParentCategoryId() {
        return parentCategoryId;
    }
    
    public void setParentCategoryId(String parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }
    
    public String getParentCategoryName() {
        return parentCategoryName;
    }
    
    public void setParentCategoryName(String parentCategoryName) {
        this.parentCategoryName = parentCategoryName;
    }
    
    public String getCategoryDescription() {
        return categoryDescription;
    }
    
    public void setCategoryDescription(String categoryDescription) {
        this.categoryDescription = categoryDescription;
    }
    
    public Integer getCategoryLevel() {
        return categoryLevel;
    }
    
    public void setCategoryLevel(Integer categoryLevel) {
        this.categoryLevel = categoryLevel;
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
    
    public Boolean getIsTestingRequired() {
        return isTestingRequired;
    }
    
    public void setIsTestingRequired(Boolean isTestingRequired) {
        this.isTestingRequired = isTestingRequired;
    }
    
    public Boolean getIsSampleRequired() {
        return isSampleRequired;
    }
    
    public void setIsSampleRequired(Boolean isSampleRequired) {
        this.isSampleRequired = isSampleRequired;
    }
    
    public Boolean getIsQRTrackingRequired() {
        return isQRTrackingRequired;
    }
    
    public void setIsQRTrackingRequired(Boolean isQRTrackingRequired) {
        this.isQRTrackingRequired = isQRTrackingRequired;
    }
    
    public String getDefaultUnit() {
        return defaultUnit;
    }
    
    public void setDefaultUnit(String defaultUnit) {
        this.defaultUnit = defaultUnit;
    }
    
    public String getComplianceStandards() {
        return complianceStandards;
    }
    
    public void setComplianceStandards(String complianceStandards) {
        this.complianceStandards = complianceStandards;
    }
    
    public String getQualityCheckPoints() {
        return qualityCheckPoints;
    }
    
    public void setQualityCheckPoints(String qualityCheckPoints) {
        this.qualityCheckPoints = qualityCheckPoints;
    }
    
    public String getStorageRequirements() {
        return storageRequirements;
    }
    
    public void setStorageRequirements(String storageRequirements) {
        this.storageRequirements = storageRequirements;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public Integer getChildCount() {
        return childCount;
    }
    
    public void setChildCount(Integer childCount) {
        this.childCount = childCount;
    }
    
    public Boolean getHasChildren() {
        return hasChildren;
    }
    
    public void setHasChildren(Boolean hasChildren) {
        this.hasChildren = hasChildren;
    }
}