package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.time.LocalDateTime;

@Entity
@Table(name = "Notifications", indexes = {
    @Index(name = "idx_recipient_notifications", columnList = "RecipientType,RecipientId,Status"),
    @Index(name = "idx_scheduled_notifications", columnList = "Status,ScheduledTime"),
    @Index(name = "idx_notification_channel", columnList = "NotificationChannel,Status"),
    @Index(name = "idx_notification_priority", columnList = "NotificationPriority,ScheduledTime"),
    @Index(name = "idx_sent_notifications", columnList = "Status,SentTime DESC"),
    @Index(name = "idx_failed_notifications", columnList = "Status,RetryCount,MaxRetryAttempts"),
    @Index(name = "idx_notification_date", columnList = "InsertDate DESC"),
    @Index(name = "idx_cleanup_notifications", columnList = "Status,InsertDate")
})
public class Notifications extends BaseEntity {

    // Notification status enum (matches your scheduler expectations)
    public enum NotificationStatus {
        PENDING("Pending"),
        SCHEDULED("Scheduled"), 
        SENT("Sent"),
        FAILED("Failed"),
        EXPIRED("Expired"),
        CANCELLED("Cancelled");

        private final String description;

        NotificationStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // Source information
    @Enumerated(EnumType.STRING)
    @Column(name = "SourceType", length = 50)
    private NotificationEnums.NotificationSourceType sourceType;

    @Column(name = "SourceId", length = 36)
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

    // Scheduling and timing
    @Column(name = "ScheduledTime")
    private LocalDateTime scheduledTime = LocalDateTime.now();

    @Column(name = "SentTime")
    private LocalDateTime sentTime;

    @Column(name = "ExpiryTime")
    private LocalDateTime expiryTime;

    // Processing status
    @Enumerated(EnumType.STRING)
    @Column(name = "Status", length = 20)
    private NotificationStatus status = NotificationStatus.PENDING;

    @Column(name = "RetryCount")
    @Min(value = 0, message = "Retry count must be at least 0")
    private Integer retryCount = 0;

    @Column(name = "MaxRetryAttempts")
    @Min(value = 1, message = "Max retry attempts must be at least 1")
    @Max(value = 10, message = "Max retry attempts must not exceed 10")
    private Integer maxRetryAttempts = 3;

    @Column(name = "ErrorMessage", columnDefinition = "TEXT")
    private String errorMessage;

    // Tracking
    @Column(name = "IsRead", nullable = false)
    private Boolean isRead = false;

    @Column(name = "ReadTime")
    private LocalDateTime readTime;

    @Column(name = "ClickedTime")
    private LocalDateTime clickedTime;

    // Template information
    @Column(name = "TemplateId", length = 36)
    @Size(max = 36, message = "Template ID must not exceed 36 characters")
    private String templateId;

    @Column(name = "TemplateVariables", columnDefinition = "JSON")
    private String templateVariables;

    // Constructors
    public Notifications() {
        super();
    }

    public Notifications(NotificationEnums.SubscriberType recipientType, String recipientId,
                        NotificationEnums.NotificationChannel notificationChannel,
                        String title, String content) {
        super();
        this.recipientType = recipientType;
        this.recipientId = recipientId;
        this.notificationChannel = notificationChannel;
        this.notificationTitle = title;
        this.notificationContent = content;
    }

    // Helper methods
    public boolean isPending() {
        return NotificationStatus.PENDING.equals(this.status);
    }

    public boolean isScheduled() {
        return NotificationStatus.SCHEDULED.equals(this.status);
    }

    public boolean isSent() {
        return NotificationStatus.SENT.equals(this.status);
    }

    public boolean isFailed() {
        return NotificationStatus.FAILED.equals(this.status);
    }

    public boolean canRetry() {
        return this.retryCount < this.maxRetryAttempts && !isExpired();
    }

    public boolean isExpired() {
        return this.expiryTime != null && LocalDateTime.now().isAfter(this.expiryTime);
    }

    public boolean isScheduledForLater() {
        return this.scheduledTime != null && this.scheduledTime.isAfter(LocalDateTime.now());
    }

    public void incrementRetryCount() {
        this.retryCount = (this.retryCount == null ? 0 : this.retryCount) + 1;
    }

    public void markAsSent() {
        this.status = NotificationStatus.SENT;
        this.sentTime = LocalDateTime.now();
    }

    public void markAsFailed(String errorMessage) {
        this.status = NotificationStatus.FAILED;
        this.errorMessage = errorMessage;
        incrementRetryCount();
    }

    public void markAsExpired() {
        this.status = NotificationStatus.EXPIRED;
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

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public LocalDateTime getSentTime() {
        return sentTime;
    }

    public void setSentTime(LocalDateTime sentTime) {
        this.sentTime = sentTime;
    }

    public LocalDateTime getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(LocalDateTime expiryTime) {
        this.expiryTime = expiryTime;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public void setStatus(NotificationStatus status) {
        this.status = status;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public Integer getMaxRetryAttempts() {
        return maxRetryAttempts;
    }

    public void setMaxRetryAttempts(Integer maxRetryAttempts) {
        this.maxRetryAttempts = maxRetryAttempts;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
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

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getTemplateVariables() {
        return templateVariables;
    }

    public void setTemplateVariables(String templateVariables) {
        this.templateVariables = templateVariables;
    }
}