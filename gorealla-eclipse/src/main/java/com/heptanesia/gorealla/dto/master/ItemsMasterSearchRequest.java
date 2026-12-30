package com.heptanesia.gorealla.dto.master;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemsMasterSearchRequest {
    
    // Category and Classification
    private String itemCategoryId;
    private String material;
    private String grade;
    private String itemStatus;
    
    // Base Unit
    private String baseUnitId;
    
    // Standards
    private String isiStandard;
    private String bisStandard;
    private String hsnCode;
    
    // Requirements
    private Boolean isTestingRequired;
    private Boolean isSampleRequired;
    private Boolean isQRTrackingRequired;
    private Boolean isSerialNumberRequired;
    
    // Vendor and Cost
    private String preferredVendorId;
    private BigDecimal minCost;
    private BigDecimal maxCost;
    
    // Physical Properties
    private BigDecimal minWeight;
    private BigDecimal maxWeight;
    private String color;
    
    // Inventory
    private Boolean requiresReorder;
    private BigDecimal minReorderLevel;
    private BigDecimal maxReorderLevel;
    
    // System Properties
    private Boolean isSystemItem;
    private Boolean includeInactive = false;
    
    // Sorting
    private String sortBy = "itemName"; // itemName, itemCode, lastPurchaseDate, estimatedCost
    private String sortDirection = "ASC"; // ASC, DESC
    
    // Getters and Setters
    public String getItemCategoryId() {
        return itemCategoryId;
    }
    
    public void setItemCategoryId(String itemCategoryId) {
        this.itemCategoryId = itemCategoryId;
    }
    
    public String getMaterial() {
        return material;
    }
    
    public void setMaterial(String material) {
        this.material = material;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public void setGrade(String grade) {
        this.grade = grade;
    }
    
    public String getItemStatus() {
        return itemStatus;
    }
    
    public void setItemStatus(String itemStatus) {
        this.itemStatus = itemStatus;
    }
    
    public String getBaseUnitId() {
        return baseUnitId;
    }
    
    public void setBaseUnitId(String baseUnitId) {
        this.baseUnitId = baseUnitId;
    }
    
    public String getIsiStandard() {
        return isiStandard;
    }
    
    public void setIsiStandard(String isiStandard) {
        this.isiStandard = isiStandard;
    }
    
    public String getBisStandard() {
        return bisStandard;
    }
    
    public void setBisStandard(String bisStandard) {
        this.bisStandard = bisStandard;
    }
    
    public String getHsnCode() {
        return hsnCode;
    }
    
    public void setHsnCode(String hsnCode) {
        this.hsnCode = hsnCode;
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
    
    public Boolean getIsSerialNumberRequired() {
        return isSerialNumberRequired;
    }
    
    public void setIsSerialNumberRequired(Boolean isSerialNumberRequired) {
        this.isSerialNumberRequired = isSerialNumberRequired;
    }
    
    public String getPreferredVendorId() {
        return preferredVendorId;
    }
    
    public void setPreferredVendorId(String preferredVendorId) {
        this.preferredVendorId = preferredVendorId;
    }
    
    public BigDecimal getMinCost() {
        return minCost;
    }
    
    public void setMinCost(BigDecimal minCost) {
        this.minCost = minCost;
    }
    
    public BigDecimal getMaxCost() {
        return maxCost;
    }
    
    public void setMaxCost(BigDecimal maxCost) {
        this.maxCost = maxCost;
    }
    
    public BigDecimal getMinWeight() {
        return minWeight;
    }
    
    public void setMinWeight(BigDecimal minWeight) {
        this.minWeight = minWeight;
    }
    
    public BigDecimal getMaxWeight() {
        return maxWeight;
    }
    
    public void setMaxWeight(BigDecimal maxWeight) {
        this.maxWeight = maxWeight;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public Boolean getRequiresReorder() {
        return requiresReorder;
    }
    
    public void setRequiresReorder(Boolean requiresReorder) {
        this.requiresReorder = requiresReorder;
    }
    
    public BigDecimal getMinReorderLevel() {
        return minReorderLevel;
    }
    
    public void setMinReorderLevel(BigDecimal minReorderLevel) {
        this.minReorderLevel = minReorderLevel;
    }
    
    public BigDecimal getMaxReorderLevel() {
        return maxReorderLevel;
    }
    
    public void setMaxReorderLevel(BigDecimal maxReorderLevel) {
        this.maxReorderLevel = maxReorderLevel;
    }
    
    public Boolean getIsSystemItem() {
        return isSystemItem;
    }
    
    public void setIsSystemItem(Boolean isSystemItem) {
        this.isSystemItem = isSystemItem;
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