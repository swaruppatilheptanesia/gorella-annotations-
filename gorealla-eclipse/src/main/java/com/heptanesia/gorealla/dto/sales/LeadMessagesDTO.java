package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadMessagesDTO {
    
    private String recCode;
    
    @NotBlank(message = "Interaction ID is required")
    private String interactionId;
    
    @NotBlank(message = "Message type is required")
    @Size(max = 20, message = "Message type must not exceed 20 characters")
    private String messageType;
    
    private String messageContent;
    
    @NotBlank(message = "Sender type is required")
    @Size(max = 20, message = "Sender type must not exceed 20 characters")
    private String senderType;
    
    private String senderId;
    private String senderName;
    
    @Size(max = 20, message = "Media type must not exceed 20 characters")
    private String mediaType;
    
    @Size(max = 500, message = "Media path must not exceed 500 characters")
    private String mediaPath;
    
    private Long mediaSize;
    
    private Integer mediaDuration;
    
    @Size(max = 500, message = "Media thumbnail path must not exceed 500 characters")
    private String mediaThumbnailPath;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime messageTimestamp;
    
    private Boolean isEdited;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime editedTimestamp;
    
    private Boolean isDeleted;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deletedTimestamp;
    
    private String parentMessageId;
    
    private Boolean isProcessedByAI;
    
    private BigDecimal aiSentimentScore;
    
    private String aiExtractedKeywords;
    
    // Audit fields
    private String insertUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime insertDate;
    
    private String deviceId;
    private String ipAddress;
    private Boolean activeFlag;
    private String updateUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateDate;
    
    private String messageMetadata;
    
    // Constructors
    public LeadMessagesDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getInteractionId() {
        return interactionId;
    }
    
    public void setInteractionId(String interactionId) {
        this.interactionId = interactionId;
    }
    
    public String getMessageType() {
        return messageType;
    }
    
    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }
    
    public String getMessageContent() {
        return messageContent;
    }
    
    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }
    
    public String getSenderType() {
        return senderType;
    }
    
    public void setSenderType(String senderType) {
        this.senderType = senderType;
    }
    
    public String getSenderId() {
        return senderId;
    }
    
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }
    
    public String getSenderName() {
        return senderName;
    }
    
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
    
    public String getMediaType() {
        return mediaType;
    }
    
    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }
    
    public String getMediaPath() {
        return mediaPath;
    }
    
    public void setMediaPath(String mediaPath) {
        this.mediaPath = mediaPath;
    }
    
    public Long getMediaSize() {
        return mediaSize;
    }
    
    public void setMediaSize(Long mediaSize) {
        this.mediaSize = mediaSize;
    }
    
    public Integer getMediaDuration() {
        return mediaDuration;
    }
    
    public void setMediaDuration(Integer mediaDuration) {
        this.mediaDuration = mediaDuration;
    }
    
    public String getMediaThumbnailPath() {
        return mediaThumbnailPath;
    }
    
    public void setMediaThumbnailPath(String mediaThumbnailPath) {
        this.mediaThumbnailPath = mediaThumbnailPath;
    }
    
    public LocalDateTime getMessageTimestamp() {
        return messageTimestamp;
    }
    
    public void setMessageTimestamp(LocalDateTime messageTimestamp) {
        this.messageTimestamp = messageTimestamp;
    }
    
    public Boolean getIsEdited() {
        return isEdited;
    }
    
    public void setIsEdited(Boolean isEdited) {
        this.isEdited = isEdited;
    }
    
    public LocalDateTime getEditedTimestamp() {
        return editedTimestamp;
    }
    
    public void setEditedTimestamp(LocalDateTime editedTimestamp) {
        this.editedTimestamp = editedTimestamp;
    }
    
    public Boolean getIsDeleted() {
        return isDeleted;
    }
    
    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }
    
    public LocalDateTime getDeletedTimestamp() {
        return deletedTimestamp;
    }
    
    public void setDeletedTimestamp(LocalDateTime deletedTimestamp) {
        this.deletedTimestamp = deletedTimestamp;
    }
    
    public String getParentMessageId() {
        return parentMessageId;
    }
    
    public void setParentMessageId(String parentMessageId) {
        this.parentMessageId = parentMessageId;
    }
    
    public Boolean getIsProcessedByAI() {
        return isProcessedByAI;
    }
    
    public void setIsProcessedByAI(Boolean isProcessedByAI) {
        this.isProcessedByAI = isProcessedByAI;
    }
    
    public BigDecimal getAiSentimentScore() {
        return aiSentimentScore;
    }
    
    public void setAiSentimentScore(BigDecimal aiSentimentScore) {
        this.aiSentimentScore = aiSentimentScore;
    }
    
    public String getAiExtractedKeywords() {
        return aiExtractedKeywords;
    }
    
    public void setAiExtractedKeywords(String aiExtractedKeywords) {
        this.aiExtractedKeywords = aiExtractedKeywords;
    }
    
    public String getInsertUser() {
        return insertUser;
    }
    
    public void setInsertUser(String insertUser) {
        this.insertUser = insertUser;
    }
    
    public LocalDateTime getInsertDate() {
        return insertDate;
    }
    
    public void setInsertDate(LocalDateTime insertDate) {
        this.insertDate = insertDate;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public Boolean getActiveFlag() {
        return activeFlag;
    }
    
    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }
    
    public String getUpdateUser() {
        return updateUser;
    }
    
    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }
    
    public LocalDateTime getUpdateDate() {
        return updateDate;
    }
    
    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }

	public String getMessageMetadata() {
		return messageMetadata;
	}

	public void setMessageMetadata(String messageMetadata) {
		this.messageMetadata = messageMetadata;
	}
    
    
    
    
}
