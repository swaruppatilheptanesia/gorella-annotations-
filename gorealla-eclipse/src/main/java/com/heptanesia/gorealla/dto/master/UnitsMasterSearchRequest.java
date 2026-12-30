package com.heptanesia.gorealla.dto.master;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;

// Search Request DTO
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UnitsMasterSearchRequest {
    
    private String unitType;
    private String unitCategory;
    private String baseUnitId;
    private Boolean isSystemUnit;
    private Boolean isBaseUnit; // For filtering base units vs derived units
    private Boolean includeInactive = false;
    
    // Range filters
    private BigDecimal minConversionFactor;
    private BigDecimal maxConversionFactor;
    
    // Sorting
    private String sortBy = "displayOrder"; // displayOrder, unitName, unitCode, unitType
    private String sortDirection = "ASC"; // ASC, DESC
    
    // Getters and Setters
    public String getUnitType() {
        return unitType;
    }
    
    public void setUnitType(String unitType) {
        this.unitType = unitType;
    }
    
    public String getUnitCategory() {
        return unitCategory;
    }
    
    public void setUnitCategory(String unitCategory) {
        this.unitCategory = unitCategory;
    }
    
    public String getBaseUnitId() {
        return baseUnitId;
    }
    
    public void setBaseUnitId(String baseUnitId) {
        this.baseUnitId = baseUnitId;
    }
    
    public Boolean getIsSystemUnit() {
        return isSystemUnit;
    }
    
    public void setIsSystemUnit(Boolean isSystemUnit) {
        this.isSystemUnit = isSystemUnit;
    }
    
    public Boolean getIsBaseUnit() {
        return isBaseUnit;
    }
    
    public void setIsBaseUnit(Boolean isBaseUnit) {
        this.isBaseUnit = isBaseUnit;
    }
    
    public Boolean getIncludeInactive() {
        return includeInactive;
    }
    
    public void setIncludeInactive(Boolean includeInactive) {
        this.includeInactive = includeInactive;
    }
    
    public BigDecimal getMinConversionFactor() {
        return minConversionFactor;
    }
    
    public void setMinConversionFactor(BigDecimal minConversionFactor) {
        this.minConversionFactor = minConversionFactor;
    }
    
    public BigDecimal getMaxConversionFactor() {
        return maxConversionFactor;
    }
    
    public void setMaxConversionFactor(BigDecimal maxConversionFactor) {
        this.maxConversionFactor = maxConversionFactor;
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