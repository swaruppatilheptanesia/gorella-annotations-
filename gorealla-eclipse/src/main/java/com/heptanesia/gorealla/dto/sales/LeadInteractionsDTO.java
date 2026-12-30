package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadInteractionsDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event lead ID is required")
    private String eventLeadId;
    
    private String leadName;
    private String eventName;
    
    @Size(max = 50, message = "Interaction type must not exceed 50 characters")
    private String interactionType;
    
    @Size(max = 20, message = "Interaction status must not exceed 20 characters")
    private String interactionStatus;
    
    @NotBlank(message = "Team member type is required")
    @Size(max = 20, message = "Team member type must not exceed 20 characters")
    private String teamMemberType;
    
    private String userId;
    private String userName;
    
    private String externalPersonId;
    private String externalPersonName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    private Integer duration;
    
    private Integer messageCount;
    
    private Integer questionsAsked;
    
    private Integer questionsAnswered;
    
    private Integer mediaUploaded;
    
    private Integer audioNotesCount;
    
    @Size(max = 20, message = "Completion quality must not exceed 20 characters")
    private String completionQuality;
    
    private Integer missedMandatoryQuestions;
    
    @Size(max = 200, message = "Interaction location must not exceed 200 characters")
    private String interactionLocation;
    
    @Size(max = 50, message = "Device type must not exceed 50 characters")
    private String deviceType;
    
    private String interactionNotes;
    
    /**
     * SummaryHistory as JSON string
     * Will be parsed/stored as array of summary objects
     */
    private String summaryHistory;
    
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
    public LeadInteractionsDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getEventLeadId() {
        return eventLeadId;
    }
    
    public void setEventLeadId(String eventLeadId) {
        this.eventLeadId = eventLeadId;
    }
    
    public String getLeadName() {
        return leadName;
    }
    
    public void setLeadName(String leadName) {
        this.leadName = leadName;
    }
    
    public String getEventName() {
        return eventName;
    }
    
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    
    public String getInteractionType() {
        return interactionType;
    }
    
    public void setInteractionType(String interactionType) {
        this.interactionType = interactionType;
    }
    
    public String getInteractionStatus() {
        return interactionStatus;
    }
    
    public void setInteractionStatus(String interactionStatus) {
        this.interactionStatus = interactionStatus;
    }
    
    public String getTeamMemberType() {
        return teamMemberType;
    }
    
    public void setTeamMemberType(String teamMemberType) {
        this.teamMemberType = teamMemberType;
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
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public Integer getDuration() {
        return duration;
    }
    
    public void setDuration(Integer duration) {
        this.duration = duration;
    }
    
    public Integer getMessageCount() {
        return messageCount;
    }
    
    public void setMessageCount(Integer messageCount) {
        this.messageCount = messageCount;
    }
    
    public Integer getQuestionsAsked() {
        return questionsAsked;
    }
    
    public void setQuestionsAsked(Integer questionsAsked) {
        this.questionsAsked = questionsAsked;
    }
    
    public Integer getQuestionsAnswered() {
        return questionsAnswered;
    }
    
    public void setQuestionsAnswered(Integer questionsAnswered) {
        this.questionsAnswered = questionsAnswered;
    }
    
    public Integer getMediaUploaded() {
        return mediaUploaded;
    }
    
    public void setMediaUploaded(Integer mediaUploaded) {
        this.mediaUploaded = mediaUploaded;
    }
    
    public Integer getAudioNotesCount() {
        return audioNotesCount;
    }
    
    public void setAudioNotesCount(Integer audioNotesCount) {
        this.audioNotesCount = audioNotesCount;
    }
    
    public String getCompletionQuality() {
        return completionQuality;
    }
    
    public void setCompletionQuality(String completionQuality) {
        this.completionQuality = completionQuality;
    }
    
    public Integer getMissedMandatoryQuestions() {
        return missedMandatoryQuestions;
    }
    
    public void setMissedMandatoryQuestions(Integer missedMandatoryQuestions) {
        this.missedMandatoryQuestions = missedMandatoryQuestions;
    }
    
    public String getInteractionLocation() {
        return interactionLocation;
    }
    
    public void setInteractionLocation(String interactionLocation) {
        this.interactionLocation = interactionLocation;
    }
    
    public String getDeviceType() {
        return deviceType;
    }
    
    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }
    
    public String getInteractionNotes() {
        return interactionNotes;
    }
    
    public void setInteractionNotes(String interactionNotes) {
        this.interactionNotes = interactionNotes;
    }
    
    public String getSummaryHistory() {
        return summaryHistory;
    }
    
    public void setSummaryHistory(String summaryHistory) {
        this.summaryHistory = summaryHistory;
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