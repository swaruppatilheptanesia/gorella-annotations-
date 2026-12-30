package com.heptanesia.gorealla.dto.master;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UnitsMasterDTO extends BaseDTO {
    
    @NotBlank(message = "Unit code is required")
    @Size(max = 10, message = "Unit code must not exceed 10 characters")
    private String unitCode;
    
    @NotBlank(message = "Unit name is required")
    @Size(max = 50, message = "Unit name must not exceed 50 characters")
    private String unitName;
    
    @NotBlank(message = "Unit type is required")
    @Size(max = 30, message = "Unit type must not exceed 30 characters")
    private String unitType; // Length, Weight, Volume, Area, Count, Time
    
    @Size(max = 30, message = "Unit category must not exceed 30 characters")
    private String unitCategory; // Metric, Imperial, Local
    
    // Conversion to Base Unit
    private String baseUnitId;
    private String baseUnitName;
    private String baseUnitSymbol;
    
    @DecimalMin(value = "0.000001", message = "Conversion factor must be greater than 0")
    private BigDecimal conversionFactor;
    
    @Size(max = 200, message = "Conversion formula must not exceed 200 characters")
    private String conversionFormula;
    
    // Display Properties
    @Size(max = 10, message = "Unit symbol must not exceed 10 characters")
    private String unitSymbol;
    
    @Size(max = 1000, message = "Unit description must not exceed 1000 characters")
    private String unitDescription;
    
    private Boolean isSystemUnit;
    
    @Min(value = 0, message = "Display order cannot be negative")
    private Integer displayOrder;
    
    // Computed fields
    private Boolean isBaseUnit;
    private Integer derivedUnitsCount;
    private String fullDisplayName; // Name with symbol
    
    // Getters and Setters
    public String getUnitCode() {
        return unitCode;
    }
    
    public void setUnitCode(String unitCode) {
        this.unitCode = unitCode;
    }
    
    public String getUnitName() {
        return unitName;
    }
    
    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }
    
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
    
    public String getBaseUnitName() {
        return baseUnitName;
    }
    
    public void setBaseUnitName(String baseUnitName) {
        this.baseUnitName = baseUnitName;
    }
    
    public String getBaseUnitSymbol() {
        return baseUnitSymbol;
    }
    
    public void setBaseUnitSymbol(String baseUnitSymbol) {
        this.baseUnitSymbol = baseUnitSymbol;
    }
    
    public BigDecimal getConversionFactor() {
        return conversionFactor;
    }
    
    public void setConversionFactor(BigDecimal conversionFactor) {
        this.conversionFactor = conversionFactor;
    }
    
    public String getConversionFormula() {
        return conversionFormula;
    }
    
    public void setConversionFormula(String conversionFormula) {
        this.conversionFormula = conversionFormula;
    }
    
    public String getUnitSymbol() {
        return unitSymbol;
    }
    
    public void setUnitSymbol(String unitSymbol) {
        this.unitSymbol = unitSymbol;
    }
    
    public String getUnitDescription() {
        return unitDescription;
    }
    
    public void setUnitDescription(String unitDescription) {
        this.unitDescription = unitDescription;
    }
    
    public Boolean getIsSystemUnit() {
        return isSystemUnit;
    }
    
    public void setIsSystemUnit(Boolean isSystemUnit) {
        this.isSystemUnit = isSystemUnit;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public Boolean getIsBaseUnit() {
        return isBaseUnit;
    }
    
    public void setIsBaseUnit(Boolean isBaseUnit) {
        this.isBaseUnit = isBaseUnit;
    }
    
    public Integer getDerivedUnitsCount() {
        return derivedUnitsCount;
    }
    
    public void setDerivedUnitsCount(Integer derivedUnitsCount) {
        this.derivedUnitsCount = derivedUnitsCount;
    }
    
    public String getFullDisplayName() {
        return fullDisplayName;
    }
    
    public void setFullDisplayName(String fullDisplayName) {
        this.fullDisplayName = fullDisplayName;
    }
}