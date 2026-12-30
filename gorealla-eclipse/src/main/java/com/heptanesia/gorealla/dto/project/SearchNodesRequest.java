package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SearchNodesRequest {
    
    private String projectId;
    private String nodeTypeId;
    private String status;
    private String priority;
    private Boolean includePaths = false;
    private Boolean includeStakeholders = false;
    private Boolean includeProperties = false;
    
    // Getters and Setters
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getNodeTypeId() {
        return nodeTypeId;
    }
    
    public void setNodeTypeId(String nodeTypeId) {
        this.nodeTypeId = nodeTypeId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public Boolean getIncludePaths() {
        return includePaths;
    }
    
    public void setIncludePaths(Boolean includePaths) {
        this.includePaths = includePaths;
    }
    
    public Boolean getIncludeStakeholders() {
        return includeStakeholders;
    }
    
    public void setIncludeStakeholders(Boolean includeStakeholders) {
        this.includeStakeholders = includeStakeholders;
    }
    
    public Boolean getIncludeProperties() {
        return includeProperties;
    }
    
    public void setIncludeProperties(Boolean includeProperties) {
        this.includeProperties = includeProperties;
    }
}