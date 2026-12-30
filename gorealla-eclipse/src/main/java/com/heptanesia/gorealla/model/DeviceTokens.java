package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "DeviceTokens", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_owner_device_token", columnNames = {"OwnerType", "OwnerId", "DeviceToken"})
    },
    indexes = {
        @Index(name = "idx_owner_active_tokens", columnList = "OwnerType,OwnerId,IsActive,ActiveFlag"),
        @Index(name = "idx_device_type", columnList = "DeviceType,IsActive"),
        @Index(name = "idx_last_used", columnList = "LastUsedDate DESC"),
        @Index(name = "idx_active_tokens", columnList = "IsActive,DeviceType,ActiveFlag")
    })
public class DeviceTokens extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "OwnerType", length = 20, nullable = false)
    @NotNull(message = "Owner type is required")
    private NotificationEnums.SubscriberType ownerType;

    @Column(name = "OwnerId", length = 36, nullable = false)
    @NotBlank(message = "Owner ID is required")
    @Size(max = 36, message = "Owner ID must not exceed 36 characters")
    private String ownerId;

    @Column(name = "DeviceToken", length = 255, nullable = false)
    @NotBlank(message = "Device token is required")
    @Size(max = 255, message = "Device token must not exceed 255 characters")
    private String deviceToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "DeviceType", length = 20, nullable = false)
    @NotNull(message = "Device type is required")
    private NotificationEnums.DeviceType deviceType;

    @Column(name = "DeviceName", length = 100)
    @Size(max = 100, message = "Device name must not exceed 100 characters")
    private String deviceName;

    @Column(name = "AppVersion", length = 20)
    @Size(max = 20, message = "App version must not exceed 20 characters")
    private String appVersion;

    @Column(name = "IsActive", nullable = false)
    private Boolean isActive = true;

    @Column(name = "LastUsedDate")
    private LocalDateTime lastUsedDate = LocalDateTime.now();

    // Constructors
    public DeviceTokens() {
        super();
    }

    public DeviceTokens(NotificationEnums.SubscriberType ownerType, String ownerId, 
                       String deviceToken, NotificationEnums.DeviceType deviceType) {
        super();
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        this.deviceToken = deviceToken;
        this.deviceType = deviceType;
    }

    // Helper methods
    public boolean isUserDevice() {
        return NotificationEnums.SubscriberType.User.equals(this.ownerType);
    }

    public boolean isStakeholderDevice() {
        return NotificationEnums.SubscriberType.Stakeholder.equals(this.ownerType);
    }

    public void updateLastUsed() {
        this.lastUsedDate = LocalDateTime.now();
    }

    // Getters and Setters
    public NotificationEnums.SubscriberType getOwnerType() {
        return ownerType;
    }

    public void setOwnerType(NotificationEnums.SubscriberType ownerType) {
        this.ownerType = ownerType;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getDeviceToken() {
        return deviceToken;
    }

    public void setDeviceToken(String deviceToken) {
        this.deviceToken = deviceToken;
    }

    public NotificationEnums.DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(NotificationEnums.DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getLastUsedDate() {
        return lastUsedDate;
    }

    public void setLastUsedDate(LocalDateTime lastUsedDate) {
        this.lastUsedDate = lastUsedDate;
    }
}