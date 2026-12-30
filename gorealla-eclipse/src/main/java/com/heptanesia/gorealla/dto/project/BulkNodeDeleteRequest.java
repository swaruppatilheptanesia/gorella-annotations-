package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkNodeDeleteRequest {
    
    @NotEmpty(message = "Node IDs list cannot be empty")
    private List<String> nodeIds;
    
    @NotNull(message = "Force flag is required")
    private Boolean force = false;
    
    // Getters and Setters
    public List<String> getNodeIds() {
        return nodeIds;
    }
    
    public void setNodeIds(List<String> nodeIds) {
        this.nodeIds = nodeIds;
    }
    
    public Boolean getForce() {
        return force;
    }
    
    public void setForce(Boolean force) {
        this.force = force;
    }
}