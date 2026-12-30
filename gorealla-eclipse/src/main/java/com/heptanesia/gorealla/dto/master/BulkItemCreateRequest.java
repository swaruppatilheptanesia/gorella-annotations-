package com.heptanesia.gorealla.dto.master;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.util.List;

// Bulk Create Request
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkItemCreateRequest {
    
    @NotEmpty(message = "Items list cannot be empty")
    @Size(max = 500, message = "Cannot create more than 500 items at once")
    private List<CreateItemsMasterRequest> items;
    
    private Boolean validateOnly = false;
    private Boolean skipDuplicates = false;
    
    public List<CreateItemsMasterRequest> getItems() {
        return items;
    }
    
    public void setItems(List<CreateItemsMasterRequest> items) {
        this.items = items;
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