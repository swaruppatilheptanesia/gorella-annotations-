package com.heptanesia.gorealla.dto.notification;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationQueueDTO extends BaseDTO {
    
    // Source information
    @NotNull(message = "Source type is required")
    private NotificationEnums.NotificationSourceType sourceType;
    
    @NotBlank(message = "Source ID is required")
    @Size(max = 36, message = "Source ID must not exceed 36 characters")
    private String sourceId;
    
    // Target information
    @NotNull(message = "Recipient type is required")
    private NotificationEnums.SubscriberType recipientType;
    
    @NotBlank(message = "Recipient ID is required")
    @Size(max = 36, message = "Recipient ID must not exceed 36 characters")
    private String recipientId;
    
    // Notification details
    @NotNull(message = "Notification channel is required")
    private NotificationEnums.NotificationChannel notificationChannel;
    
    private NotificationEnums.NotificationPriority notificationPriority = NotificationEnums.NotificationPriority.Normal;
    
    // Content
    @NotBlank(message = "Notification title is required")
    @Size(max = 200, message = "Notification title must not exceed 200 characters")
    private String notificationTitle;
    
    @NotBlank(message = "Notification content is required")
    private String notificationContent;
    
    private String notificationData; // Additional data for the notification
    
    // Scheduling
    private LocalDateTime scheduledSendTime = LocalDateTime.now();
    private LocalDateTime actualSendTime;
    private LocalDateTime expiryTime;
    
    // Processing status
    private NotificationEnums.NotificationStatus status = NotificationEnums.NotificationStatus.Pending;
    
    @Min(value = 0, message = "Attempt count must be at least 0")
    private Integer attemptCount = 0;
    
    @Min(value = 1, message = "Max attempts must be at least 1")
    @Max(value = 10, message = "Max attempts must not exceed 10")
    private Integer maxAttempts = 3;
    
    private String errorMessage;
    
    // Batching
    @Size(max = 36, message = "Batch ID must not exceed 36 characters")
    private String batchId;
    
    private Boolean isBatched = false;
    
    // Tracking
    private Boolean isRead = false;
    private LocalDateTime readTime;
    private LocalDateTime clickedTime;
    
    // Display fields
    private String recipientName; // User full name or Stakeholder company name
    private String recipientEmail;
    private String sourceDescription; // Human readable source description
    
    // Constructors
    public NotificationQueueDTO() {}
    
    public NotificationQueueDTO(NotificationEnums.NotificationSourceType sourceType, String sourceId,
                               NotificationEnums.SubscriberType recipientType, String recipientId,
                               NotificationEnums.NotificationChannel notificationChannel,
                               String title, String content) {
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.recipientType = recipientType;
        this.recipientId = recipientId;
        this.notificationChannel = notificationChannel;
        this.notificationTitle = title;
        this.notificationContent = content;
    }
    
    // Helper methods
    public boolean isPending() {
        return NotificationEnums.NotificationStatus.Pending.equals(this.status);
    }
    
    public boolean isSent() {
        return NotificationEnums.NotificationStatus.Sent.equals(this.status);
    }
    
    public boolean isFailed() {
        return NotificationEnums.NotificationStatus.Failed.equals(this.status);
    }
    
    public boolean canRetry() {
        return this.attemptCount < this.maxAttempts && !isExpired();
    }
    
    public boolean isExpired() {
        return this.expiryTime != null && LocalDateTime.now().isAfter(this.expiryTime);
    }
    
    // Getters and Setters
    public NotificationEnums.NotificationSourceType getSourceType() {
        return sourceType;
    }
    
    public void setSourceType(NotificationEnums.NotificationSourceType sourceType) {
        this.sourceType = sourceType;
    }
    
    public String getSourceId() {
        return sourceId;
    }
    
    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }
    
    public NotificationEnums.SubscriberType getRecipientType() {
        return recipientType;
    }
    
    public void setRecipientType(NotificationEnums.SubscriberType recipientType) {
        this.recipientType = recipientType;
    }
    
    public String getRecipientId() {
        return recipientId;
    }
    
    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }
    
    public NotificationEnums.NotificationChannel getNotificationChannel() {
        return notificationChannel;
    }
    
    public void setNotificationChannel(NotificationEnums.NotificationChannel notificationChannel) {
        this.notificationChannel = notificationChannel;
    }
    
    public NotificationEnums.NotificationPriority getNotificationPriority() {
        return notificationPriority;
    }
    
    public void setNotificationPriority(NotificationEnums.NotificationPriority notificationPriority) {
        this.notificationPriority = notificationPriority;
    }
    
    public String getNotificationTitle() {
        return notificationTitle;
    }
    
    public void setNotificationTitle(String notificationTitle) {
        this.notificationTitle = notificationTitle;
    }
    
    public String getNotificationContent() {
        return notificationContent;
    }
    
    public void setNotificationContent(String notificationContent) {
        this.notificationContent = notificationContent;
    }
    
    public String getNotificationData() {
        return notificationData;
    }
    
    public void setNotificationData(String notificationData) {
        this.notificationData = notificationData;
    }
    
    public LocalDateTime getScheduledSendTime() {
        return scheduledSendTime;
    }
    
    public void setScheduledSendTime(LocalDateTime scheduledSendTime) {
        this.scheduledSendTime = scheduledSendTime;
    }
    
    public LocalDateTime getActualSendTime() {
        return actualSendTime;
    }
    
    public void setActualSendTime(LocalDateTime actualSendTime) {
        this.actualSendTime = actualSendTime;
    }
    
    public LocalDateTime getExpiryTime() {
        return expiryTime;
    }
    
    public void setExpiryTime(LocalDateTime expiryTime) {
        this.expiryTime = expiryTime;
    }
    
    public NotificationEnums.NotificationStatus getStatus() {
        return status;
    }
    
    public void setStatus(NotificationEnums.NotificationStatus status) {
        this.status = status;
    }
    
    public Integer getAttemptCount() {
        return attemptCount;
    }
    
    public void setAttemptCount(Integer attemptCount) {
        this.attemptCount = attemptCount;
    }
    
    public Integer getMaxAttempts() {
        return maxAttempts;
    }
    
    public void setMaxAttempts(Integer maxAttempts) {
        this.maxAttempts = maxAttempts;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public String getBatchId() {
        return batchId;
    }
    
    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }
    
    public Boolean getIsBatched() {
        return isBatched;
    }
    
    public void setIsBatched(Boolean isBatched) {
        this.isBatched = isBatched;
    }
    
    public Boolean getIsRead() {
        return isRead;
    }
    
    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }
    
    public LocalDateTime getReadTime() {
        return readTime;
    }
    
    public void setReadTime(LocalDateTime readTime) {
        this.readTime = readTime;
    }
    
    public LocalDateTime getClickedTime() {
        return clickedTime;
    }
    
    public void setClickedTime(LocalDateTime clickedTime) {
        this.clickedTime = clickedTime;
    }
    
    public String getRecipientName() {
        return recipientName;
    }
    
    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }
    
    public String getRecipientEmail() {
        return recipientEmail;
    }
    
    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }
    
    public String getSourceDescription() {
        return sourceDescription;
    }
    
    public void setSourceDescription(String sourceDescription) {
        this.sourceDescription = sourceDescription;
    }
}