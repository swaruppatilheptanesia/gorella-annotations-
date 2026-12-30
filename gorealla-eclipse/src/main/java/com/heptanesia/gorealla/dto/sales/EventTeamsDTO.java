package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventTeamsDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event ID is required")
    private String eventId;
    
    private String eventName;
    
    @NotBlank(message = "Member type is required")
    @Size(max = 20, message = "Member type must not exceed 20 characters")
    private String memberType;
    
    private String userId;
    private String userName;
    
    private String externalPersonId;
    private String externalPersonName;
    
    @NotBlank(message = "Event role is required")
    @Size(max = 50, message = "Event role must not exceed 50 characters")
    private String eventRole;
    
    @NotNull(message = "Assignment date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate assignmentDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate removedDate;
    
    private Boolean isActive;
    
    private String assignmentNotes;
    
    private Integer targetLeads;
    
    @Size(max = 20, message = "Target quality must not exceed 20 characters")
    private String targetQuality;
    
    // Audit fields
    private String insertUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime insertDate;
    
    private String deviceId;
    private String ipAddress;
    private Boolean activeFlag;
    private String updateUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateDate;
    
    // Constructors
    public EventTeamsDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public String getEventName() {
        return eventName;
    }
    
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    
    public String getMemberType() {
        return memberType;
    }
    
    public void setMemberType(String memberType) {
        this.memberType = memberType;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getExternalPersonId() {
        return externalPersonId;
    }
    
    public void setExternalPersonId(String externalPersonId) {
        this.externalPersonId = externalPersonId;
    }
    
    public String getExternalPersonName() {
        return externalPersonName;
    }
    
    public void setExternalPersonName(String externalPersonName) {
        this.externalPersonName = externalPersonName;
    }
    
    public String getEventRole() {
        return eventRole;
    }
    
    public void setEventRole(String eventRole) {
        this.eventRole = eventRole;
    }
    
    public LocalDate getAssignmentDate() {
        return assignmentDate;
    }
    
    public void setAssignmentDate(LocalDate assignmentDate) {
        this.assignmentDate = assignmentDate;
    }
    
    public LocalDate getRemovedDate() {
        return removedDate;
    }
    
    public void setRemovedDate(LocalDate removedDate) {
        this.removedDate = removedDate;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public String getAssignmentNotes() {
        return assignmentNotes;
    }
    
    public void setAssignmentNotes(String assignmentNotes) {
        this.assignmentNotes = assignmentNotes;
    }
    
    public Integer getTargetLeads() {
        return targetLeads;
    }
    
    public void setTargetLeads(Integer targetLeads) {
        this.targetLeads = targetLeads;
    }
    
    public String getTargetQuality() {
        return targetQuality;
    }
    
    public void setTargetQuality(String targetQuality) {
        this.targetQuality = targetQuality;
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
