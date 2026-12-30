package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RecentMentionDTO {
    private String mentionId;
    private String mentionType; // COMMENT, TASK, CHAT
    private String mentionContext;
    private String mentionedBy;
    private String mentionedByName;
    private LocalDateTime mentionedAt;
    private Boolean isRead;
    private String sourceType;
    private String sourceId;
    private String sourceDescription;
    private String projectId;
    private String projectName;
    private String nodeId;
    private String nodeName;
    
    // Getters and Setters
    public String getMentionId() {
        return mentionId;
    }
    
    public void setMentionId(String mentionId) {
        this.mentionId = mentionId;
    }
    
    public String getMentionType() {
        return mentionType;
    }
    
    public void setMentionType(String mentionType) {
        this.mentionType = mentionType;
    }
    
    public String getMentionContext() {
        return mentionContext;
    }
    
    public void setMentionContext(String mentionContext) {
        this.mentionContext = mentionContext;
    }
    
    public String getMentionedBy() {
        return mentionedBy;
    }
    
    public void setMentionedBy(String mentionedBy) {
        this.mentionedBy = mentionedBy;
    }
    
    public String getMentionedByName() {
        return mentionedByName;
    }
    
    public void setMentionedByName(String mentionedByName) {
        this.mentionedByName = mentionedByName;
    }
    
    public LocalDateTime getMentionedAt() {
        return mentionedAt;
    }
    
    public void setMentionedAt(LocalDateTime mentionedAt) {
        this.mentionedAt = mentionedAt;
    }
    
    public Boolean getIsRead() {
        return isRead;
    }
    
    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }
    
    public String getSourceType() {
        return sourceType;
    }
    
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
    
    public String getSourceId() {
        return sourceId;
    }
    
    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }
    
    public String getSourceDescription() {
        return sourceDescription;
    }
    
    public void setSourceDescription(String sourceDescription) {
        this.sourceDescription = sourceDescription;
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
}