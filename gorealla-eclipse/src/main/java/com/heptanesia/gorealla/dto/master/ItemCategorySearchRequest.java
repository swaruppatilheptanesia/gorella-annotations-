package com.heptanesia.gorealla.dto.master;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemCategorySearchRequest {
    
    private String parentCategoryId;
    private Integer categoryLevel;
    private Boolean isTestingRequired;
    private Boolean isSampleRequired;
    private Boolean isQRTrackingRequired;
    private String defaultUnit;
    
    // Additional filter options
    private Boolean includeInactive = false;
    private String sortBy = "displayOrder"; // displayOrder, categoryName, categoryCode
    private String sortDirection = "ASC"; // ASC, DESC
    
    // Getters and Setters
    public String getParentCategoryId() {
        return parentCategoryId;
    }
    
    public void setParentCategoryId(String parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }
    
    public Integer getCategoryLevel() {
        return categoryLevel;
    }
    
    public void setCategoryLevel(Integer categoryLevel) {
        this.categoryLevel = categoryLevel;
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
    
    public Boolean getIncludeInactive() {
        return includeInactive;
    }
    
    public void setIncludeInactive(Boolean includeInactive) {
        this.includeInactive = includeInactive;
    }
    
    public String getSortBy() {
        return sortBy;
    }
    
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }
    
    public String getSortDirection() {
        return sortDirection;
    }
    
    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }
}