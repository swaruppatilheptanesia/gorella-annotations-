package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventLeadsDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event ID is required")
    private String eventId;
    
    private String eventName;
    
    @NotBlank(message = "Lead ID is required")
    private String leadId;
    
    private String leadName;
    private String leadEmail;
    private String leadMobile;
    private String leadCompany;
    
    @Size(max = 20, message = "Temperature category must not exceed 20 characters")
    private String temperatureCategory;
    
    private BigDecimal temperatureScore;
    
    @Size(max = 50, message = "Lead status must not exceed 50 characters")
    private String leadStatus;
    
    @Size(max = 20, message = "Lead priority must not exceed 20 characters")
    private String leadPriority;
    
    private String assignedTeamMemberId;
    private String assignedTeamMemberName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime assignmentDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime firstInteractionDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastInteractionDate;
    
    private Integer totalInteractions;
    
    private Integer totalDuration;
    
    private BigDecimal checklistCompletionPercentage;
    
    private Integer mandatoryQuestionsAnswered;
    
    private Integer totalQuestionsAnswered;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastAnalyzedDate;
    
    private Integer analysisVersion;
    
    private Boolean requiresReanalysis;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate nextFollowUpDate;
    
    private String followUpNotes;
    
    private String eventSpecificNotes;
    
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
    public EventLeadsDTO() {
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
    
    public String getLeadId() {
        return leadId;
    }
    
    public void setLeadId(String leadId) {
        this.leadId = leadId;
    }
    
    public String getLeadName() {
        return leadName;
    }
    
    public void setLeadName(String leadName) {
        this.leadName = leadName;
    }
    
    public String getLeadEmail() {
        return leadEmail;
    }
    
    public void setLeadEmail(String leadEmail) {
        this.leadEmail = leadEmail;
    }
    
    public String getLeadMobile() {
        return leadMobile;
    }
    
    public void setLeadMobile(String leadMobile) {
        this.leadMobile = leadMobile;
    }
    
    public String getLeadCompany() {
        return leadCompany;
    }
    
    public void setLeadCompany(String leadCompany) {
        this.leadCompany = leadCompany;
    }
    
    public String getTemperatureCategory() {
        return temperatureCategory;
    }
    
    public void setTemperatureCategory(String temperatureCategory) {
        this.temperatureCategory = temperatureCategory;
    }
    
    public BigDecimal getTemperatureScore() {
        return temperatureScore;
    }
    
    public void setTemperatureScore(BigDecimal temperatureScore) {
        this.temperatureScore = temperatureScore;
    }
    
    public String getLeadStatus() {
        return leadStatus;
    }
    
    public void setLeadStatus(String leadStatus) {
        this.leadStatus = leadStatus;
    }
    
    public String getLeadPriority() {
        return leadPriority;
    }
    
    public void setLeadPriority(String leadPriority) {
        this.leadPriority = leadPriority;
    }
    
    public String getAssignedTeamMemberId() {
        return assignedTeamMemberId;
    }
    
    public void setAssignedTeamMemberId(String assignedTeamMemberId) {
        this.assignedTeamMemberId = assignedTeamMemberId;
    }
    
    public String getAssignedTeamMemberName() {
        return assignedTeamMemberName;
    }
    
    public void setAssignedTeamMemberName(String assignedTeamMemberName) {
        this.assignedTeamMemberName = assignedTeamMemberName;
    }
    
    public LocalDateTime getAssignmentDate() {
        return assignmentDate;
    }
    
    public void setAssignmentDate(LocalDateTime assignmentDate) {
        this.assignmentDate = assignmentDate;
    }
    
    public LocalDateTime getFirstInteractionDate() {
        return firstInteractionDate;
    }
    
    public void setFirstInteractionDate(LocalDateTime firstInteractionDate) {
        this.firstInteractionDate = firstInteractionDate;
    }
    
    public LocalDateTime getLastInteractionDate() {
        return lastInteractionDate;
    }
    
    public void setLastInteractionDate(LocalDateTime lastInteractionDate) {
        this.lastInteractionDate = lastInteractionDate;
    }
    
    public Integer getTotalInteractions() {
        return totalInteractions;
    }
    
    public void setTotalInteractions(Integer totalInteractions) {
        this.totalInteractions = totalInteractions;
    }
    
    public Integer getTotalDuration() {
        return totalDuration;
    }
    
    public void setTotalDuration(Integer totalDuration) {
        this.totalDuration = totalDuration;
    }
    
    public BigDecimal getChecklistCompletionPercentage() {
        return checklistCompletionPercentage;
    }
    
    public void setChecklistCompletionPercentage(BigDecimal checklistCompletionPercentage) {
        this.checklistCompletionPercentage = checklistCompletionPercentage;
    }
    
    public Integer getMandatoryQuestionsAnswered() {
        return mandatoryQuestionsAnswered;
    }
    
    public void setMandatoryQuestionsAnswered(Integer mandatoryQuestionsAnswered) {
        this.mandatoryQuestionsAnswered = mandatoryQuestionsAnswered;
    }
    
    public Integer getTotalQuestionsAnswered() {
        return totalQuestionsAnswered;
    }
    
    public void setTotalQuestionsAnswered(Integer totalQuestionsAnswered) {
        this.totalQuestionsAnswered = totalQuestionsAnswered;
    }
    
    public LocalDateTime getLastAnalyzedDate() {
        return lastAnalyzedDate;
    }
    
    public void setLastAnalyzedDate(LocalDateTime lastAnalyzedDate) {
        this.lastAnalyzedDate = lastAnalyzedDate;
    }
    
    public Integer getAnalysisVersion() {
        return analysisVersion;
    }
    
    public void setAnalysisVersion(Integer analysisVersion) {
        this.analysisVersion = analysisVersion;
    }
    
    public Boolean getRequiresReanalysis() {
        return requiresReanalysis;
    }
    
    public void setRequiresReanalysis(Boolean requiresReanalysis) {
        this.requiresReanalysis = requiresReanalysis;
    }
    
    public LocalDate getNextFollowUpDate() {
        return nextFollowUpDate;
    }
    
    public void setNextFollowUpDate(LocalDate nextFollowUpDate) {
        this.nextFollowUpDate = nextFollowUpDate;
    }
    
    public String getFollowUpNotes() {
        return followUpNotes;
    }
    
    public void setFollowUpNotes(String followUpNotes) {
        this.followUpNotes = followUpNotes;
    }
    
    public String getEventSpecificNotes() {
        return eventSpecificNotes;
    }
    
    public void setEventSpecificNotes(String eventSpecificNotes) {
        this.eventSpecificNotes = eventSpecificNotes;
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
    