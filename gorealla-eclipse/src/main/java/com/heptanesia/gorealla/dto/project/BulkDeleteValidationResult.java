package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkDeleteValidationResult {
    
    private Boolean canDeleteAll;
    private Integer deletableCount;
    private Integer nonDeletableCount;
    private List<String> deletableNodeIds;
    private List<NonDeletableNode> nonDeletableNodes;
    private String message;
    
    // Getters and Setters
    public Boolean getCanDeleteAll() {
        return canDeleteAll;
    }
    
    public void setCanDeleteAll(Boolean canDeleteAll) {
        this.canDeleteAll = canDeleteAll;
    }
    
    public Integer getDeletableCount() {
        return deletableCount;
    }
    
    public void setDeletableCount(Integer deletableCount) {
        this.deletableCount = deletableCount;
    }
    
    public Integer getNonDeletableCount() {
        return nonDeletableCount;
    }
    
    public void setNonDeletableCount(Integer nonDeletableCount) {
        this.nonDeletableCount = nonDeletableCount;
    }
    
    public List<String> getDeletableNodeIds() {
        return deletableNodeIds;
    }
    
    public void setDeletableNodeIds(List<String> deletableNodeIds) {
        this.deletableNodeIds = deletableNodeIds;
    }
    
    public List<NonDeletableNode> getNonDeletableNodes() {
        return nonDeletableNodes;
    }
    
    public void setNonDeletableNodes(List<NonDeletableNode> nonDeletableNodes) {
        this.nonDeletableNodes = nonDeletableNodes;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
