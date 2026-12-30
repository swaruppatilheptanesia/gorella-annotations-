package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "UnitsMaster", indexes = {
    @Index(name = "uk_unit_code", columnList = "UnitCode", unique = true),
    @Index(name = "uk_unit_name", columnList = "UnitName", unique = true),
    @Index(name = "idx_unit_type", columnList = "UnitType,UnitCategory"),
    @Index(name = "idx_base_unit", columnList = "BaseUnitId,ConversionFactor"),
    @Index(name = "idx_unit_category", columnList = "UnitCategory,UnitType"),
    @Index(name = "idx_system_unit", columnList = "IsSystemUnit,ActiveFlag"),
    @Index(name = "idx_display_order", columnList = "DisplayOrder,UnitType")
})
public class UnitsMaster extends BaseEntity {
    
    @Column(name = "UnitCode", length = 10, nullable = false, unique = true)
    private String unitCode;
    
    @Column(name = "UnitName", length = 50, nullable = false, unique = true)
    private String unitName;
    
    @Column(name = "UnitType", length = 30, nullable = false)
    private String unitType; // Length, Weight, Volume, Area, Count, Time
    
    @Column(name = "UnitCategory", length = 30)
    private String unitCategory; // Metric, Imperial, Local
    
    // Conversion to Base Unit
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BaseUnitId")
    private UnitsMaster baseUnit;
    
    @Column(name = "ConversionFactor", precision = 15, scale = 6)
    private BigDecimal conversionFactor = BigDecimal.ONE;
    
    @Column(name = "ConversionFormula", length = 200)
    private String conversionFormula;
    
    // Display Properties
    @Column(name = "UnitSymbol", length = 10)
    private String unitSymbol;
    
    @Column(name = "UnitDescription", columnDefinition = "TEXT")
    private String unitDescription;
    
    @Column(name = "IsSystemUnit")
    private Boolean isSystemUnit = true;
    
    @Column(name = "DisplayOrder")
    private Integer displayOrder = 0;
    
    // Constructors
    public UnitsMaster() {
        super();
    }
    
    // Helper methods
    public String getBaseUnitId() {
        return baseUnit != null ? baseUnit.getRecCode() : null;
    }
    
    public String getBaseUnitName() {
        return baseUnit != null ? baseUnit.getUnitName() : null;
    }
    
    public String getBaseUnitSymbol() {
        return baseUnit != null ? baseUnit.getUnitSymbol() : null;
    }
    
    public boolean isBaseUnit() {
        return baseUnit == null || baseUnit.getRecCode().equals(this.getRecCode());
    }
    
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
    
    public UnitsMaster getBaseUnit() {
        return baseUnit;
    }
    
    public void setBaseUnit(UnitsMaster baseUnit) {
        this.baseUnit = baseUnit;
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
}