package com.heptanesia.gorealla.dto.master;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkUnitCreateRequest {
    
    @NotEmpty(message = "Units list cannot be empty")
    @Size(max = 100, message = "Cannot create more than 100 units at once")
    private List<CreateUnitsMasterRequest> units;
    
    private Boolean validateOnly = false;
    private Boolean skipDuplicates = false;
    
    public List<CreateUnitsMasterRequest> getUnits() {
        return units;
    }
    
    public void setUnits(List<CreateUnitsMasterRequest> units) {
        this.units = units;
    }
    
    public Boolean getValidateOnly() {
        return validateOnly;
    }
    
    public void setValidateOnly(Boolean validateOnly) {
        this.validateOnly = validateOnly;
    }
    
    public Boolean getSkipDuplicates() {
        return skipDuplicates;
    }
    
    public void setSkipDuplicates(Boolean skipDuplicates) {
        this.skipDuplicates = skipDuplicates;
    }
}