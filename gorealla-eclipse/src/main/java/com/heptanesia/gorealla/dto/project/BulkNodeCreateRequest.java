package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkNodeCreateRequest {
    
    @NotEmpty(message = "Nodes list cannot be empty")
    @Valid
    private List<BulkNodeCreateItem> nodes;
    
    // Getters and Setters
    public List<BulkNodeCreateItem> getNodes() {
        return nodes;
    }
    
    public void setNodes(List<BulkNodeCreateItem> nodes) {
        this.nodes = nodes;
    }
}