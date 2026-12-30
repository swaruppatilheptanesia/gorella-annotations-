package com.heptanesia.gorealla.dto.master;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UnitConversionRequest {
    
    @NotNull(message = "Value is required")
    @DecimalMin(value = "0.0", message = "Value must be greater than or equal to 0")
    private BigDecimal value;
    
    @NotBlank(message = "From unit ID is required")
    private String fromUnitId;
    
    @NotBlank(message = "To unit ID is required")
    private String toUnitId;
    
    private Integer precision = 6;
    
    public BigDecimal getValue() {
        return value;
    }
    
    public void setValue(BigDecimal value) {
        this.value = value;
    }
    
    public String getFromUnitId() {
        return fromUnitId;
    }
    
    public void setFromUnitId(String fromUnitId) {
        this.fromUnitId = fromUnitId;
    }
    
    public String getToUnitId() {
        return toUnitId;
    }
    
    public void setToUnitId(String toUnitId) {
        this.toUnitId = toUnitId;
    }
    
    public Integer getPrecision() {
        return precision;
    }
    
    public void setPrecision(Integer precision) {
        this.precision = precision;
    }
}