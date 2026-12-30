package com.heptanesia.gorealla.dto.master;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkUnitDisplayOrderUpdateRequest {
    
    @NotEmpty(message = "Units list cannot be empty")
    @Size(max = 100, message = "Cannot update more than 100 units at once")
    private List<UnitDisplayOrderItem> units;
    
    private String remarks;
    
    public List<UnitDisplayOrderItem> getUnits() {
        return units;
    }
    
    public void setUnits(List<UnitDisplayOrderItem> units) {
        this.units = units;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    // Inner class for display order updates
    public static class UnitDisplayOrderItem {
        @NotBlank(message = "Unit ID is required")
        private String unitId;
        
        @Min(value = 0, message = "Display order cannot be negative")
        private Integer displayOrder;
        
        public String getUnitId() {
            return unitId;
        }
        
        public void setUnitId(String unitId) {
            this.unitId = unitId;
        }
        
        public Integer getDisplayOrder() {
            return displayOrder;
        }
        
        public void setDisplayOrder(Integer displayOrder) {
            this.displayOrder = displayOrder;
        }
    }
}