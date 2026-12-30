package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MoveNodeRequest {
    
    @Size(max = 36, message = "Parent node ID must not exceed 36 characters")
    private String newParentNodeId;
    
    public MoveNodeRequest() {
    }
    
    public MoveNodeRequest(String newParentNodeId) {
        this.newParentNodeId = newParentNodeId;
    }
    
    public String getNewParentNodeId() {
        return newParentNodeId;
    }
    
    public void setNewParentNodeId(String newParentNodeId) {
        this.newParentNodeId = newParentNodeId;
    }
}