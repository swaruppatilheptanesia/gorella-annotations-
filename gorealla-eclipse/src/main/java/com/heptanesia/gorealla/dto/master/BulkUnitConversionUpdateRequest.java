package com.heptanesia.gorealla.dto.master;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkUnitConversionUpdateRequest {
    
    @NotEmpty(message = "Unit IDs list cannot be empty")
    @Size(max = 50, message = "Cannot update more than 50 units at once")
    private List<String> unitIds;
    
    private String baseUnitId;
    
    @DecimalMin(value = "0.000001", message = "Conversion factor must be greater than 0")
    private BigDecimal conversionFactor;
    
    @Size(max = 200, message = "Conversion formula must not exceed 200 characters")
    private String conversionFormula;
    
    private String remarks;
    
    public List<String> getUnitIds() {
        return unitIds;
    }
    
    public void setUnitIds(List<String> unitIds) {
        this.unitIds = unitIds;
    }
    
    public String getBaseUnitId() {
        return baseUnitId;
    }
    
    public void setBaseUnitId(String baseUnitId) {
        this.baseUnitId = baseUnitId;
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
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}