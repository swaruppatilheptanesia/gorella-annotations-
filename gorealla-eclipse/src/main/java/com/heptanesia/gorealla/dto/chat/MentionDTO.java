package com.heptanesia.gorealla.dto.chat;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MentionDTO extends BaseDTO {
    @Pattern(regexp = "Comment|Task|Chat", message = "Invalid mention type")
    private String mentionType;
    
    private String sourceType; // For compatibility - maps to mentionType
    
    // Source references
    private String nodeNoteId;
    private String nodeTaskId;
    private String chatMessageId;
    
    // Source details
    private String sourceSummary;
    private String sourceNodeName;
    private String sourceProjectName;
    
    private String mentionedUserId;
    private String mentionedUserName;
    private String mentionContext;
    private Integer mentionPosition;
    
    // Notification info
    private Boolean notificationSent;
    private LocalDateTime notificationSentDate;
    private Boolean isRead;
    private LocalDateTime readDate;
    
    // Auto-task info
    private Boolean autoTaskCreated;
    private String createdTaskId;
    
    // Getters and Setters
    public String getMentionType() {
        return mentionType;
    }
    
    public void setMentionType(String mentionType) {
        this.mentionType = mentionType;
        // Also set sourceType for compatibility
        this.sourceType = mentionType;
    }
    
    public String getSourceType() {
        return sourceType != null ? sourceType : mentionType;
    }
    
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
        // Also set mentionType
        this.mentionType = sourceType;
    }
    
    public String getNodeNoteId() {
        return nodeNoteId;
    }
    
    public void setNodeNoteId(String nodeNoteId) {
        this.nodeNoteId = nodeNoteId;
    }
    
    public String getNodeTaskId() {
        return nodeTaskId;
    }
    
    public void setNodeTaskId(String nodeTaskId) {
        this.nodeTaskId = nodeTaskId;
    }
    
    public String getChatMessageId() {
        return chatMessageId;
    }
    
    public void setChatMessageId(String chatMessageId) {
        this.chatMessageId = chatMessageId;
    }
    
    public String getSourceSummary() {
        return sourceSummary;
    }
    
    public void setSourceSummary(String sourceSummary) {
        this.sourceSummary = sourceSummary;
    }
    
    public String getSourceNodeName() {
        return sourceNodeName;
    }
    
    public void setSourceNodeName(String sourceNodeName) {
        this.sourceNodeName = sourceNodeName;
    }
    
    public String getSourceProjectName() {
        return sourceProjectName;
    }
    
    public void setSourceProjectName(String sourceProjectName) {
        this.sourceProjectName = sourceProjectName;
    }
    
    public String getMentionedUserId() {
        return mentionedUserId;
    }
    
    public void setMentionedUserId(String mentionedUserId) {
        this.mentionedUserId = mentionedUserId;
    }
    
    public String getMentionedUserName() {
        return mentionedUserName;
    }
    
    public void setMentionedUserName(String mentionedUserName) {
        this.mentionedUserName = mentionedUserName;
    }
    
    public String getMentionContext() {
        return mentionContext;
    }
    
    public void setMentionContext(String mentionContext) {
        this.mentionContext = mentionContext;
    }
    
    public Integer getMentionPosition() {
        return mentionPosition;
    }
    
    public void setMentionPosition(Integer mentionPosition) {
        this.mentionPosition = mentionPosition;
    }
    
    public Boolean getNotificationSent() {
        return notificationSent;
    }
    
    public void setNotificationSent(Boolean notificationSent) {
        this.notificationSent = notificationSent;
    }
    
    public LocalDateTime getNotificationSentDate() {
        return notificationSentDate;
    }
    
    public void setNotificationSentDate(LocalDateTime notificationSentDate) {
        this.notificationSentDate = notificationSentDate;
    }
    
    public Boolean getIsRead() {
        return isRead;
    }
    
    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }
    
    public LocalDateTime getReadDate() {
        return readDate;
    }
    
    public void setReadDate(LocalDateTime readDate) {
        this.readDate = readDate;
    }
    
    public Boolean getAutoTaskCreated() {
        return autoTaskCreated;
    }
    
    public void setAutoTaskCreated(Boolean autoTaskCreated) {
        this.autoTaskCreated = autoTaskCreated;
    }
    
    public String getCreatedTaskId() {
        return createdTaskId;
    }
    
    public void setCreatedTaskId(String createdTaskId) {
        this.createdTaskId = createdTaskId;
    }
}