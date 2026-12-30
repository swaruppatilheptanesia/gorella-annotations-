package com.heptanesia.gorealla.dto.master;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UnitConversionResponse {
    
    private BigDecimal originalValue;
    private String fromUnitName;
    private String fromUnitSymbol;
    
    private BigDecimal convertedValue;
    private String toUnitName;
    private String toUnitSymbol;
    
    private BigDecimal conversionFactor;
    private String conversionFormula;
    private Boolean isDirectConversion;
    
    public BigDecimal getOriginalValue() {
        return originalValue;
    }
    
    public void setOriginalValue(BigDecimal originalValue) {
        this.originalValue = originalValue;
    }
    
    public String getFromUnitName() {
        return fromUnitName;
    }
    
    public void setFromUnitName(String fromUnitName) {
        this.fromUnitName = fromUnitName;
    }
    
    public String getFromUnitSymbol() {
        return fromUnitSymbol;
    }
    
    public void setFromUnitSymbol(String fromUnitSymbol) {
        this.fromUnitSymbol = fromUnitSymbol;
    }
    
    public BigDecimal getConvertedValue() {
        return convertedValue;
    }
    
    public void setConvertedValue(BigDecimal convertedValue) {
        this.convertedValue = convertedValue;
    }
    
    public String getToUnitName() {
        return toUnitName;
    }
    
    public void setToUnitName(String toUnitName) {
        this.toUnitName = toUnitName;
    }
    
    public String getToUnitSymbol() {
        return toUnitSymbol;
    }
    
    public void setToUnitSymbol(String toUnitSymbol) {
        this.toUnitSymbol = toUnitSymbol;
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
    
    public Boolean getIsDirectConversion() {
        return isDirectConversion;
    }
    
    public void setIsDirectConversion(Boolean isDirectConversion) {
        this.isDirectConversion = isDirectConversion;
    }
}