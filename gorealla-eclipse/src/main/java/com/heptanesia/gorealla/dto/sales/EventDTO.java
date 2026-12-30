package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event name is required")
    @Size(max = 200, message = "Event name must not exceed 200 characters")
    private String eventName;
    
    private String eventDescription;
    
    @Size(max = 50, message = "Event type must not exceed 50 characters")
    private String eventType;
    
    private String linkedProjectId;
    private String linkedProjectName;
    
    @Size(max = 500, message = "Event location must not exceed 500 characters")
    private String eventLocation;
    
    private String venueDetails;
    
    @NotNull(message = "Start date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    @Size(max = 50, message = "Time zone must not exceed 50 characters")
    private String timeZone;
    
    @Size(max = 50, message = "Event status must not exceed 50 characters")
    private String eventStatus;
    
    private String eventManager;
    private String eventManagerName;
    
    private Boolean hasChecklist;
    
    private String checklistTemplateId;
    private String checklistTemplateName;
    
    private Boolean allowChecklistModification;
    
    @Size(max = 50, message = "Booth number must not exceed 50 characters")
    private String boothNumber;
    
    private Integer expectedFootfall;
    private Integer targetLeads;
    private BigDecimal eventBudget;
    private String eventTags;
    
    // Computed fields
    private Boolean isOngoing;
    private Boolean isUpcoming;
    private Boolean isCompleted;
    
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
    public EventDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getEventName() {
        return eventName;
    }
    
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    
    public String getEventDescription() {
        return eventDescription;
    }
    
    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }
    
    public String getEventType() {
        return eventType;
    }
    
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
    
    public String getLinkedProjectId() {
        return linkedProjectId;
    }
    
    public void setLinkedProjectId(String linkedProjectId) {
        this.linkedProjectId = linkedProjectId;
    }
    
    public String getLinkedProjectName() {
        return linkedProjectName;
    }
    
    public void setLinkedProjectName(String linkedProjectName) {
        this.linkedProjectName = linkedProjectName;
    }
    
    public String getEventLocation() {
        return eventLocation;
    }
    
    public void setEventLocation(String eventLocation) {
        this.eventLocation = eventLocation;
    }
    
    public String getVenueDetails() {
        return venueDetails;
    }
    
    public void setVenueDetails(String venueDetails) {
        this.venueDetails = venueDetails;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public String getTimeZone() {
        return timeZone;
    }
    
    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }
    
    public String getEventStatus() {
        return eventStatus;
    }
    
    public void setEventStatus(String eventStatus) {
        this.eventStatus = eventStatus;
    }
    
    public String getEventManager() {
        return eventManager;
    }
    
    public void setEventManager(String eventManager) {
        this.eventManager = eventManager;
    }
    
    public String getEventManagerName() {
        return eventManagerName;
    }
    
    public void setEventManagerName(String eventManagerName) {
        this.eventManagerName = eventManagerName;
    }
    
    public Boolean getHasChecklist() {
        return hasChecklist;
    }
    
    public void setHasChecklist(Boolean hasChecklist) {
        this.hasChecklist = hasChecklist;
    }
    
    public String getChecklistTemplateId() {
        return checklistTemplateId;
    }
    
    public void setChecklistTemplateId(String checklistTemplateId) {
        this.checklistTemplateId = checklistTemplateId;
    }
    
    public String getChecklistTemplateName() {
        return checklistTemplateName;
    }
    
    public void setChecklistTemplateName(String checklistTemplateName) {
        this.checklistTemplateName = checklistTemplateName;
    }
    
    public Boolean getAllowChecklistModification() {
        return allowChecklistModification;
    }
    
    public void setAllowChecklistModification(Boolean allowChecklistModification) {
        this.allowChecklistModification = allowChecklistModification;
    }
    
    public String getBoothNumber() {
        return boothNumber;
    }
    
    public void setBoothNumber(String boothNumber) {
        this.boothNumber = boothNumber;
    }
    
    public Integer getExpectedFootfall() {
        return expectedFootfall;
    }
    
    public void setExpectedFootfall(Integer expectedFootfall) {
        this.expectedFootfall = expectedFootfall;
    }
    
    public Integer getTargetLeads() {
        return targetLeads;
    }
    
    public void setTargetLeads(Integer targetLeads) {
        this.targetLeads = targetLeads;
    }
    
    public BigDecimal getEventBudget() {
        return eventBudget;
    }
    
    public void setEventBudget(BigDecimal eventBudget) {
        this.eventBudget = eventBudget;
    }
    
    public String getEventTags() {
        return eventTags;
    }
    
    public void setEventTags(String eventTags) {
        this.eventTags = eventTags;
    }
    
    public Boolean getIsOngoing() {
        return isOngoing;
    }
    
    public void setIsOngoing(Boolean isOngoing) {
        this.isOngoing = isOngoing;
    }
    
    public Boolean getIsUpcoming() {
        return isUpcoming;
    }
    
    public void setIsUpcoming(Boolean isUpcoming) {
        this.isUpcoming = isUpcoming;
    }
    
    public Boolean getIsCompleted() {
        return isCompleted;
    }
    
    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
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
