/* package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "NodeSubscribers", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_node_subscriber", columnNames = {"NodeId", "SubscriberType", "SubscriberId"})
    },
    indexes = {
        @Index(name = "idx_node_subscribers", columnList = "NodeId,IsActive,ActiveFlag"),
        @Index(name = "idx_subscriber_notifications", columnList = "SubscriberType,SubscriberId,IsActive"),
        @Index(name = "idx_batch_frequency", columnList = "BatchFrequency,LastNotificationSent"),
        @Index(name = "idx_active_subscriptions", columnList = "IsActive,AutoSubscribed,CanUnsubscribe")
    })
public class NodeSubscribers extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeId", nullable = false)
    @NotNull(message = "Node is required")
    private TreeNodes node;

    @Enumerated(EnumType.STRING)
    @Column(name = "SubscriberType", length = 20, nullable = false)
    @NotNull(message = "Subscriber type is required")
    private NotificationEnums.SubscriberType subscriberType;

    @Column(name = "SubscriberId", length = 36, nullable = false)
    @NotBlank(message = "Subscriber ID is required")
    @Size(max = 36, message = "Subscriber ID must not exceed 36 characters")
    private String subscriberId;

    // Subscription preferences
    @Column(name = "NotificationTypes", columnDefinition = "JSON")
    private String notificationTypes; // JSON array of NotificationType enums

    @Column(name = "NotificationChannels", columnDefinition = "JSON")
    private String notificationChannels; // JSON array of NotificationChannel enums

    // Thresholds for notifications
    @Column(name = "ProgressThreshold", precision = 5, scale = 2)
    @DecimalMin(value = "0.00", message = "Progress threshold must be at least 0%")
    @DecimalMax(value = "100.00", message = "Progress threshold must not exceed 100%")
    private BigDecimal progressThreshold = new BigDecimal("5.00");

    @Column(name = "StatusChangesOnly", nullable = false)
    private Boolean statusChangesOnly = false;

    @Column(name = "MajorUpdatesOnly", nullable = false)
    private Boolean majorUpdatesOnly = false;

    // Schedule preferences
    @Column(name = "NotificationSchedule", columnDefinition = "JSON")
    private String notificationSchedule; // JSON object with working hours, days, timezone

    @Column(name = "InstantNotification", nullable = false)
    private Boolean instantNotification = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "BatchFrequency", length = 20)
    private NotificationEnums.BatchFrequency batchFrequency = NotificationEnums.BatchFrequency.Immediate;

    // Subscription metadata
    @Column(name = "SubscriptionReason", length = 200)
    @Size(max = 200, message = "Subscription reason must not exceed 200 characters")
    private String subscriptionReason;

    @Column(name = "AutoSubscribed", nullable = false)
    private Boolean autoSubscribed = false;

    @Column(name = "CanUnsubscribe", nullable = false)
    private Boolean canUnsubscribe = true;

    // Status tracking
    @Column(name = "IsActive", nullable = false)
    private Boolean isActive = true;

    @Column(name = "LastNotificationSent")
    private LocalDateTime lastNotificationSent;

    @Column(name = "TotalNotificationsSent")
    private Integer totalNotificationsSent = 0;

    // Constructors
    public NodeSubscribers() {
        super();
    }

    public NodeSubscribers(TreeNodes node, NotificationEnums.SubscriberType subscriberType, 
                          String subscriberId) {
        super();
        this.node = node;
        this.subscriberType = subscriberType;
        this.subscriberId = subscriberId;
    }

    // Helper methods
    public String getNodeId() {
        return node != null ? node.getRecCode() : null;
    }

    public boolean isUserSubscriber() {
        return NotificationEnums.SubscriberType.User.equals(this.subscriberType);
    }

    public boolean isStakeholderSubscriber() {
        return NotificationEnums.SubscriberType.Stakeholder.equals(this.subscriberType);
    }

    public void incrementNotificationCount() {
        this.totalNotificationsSent = (this.totalNotificationsSent == null ? 0 : this.totalNotificationsSent) + 1;
        this.lastNotificationSent = LocalDateTime.now();
    }

    // Getters and Setters
    public TreeNodes getNode() {
        return node;
    }

    public void setNode(TreeNodes node) {
        this.node = node;
    }

    public NotificationEnums.SubscriberType getSubscriberType() {
        return subscriberType;
    }

    public void setSubscriberType(NotificationEnums.SubscriberType subscriberType) {
        this.subscriberType = subscriberType;
    }

    public String getSubscriberId() {
        return subscriberId;
    }

    public void setSubscriberId(String subscriberId) {
        this.subscriberId = subscriberId;
    }

    public String getNotificationTypes() {
        return notificationTypes;
    }

    public void setNotificationTypes(String notificationTypes) {
        this.notificationTypes = notificationTypes;
    }

    public String getNotificationChannels() {
        return notificationChannels;
    }

    public void setNotificationChannels(String notificationChannels) {
        this.notificationChannels = notificationChannels;
    }

    public BigDecimal getProgressThreshold() {
        return progressThreshold;
    }

    public void setProgressThreshold(BigDecimal progressThreshold) {
        this.progressThreshold = progressThreshold;
    }

    public Boolean getStatusChangesOnly() {
        return statusChangesOnly;
    }

    public void setStatusChangesOnly(Boolean statusChangesOnly) {
        this.statusChangesOnly = statusChangesOnly;
    }

    public Boolean getMajorUpdatesOnly() {
        return majorUpdatesOnly;
    }

    public void setMajorUpdatesOnly(Boolean majorUpdatesOnly) {
        this.majorUpdatesOnly = majorUpdatesOnly;
    }

    public String getNotificationSchedule() {
        return notificationSchedule;
    }

    public void setNotificationSchedule(String notificationSchedule) {
        this.notificationSchedule = notificationSchedule;
    }

    public Boolean getInstantNotification() {
        return instantNotification;
    }

    public void setInstantNotification(Boolean instantNotification) {
        this.instantNotification = instantNotification;
    }

    public NotificationEnums.BatchFrequency getBatchFrequency() {
        return batchFrequency;
    }

    public void setBatchFrequency(NotificationEnums.BatchFrequency batchFrequency) {
        this.batchFrequency = batchFrequency;
    }

    public String getSubscriptionReason() {
        return subscriptionReason;
    }

    public void setSubscriptionReason(String subscriptionReason) {
        this.subscriptionReason = subscriptionReason;
    }

    public Boolean getAutoSubscribed() {
        return autoSubscribed;
    }

    public void setAutoSubscribed(Boolean autoSubscribed) {
        this.autoSubscribed = autoSubscribed;
    }

    public Boolean getCanUnsubscribe() {
        return canUnsubscribe;
    }

    public void setCanUnsubscribe(Boolean canUnsubscribe) {
        this.canUnsubscribe = canUnsubscribe;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getLastNotificationSent() {
        return lastNotificationSent;
    }

    public void setLastNotificationSent(LocalDateTime lastNotificationSent) {
        this.lastNotificationSent = lastNotificationSent;
    }

    public Integer getTotalNotificationsSent() {
        return totalNotificationsSent;
    }

    public void setTotalNotificationsSent(Integer totalNotificationsSent) {
        this.totalNotificationsSent = totalNotificationsSent;
    }
} */