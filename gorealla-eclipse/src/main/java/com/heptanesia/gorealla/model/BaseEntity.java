package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@MappedSuperclass
@EntityListeners({AuditingEntityListener.class, BaseEntityListener.class})
public abstract class BaseEntity {
    
    @Id
    @Column(name = "RecCode", length = 36, nullable = false)
    private String recCode;
    
    @CreatedBy
    @Column(name = "InsertUser", length = 36, nullable = false, updatable = false)
    private String insertUser;
    
    @CreatedDate
    @Column(name = "InsertDate", nullable = false, updatable = false)
    private LocalDateTime insertDate;
    
    @Column(name = "DeviceId", length = 100)
    private String deviceId;
    
    @Column(name = "IpAddress", length = 50)
    private String ipAddress;
    
    @Column(name = "ActiveFlag", nullable = false)
    private Boolean activeFlag = true;
    
    @LastModifiedBy
    @Column(name = "UpdateUser", length = 36)
    private String updateUser;
    
    @LastModifiedDate
    @Column(name = "UpdateDate")
    private LocalDateTime updateDate;
    
    @PrePersist
    protected void onCreate() {
        if (this.recCode == null) {
            this.recCode = java.util.UUID.randomUUID().toString();
        }
        if (this.activeFlag == null) {
            this.activeFlag = true;
        }
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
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
}