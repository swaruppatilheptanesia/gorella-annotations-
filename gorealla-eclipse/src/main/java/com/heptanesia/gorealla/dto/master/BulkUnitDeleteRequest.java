package com.heptanesia.gorealla.dto.master;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkUnitDeleteRequest {
    
    @NotEmpty(message = "Unit IDs list cannot be empty")
    @Size(max = 50, message = "Cannot delete more than 50 units at once")
    private List<String> unitIds;
    
    private Boolean force = false;
    private String reason;
    
    public List<String> getUnitIds() {
        return unitIds;
    }
    
    public void setUnitIds(List<String> unitIds) {
        this.unitIds = unitIds;
    }
    
    public Boolean getForce() {
        return force;
    }
    
    public void setForce(Boolean force) {
        this.force = force;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
}
