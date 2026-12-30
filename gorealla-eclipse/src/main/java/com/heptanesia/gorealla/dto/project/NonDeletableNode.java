package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NonDeletableNode {
    
    private String nodeId;
    private String nodeName;
    private String reason;
    private Integer childCount;
    private Integer dependencyCount;
    
    public NonDeletableNode() {}
    
    public NonDeletableNode(String nodeId, String nodeName, String reason) {
        this.nodeId = nodeId;
        this.nodeName = nodeName;
        this.reason = reason;
    }
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public Integer getChildCount() {
        return childCount;
    }
    
    public void setChildCount(Integer childCount) {
        this.childCount = childCount;
    }
    
    public Integer getDependencyCount() {
        return dependencyCount;
    }
    
    public void setDependencyCount(Integer dependencyCount) {
        this.dependencyCount = dependencyCount;
    }
}