package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.time.LocalDateTime;

@Entity
@Table(name = "NotificationQueue", indexes = {
    @Index(name = "idx_recipient_notifications", columnList = "RecipientType,RecipientId,Status"),
    @Index(name = "idx_pending_notifications", columnList = "Status,ScheduledSendTime"),
    @Index(name = "idx_notification_channel", columnList = "NotificationChannel,Status"),
    @Index(name = "idx_batch_notifications", columnList = "BatchId,IsBatched"),
    @Index(name = "idx_priority_notifications", columnList = "NotificationPriority,ScheduledSendTime"),
    @Index(name = "idx_expiry_notifications", columnList = "ExpiryTime,Status"),
    @Index(name = "idx_failed_notifications", columnList = "Status,AttemptCount,MaxAttempts"),
    @Index(name = "idx_unread_notifications", columnList = "RecipientType,RecipientId,IsRead,InsertDate DESC")
})
public class NotificationQueue extends BaseEntity {

    // Source information
    @Enumerated(EnumType.STRING)
    @Column(name = "SourceType", length = 50, nullable = false)
    @NotNull(message = "Source type is required")
    private NotificationEnums.NotificationSourceType sourceType;

    @Column(name = "SourceId", length = 36, nullable = false)
    @NotBlank(message = "Source ID is required")
    @Size(max = 36, message = "Source ID must not exceed 36 characters")
    private String sourceId;

    // Target information
    @Enumerated(EnumType.STRING)
    @Column(name = "RecipientType", length = 20, nullable = false)
    @NotNull(message = "Recipient type is required")
    private NotificationEnums.SubscriberType recipientType;

    @Column(name = "RecipientId", length = 36, nullable = false)
    @NotBlank(message = "Recipient ID is required")
    @Size(max = 36, message = "Recipient ID must not exceed 36 characters")
    private String recipientId;

    // Notification details
    @Enumerated(EnumType.STRING)
    @Column(name = "NotificationChannel", length = 20, nullable = false)
    @NotNull(message = "Notification channel is required")
    private NotificationEnums.NotificationChannel notificationChannel;

    @Enumerated(EnumType.STRING)
    @Column(name = "NotificationPriority", length = 20)
    private NotificationEnums.NotificationPriority notificationPriority = NotificationEnums.NotificationPriority.Normal;

    // Content
    @Column(name = "NotificationTitle", length = 200, nullable = false)
    @NotBlank(message = "Notification title is required")
    @Size(max = 200, message = "Notification title must not exceed 200 characters")
    private String notificationTitle;

    @Column(name = "NotificationContent", columnDefinition = "TEXT", nullable = false)
    @NotBlank(message = "Notification content is required")
    private String notificationContent;

    @Column(name = "NotificationData", columnDefinition = "JSON")
    private String notificationData; // Additional data for the notification

    // Scheduling
    @Column(name = "ScheduledSendTime")
    private LocalDateTime scheduledSendTime = LocalDateTime.now();

    @Column(name = "ActualSendTime")
    private LocalDateTime actualSendTime;

    @Column(name = "ExpiryTime")
    private LocalDateTime expiryTime;

    // Processing status
    @Enumerated(EnumType.STRING)
    @Column(name = "Status", length = 20)
    private NotificationEnums.NotificationStatus status = NotificationEnums.NotificationStatus.Pending;

    @Column(name = "AttemptCount")
    @Min(value = 0, message = "Attempt count must be at least 0")
    private Integer attemptCount = 0;

    @Column(name = "MaxAttempts")
    @Min(value = 1, message = "Max attempts must be at least 1")
    @Max(value = 10, message = "Max attempts must not exceed 10")
    private Integer maxAttempts = 3;

    @Column(name = "ErrorMessage", columnDefinition = "TEXT")
    private String errorMessage;

    // Batching
    @Column(name = "BatchId", length = 36)
    @Size(max = 36, message = "Batch ID must not exceed 36 characters")
    private String batchId;

    @Column(name = "IsBatched", nullable = false)
    private Boolean isBatched = false;

    // Tracking
    @Column(name = "IsRead", nullable = false)
    private Boolean isRead = false;

    @Column(name = "ReadTime")
    private LocalDateTime readTime;

    @Column(name = "ClickedTime")
    private LocalDateTime clickedTime;

    // Constructors
    public NotificationQueue() {
        super();
    }

    public NotificationQueue(NotificationEnums.NotificationSourceType sourceType, String sourceId,
                            NotificationEnums.SubscriberType recipientType, String recipientId,
                            NotificationEnums.NotificationChannel notificationChannel,
                            String title, String content) {
        super();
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

    public void incrementAttemptCount() {
        this.attemptCount = (this.attemptCount == null ? 0 : this.attemptCount) + 1;
    }

    public void markAsSent() {
        this.status = NotificationEnums.NotificationStatus.Sent;
        this.actualSendTime = LocalDateTime.now();
    }

    public void markAsFailed(String errorMessage) {
        this.status = NotificationEnums.NotificationStatus.Failed;
        this.errorMessage = errorMessage;
    }

    public void markAsRead() {
        this.isRead = true;
        this.readTime = LocalDateTime.now();
    }

    public void markAsClicked() {
        this.clickedTime = LocalDateTime.now();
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
}