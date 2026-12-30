package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeSummaryDTO {
    private String nodeId;
    private String nodeName;
    private String nodeType;
    private BigDecimal completionPercentage;
    private String status;
    private Integer taskCount;
    private Integer completedTaskCount;
    private Boolean hasIssues;
    private Integer issueCount;
    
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
    
    public String getNodeType() {
        return nodeType;
    }
    
    public void setNodeType(String nodeType) {
        this.nodeType = nodeType;
    }
    
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Integer getTaskCount() {
        return taskCount;
    }
    
    public void setTaskCount(Integer taskCount) {
        this.taskCount = taskCount;
    }
    
    public Integer getCompletedTaskCount() {
        return completedTaskCount;
    }
    
    public void setCompletedTaskCount(Integer completedTaskCount) {
        this.completedTaskCount = completedTaskCount;
    }
    
    public Boolean getHasIssues() {
        return hasIssues;
    }
    
    public void setHasIssues(Boolean hasIssues) {
        this.hasIssues = hasIssues;
    }
    
    public Integer getIssueCount() {
        return issueCount;
    }
    
    public void setIssueCount(Integer issueCount) {
        this.issueCount = issueCount;
    }
}