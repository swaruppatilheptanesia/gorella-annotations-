package com.heptanesia.gorealla.dto.notification;

import java.time.LocalDateTime;

public class NotificationSettingsDTO {
    
    private String recCode;
    private String userId;
    private String notificationType;
    private Boolean enabled;
    private Boolean emailEnabled;
    private Boolean smsEnabled;
    private Boolean pushEnabled;
    private LocalDateTime insertDate;
    private LocalDateTime updateDate;
    
    // Constructors
    public NotificationSettingsDTO() {}
    
    public NotificationSettingsDTO(String userId, String notificationType) {
        this.userId = userId;
        this.notificationType = notificationType;
        this.enabled = true;
        this.emailEnabled = true;
        this.smsEnabled = false;
        this.pushEnabled = true;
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
    
    public LocalDateTime getInsertDate() {
        return insertDate;
    }
    
    public void setInsertDate(LocalDateTime insertDate) {
        this.insertDate = insertDate;
    }
    
    public LocalDateTime getUpdateDate() {
        return updateDate;
    }
    
    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }
    
    @Override
    public String toString() {
        return "NotificationSettingsDTO{" +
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

