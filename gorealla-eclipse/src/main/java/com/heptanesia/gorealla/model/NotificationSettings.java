package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "NotificationSettings", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"UserId", "NotificationType"})
       },
       indexes = {
           @Index(name = "idx_NotificationSettings_UserId", columnList = "UserId"),
           @Index(name = "idx_NotificationSettings_NotificationType", columnList = "NotificationType"),
           @Index(name = "idx_NotificationSettings_ActiveFlag", columnList = "ActiveFlag")
       })
public class NotificationSettings {
    
    @Id
    @Column(name = "RecCode", length = 36, nullable = false)
    private String recCode;
    
    @Column(name = "UserId", length = 36, nullable = false)
    private String userId;
    
    @Column(name = "NotificationType", length = 50, nullable = false)
    private String notificationType;
    
    @Column(name = "Enabled", nullable = false)
    private Boolean enabled = true;
    
    @Column(name = "EmailEnabled", nullable = false)
    private Boolean emailEnabled = true;
    
    @Column(name = "SmsEnabled", nullable = false)
    private Boolean smsEnabled = false;
    
    @Column(name = "PushEnabled", nullable = false)
    private Boolean pushEnabled = true;
    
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
    public NotificationSettings() {}
    
    public NotificationSettings(String userId, String notificationType) {
        this.userId = userId;
        this.notificationType = notificationType;
        this.enabled = true;
        this.emailEnabled = true;
        this.smsEnabled = false;
        this.pushEnabled = true;
        this.activeFlag = true;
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
    
    public String getNotificationType() {
        return notificationType;
    }
    
    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
    
    public Boolean getEmailEnabled() {
        return emailEnabled;
    }
    
    public void setEmailEnabled(Boolean emailEnabled) {
        this.emailEnabled = emailEnabled;
    }
    
    public Boolean getSmsEnabled() {
        return smsEnabled;
    }
    
    public void setSmsEnabled(Boolean smsEnabled) {
        this.smsEnabled = smsEnabled;
    }
    
    public Boolean getPushEnabled() {
        return pushEnabled;
    }
    
    public void setPushEnabled(Boolean pushEnabled) {
        this.pushEnabled = pushEnabled;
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
        return "NotificationSettings{" +
                "recCode='" + recCode + '\'' +
                ", userId='" + userId + '\'' +
                ", notificationType='" + notificationType + '\'' +
                ", enabled=" + enabled +
                ", emailEnabled=" + emailEnabled +
                ", smsEnabled=" + smsEnabled +
                ", pushEnabled=" + pushEnabled +
                '}';
    }
}