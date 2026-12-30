package com.heptanesia.gorealla.dto.notification;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateNotificationDTO {
    private String updateId;
    private String updateType; // TASK_UPDATED, NODE_UPDATED, MENTIONED, ASSIGNED, STATUS_CHANGED
    private String description;
    private LocalDateTime timestamp;
    private String performedBy;
    private String performedByName;
    private String relatedEntityType;
    private String relatedEntityId;
    private String relatedEntityName;
    private String projectId;
    private String projectName;
    private String nodeId;
    private String nodeName;
    private Map<String, Object> changeDetails;
    private Boolean isRead;
    
    // Getters and Setters
    public String getUpdateId() {
        return updateId;
    }
    
    public void setUpdateId(String updateId) {
        this.updateId = updateId;
    }
    
    public String getUpdateType() {
        return updateType;
    }
    
    public void setUpdateType(String updateType) {
        this.updateType = updateType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getPerformedBy() {
        return performedBy;
    }
    
    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }
    
    public String getPerformedByName() {
        return performedByName;
    }
    
    public void setPerformedByName(String performedByName) {
        this.performedByName = performedByName;
    }
    
    public String getRelatedEntityType() {
        return relatedEntityType;
    }
    
    public void setRelatedEntityType(String relatedEntityType) {
        this.relatedEntityType = relatedEntityType;
    }
    
    public String getRelatedEntityId() {
        return relatedEntityId;
    }
    
    public void setRelatedEntityId(String relatedEntityId) {
        this.relatedEntityId = relatedEntityId;
    }
    
    public String getRelatedEntityName() {
        return relatedEntityName;
    }
    
    public void setRelatedEntityName(String relatedEntityName) {
        this.relatedEntityName = relatedEntityName;
    }
    
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
    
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
    
    public Map<String, Object> getChangeDetails() {
        return changeDetails;
    }
    
    public void setChangeDetails(Map<String, Object> changeDetails) {
        this.changeDetails = changeDetails;
    }
    
    public Boolean getIsRead() {
        return isRead;
    }
    
    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }
}