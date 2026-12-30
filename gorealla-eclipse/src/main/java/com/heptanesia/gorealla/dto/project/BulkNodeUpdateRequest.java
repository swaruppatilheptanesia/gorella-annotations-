package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkNodeUpdateRequest {
    
    @NotEmpty(message = "Updates list cannot be empty")
    @Valid
    private List<BulkNodeUpdateItem> updates;
    
    // Getters and Setters
    public List<BulkNodeUpdateItem> getUpdates() {
        return updates;
    }
    
    public void setUpdates(List<BulkNodeUpdateItem> updates) {
        this.updates = updates;
    }
}