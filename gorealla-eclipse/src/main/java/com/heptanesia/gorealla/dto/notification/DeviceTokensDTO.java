package com.heptanesia.gorealla.dto.notification;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.heptanesia.gorealla.model.NotificationEnums;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeviceTokensDTO extends BaseDTO {
    
    @NotBlank(message = "Device token is required")
    @Size(max = 500, message = "Device token must not exceed 500 characters")
    private String deviceToken;
    
    @NotNull(message = "Owner type is required")
    private NotificationEnums.SubscriberType ownerType;
    
    @NotBlank(message = "Owner ID is required")
    @Size(max = 36, message = "Owner ID must not exceed 36 characters")
    private String ownerId;
    
    @NotNull(message = "Device type is required")
    private NotificationEnums.DeviceType deviceType;
    
    @Size(max = 100, message = "Device name must not exceed 100 characters")
    private String deviceName;
    
    @Size(max = 50, message = "App version must not exceed 50 characters")
    private String appVersion;
    
    private Boolean isActive = true;
    
    private LocalDateTime registrationDate;
    private LocalDateTime lastUsedDate;
    private LocalDateTime expiryDate;
    
    // NEW: Customer context fields
    private String customerId;
    private String customerName;
    private String deploymentUrl;
    private String environment;
    
    // Metadata for additional device information
    private String metadata;
    
 // Display fields (for response)
    private String ownerName;
    private String ownerEmail;
    private boolean isCurrentDevice = false;
    
    // Constructors
    public DeviceTokensDTO() {
        super();
    }
    
    // Getters and Setters
    public String getDeviceToken() {
        return deviceToken;
    }
    
    public void setDeviceToken(String deviceToken) {
        this.deviceToken = deviceToken;
    }
    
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
    
    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }
    
    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }
    
    public String getOwnerName() {
        return ownerName;
    }
    
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }
    
    public String getOwnerEmail() {
        return ownerEmail;
    }
    
    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }
    
    public boolean isCurrentDevice() {
        return isCurrentDevice;
    }
    
    public void setCurrentDevice(boolean currentDevice) {
        isCurrentDevice = currentDevice;
    }
    
    public LocalDateTime getLastUsedDate() {
        return lastUsedDate;
    }
    
    public void setLastUsedDate(LocalDateTime lastUsedDate) {
        this.lastUsedDate = lastUsedDate;
    }
    
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }
    
    // NEW: Customer context getters and setters
    public String getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public String getDeploymentUrl() {
        return deploymentUrl;
    }
    
    public void setDeploymentUrl(String deploymentUrl) {
        this.deploymentUrl = deploymentUrl;
    }
    
    public String getEnvironment() {
        return environment;
    }
    
    public void setEnvironment(String environment) {
        this.environment = environment;
    }
    
    @Override
    public String toString() {
        return String.format("DeviceTokensDTO{deviceType=%s, ownerType=%s, ownerId='%s', isActive=%s, customerId='%s'}", 
                           deviceType, ownerType, ownerId, isActive, customerId);
    }
}