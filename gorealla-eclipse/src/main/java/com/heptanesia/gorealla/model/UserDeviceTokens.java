package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "UserDeviceTokens",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"UserId", "DeviceToken"})
       },
       indexes = {
           @Index(name = "idx_UserDeviceTokens_UserId", columnList = "UserId"),
           @Index(name = "idx_UserDeviceTokens_DeviceToken", columnList = "DeviceToken"),
           @Index(name = "idx_UserDeviceTokens_DeviceType", columnList = "DeviceType"),
           @Index(name = "idx_UserDeviceTokens_ActiveFlag", columnList = "ActiveFlag"),
           @Index(name = "idx_UserDeviceTokens_LastUsed", columnList = "LastUsed")
       })
public class UserDeviceTokens {
    
    @Id
    @Column(name = "RecCode", length = 36, nullable = false)
    private String recCode;
    
    @Column(name = "UserId", length = 36, nullable = false)
    private String userId;
    
    @Column(name = "DeviceToken", length = 255, nullable = false)
    private String deviceToken;
    
    @Column(name = "DeviceType", length = 20, nullable = false)
    private String deviceType; // iOS, Android, Web
    
    @Column(name = "DeviceModel", length = 100)
    private String deviceModel;
    
    @Column(name = "DeviceVersion", length = 50)
    private String deviceVersion;
    
    @Column(name = "AppVersion", length = 20)
    private String appVersion;
    
    @Column(name = "RegisteredDate", nullable = false)
    private LocalDateTime registeredDate;
    
    @Column(name = "LastUsed", nullable = false)
    private LocalDateTime lastUsed;
    
    @Column(name = "IsPrimary", nullable = false)
    private Boolean isPrimary = false;
    
    // Standard audit fields following project pattern
    @Column(name = "InsertUser", length = 36)
    private String insertUser;
    
    @Column(name = "InsertDate")
    private LocalDateTime insertDate;
    
    @Column(name = "DeviceId", length = 100)
    private String deviceId;
    
    @Column(name = "IpAddress", length = 50)
    private String ipAddress;
    
    @Column(name = "ActiveFlag", nullable = false)
    private Boolean activeFlag = true;
    
    @Column(name = "UpdateUser", length = 36)
    private String updateUser;
    
    @Column(name = "UpdateDate")
    private LocalDateTime updateDate;
    
    // Constructors
    public UserDeviceTokens() {}
    
    public UserDeviceTokens(String userId, String deviceToken, String deviceType) {
        this.userId = userId;
        this.deviceToken = deviceToken;
        this.deviceType = deviceType;
        this.registeredDate = LocalDateTime.now();
        this.lastUsed = LocalDateTime.now();
        this.activeFlag = true;
        this.isPrimary = false;
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getDeviceToken() {
        return deviceToken;
    }
    
    public void setDeviceToken(String deviceToken) {
        this.deviceToken = deviceToken;
    }
    
    public String getDeviceType() {
        return deviceType;
    }
    
    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }
    
    public String getDeviceModel() {
        return deviceModel;
    }
    
    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }
    
    public String getDeviceVersion() {
        return deviceVersion;
    }
    
    public void setDeviceVersion(String deviceVersion) {
        this.deviceVersion = deviceVersion;
    }
    
    public String getAppVersion() {
        return appVersion;
    }
    
    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }
    
    public LocalDateTime getRegisteredDate() {
        return registeredDate;
    }
    
    public void setRegisteredDate(LocalDateTime registeredDate) {
        this.registeredDate = registeredDate;
    }
    
    public LocalDateTime getLastUsed() {
        return lastUsed;
    }
    
    public void setLastUsed(LocalDateTime lastUsed) {
        this.lastUsed = lastUsed;
    }
    
    public Boolean getIsPrimary() {
        return isPrimary;
    }
    
    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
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
    
    @Override
    public String toString() {
        return "UserDeviceTokens{" +
                "recCode='" + recCode + '\'' +
                ", userId='" + userId + '\'' +
                ", deviceType='" + deviceType + '\'' +
                ", deviceModel='" + deviceModel + '\'' +
                ", registeredDate=" + registeredDate +
                ", lastUsed=" + lastUsed +
                ", isPrimary=" + isPrimary +
                '}';
    }
}