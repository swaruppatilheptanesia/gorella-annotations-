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
public class TeamMemberPerformanceDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event ID is required")
    private String eventId;
    
    private String eventName;
    
    @NotBlank(message = "Event team ID is required")
    private String eventTeamId;
    
    private String teamMemberName;
    
    @NotBlank(message = "Period type is required")
    @Size(max = 20, message = "Period type must not exceed 20 characters")
    private String periodType;
    
    @NotNull(message = "Period start date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate periodStartDate;
    
    @NotNull(message = "Period end date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate periodEndDate;
    
    private Integer totalLeadsAssigned;
    private Integer totalLeadsContacted;
    private Integer hotLeads;
    private Integer warmLeads;
    private Integer coldLeads;
    private Integer qualifiedLeads;
    private Integer convertedLeads;
    
    private BigDecimal contactRate;
    private BigDecimal hotLeadRate;
    private BigDecimal qualificationRate;
    private BigDecimal conversionRate;
    
    private Integer totalInteractions;
    private Integer averageInteractionDuration;
    private Integer totalInteractionTime;
    private Integer completedInteractions;
    private Integer abandonedInteractions;
    
    private BigDecimal averageChecklistCompletion;
    private Integer mandatoryQuestionsMissed;
    private BigDecimal averageQuestionsAnswered;
    
    private BigDecimal averageLeadQualityScore;
    private Integer highQualityInteractions;
    private Integer mediaUploadCount;
    private Integer notesCreatedCount;
    
    private Integer averageTimeToFirstContact;
    private Integer averageTimeToComplete;
    private BigDecimal activeHoursLogged;
    
    private Integer rankInEvent;
    
    @Size(max = 20, message = "Performance rating must not exceed 20 characters")
    private String performanceRating;
    
    private Integer targetLeads;
    private Integer leadsVariance;
    private BigDecimal targetQualityScore;
    private BigDecimal qualityScoreVariance;
    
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
    public TeamMemberPerformanceDTO() {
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
    
    public String getEventTeamId() {
        return eventTeamId;
    }
    
    public void setEventTeamId(String eventTeamId) {
        this.eventTeamId = eventTeamId;
    }
    
    public String getTeamMemberName() {
        return teamMemberName;
    }
    
    public void setTeamMemberName(String teamMemberName) {
        this.teamMemberName = teamMemberName;
    }
    
    public String getPeriodType() {
        return periodType;
    }
    
    public void setPeriodType(String periodType) {
        this.periodType = periodType;
    }
    
    public LocalDate getPeriodStartDate() {
        return periodStartDate;
    }
    
    public void setPeriodStartDate(LocalDate periodStartDate) {
        this.periodStartDate = periodStartDate;
    }
    
    public LocalDate getPeriodEndDate() {
        return periodEndDate;
    }
    
    public void setPeriodEndDate(LocalDate periodEndDate) {
        this.periodEndDate = periodEndDate;
    }
    
    public Integer getTotalLeadsAssigned() {
        return totalLeadsAssigned;
    }
    
    public void setTotalLeadsAssigned(Integer totalLeadsAssigned) {
        this.totalLeadsAssigned = totalLeadsAssigned;
    }
    
    public Integer getTotalLeadsContacted() {
        return totalLeadsContacted;
    }
    
    public void setTotalLeadsContacted(Integer totalLeadsContacted) {
        this.totalLeadsContacted = totalLeadsContacted;
    }
    
    public Integer getHotLeads() {
        return hotLeads;
    }
    
    public void setHotLeads(Integer hotLeads) {
        this.hotLeads = hotLeads;
    }
    
    public Integer getWarmLeads() {
        return warmLeads;
    }
    
    public void setWarmLeads(Integer warmLeads) {
        this.warmLeads = warmLeads;
    }
    
    public Integer getColdLeads() {
        return coldLeads;
    }
    
    public void setColdLeads(Integer coldLeads) {
        this.coldLeads = coldLeads;
    }
    
    public Integer getQualifiedLeads() {
        return qualifiedLeads;
    }
    
    public void setQualifiedLeads(Integer qualifiedLeads) {
        this.qualifiedLeads = qualifiedLeads;
    }
    
    public Integer getConvertedLeads() {
        return convertedLeads;
    }
    
    public void setConvertedLeads(Integer convertedLeads) {
        this.convertedLeads = convertedLeads;
    }
    
    public BigDecimal getContactRate() {
        return contactRate;
    }
    
    public void setContactRate(BigDecimal contactRate) {
        this.contactRate = contactRate;
    }
    
    public BigDecimal getHotLeadRate() {
        return hotLeadRate;
    }
    
    public void setHotLeadRate(BigDecimal hotLeadRate) {
        this.hotLeadRate = hotLeadRate;
    }
    
    public BigDecimal getQualificationRate() {
        return qualificationRate;
    }
    
    public void setQualificationRate(BigDecimal qualificationRate) {
        this.qualificationRate = qualificationRate;
    }
    
    public BigDecimal getConversionRate() {
        return conversionRate;
    }
    
    public void setConversionRate(BigDecimal conversionRate) {
        this.conversionRate = conversionRate;
    }
    
    public Integer getTotalInteractions() {
        return totalInteractions;
    }
    
    public void setTotalInteractions(Integer totalInteractions) {
        this.totalInteractions = totalInteractions;
    }
    
    public Integer getAverageInteractionDuration() {
        return averageInteractionDuration;
    }
    
    public void setAverageInteractionDuration(Integer averageInteractionDuration) {
        this.averageInteractionDuration = averageInteractionDuration;
    }
    
    public Integer getTotalInteractionTime() {
        return totalInteractionTime;
    }
    
    public void setTotalInteractionTime(Integer totalInteractionTime) {
        this.totalInteractionTime = totalInteractionTime;
    }
    
    public Integer getCompletedInteractions() {
        return completedInteractions;
    }
    
    public void setCompletedInteractions(Integer completedInteractions) {
        this.completedInteractions = completedInteractions;
    }
    
    public Integer getAbandonedInteractions() {
        return abandonedInteractions;
    }
    
    public void setAbandonedInteractions(Integer abandonedInteractions) {
        this.abandonedInteractions = abandonedInteractions;
    }
    
    public BigDecimal getAverageChecklistCompletion() {
        return averageChecklistCompletion;
    }
    
    public void setAverageChecklistCompletion(BigDecimal averageChecklistCompletion) {
        this.averageChecklistCompletion = averageChecklistCompletion;
    }
    
    public Integer getMandatoryQuestionsMissed() {
        return mandatoryQuestionsMissed;
    }
    
    public void setMandatoryQuestionsMissed(Integer mandatoryQuestionsMissed) {
        this.mandatoryQuestionsMissed = mandatoryQuestionsMissed;
    }
    
    public BigDecimal getAverageQuestionsAnswered() {
        return averageQuestionsAnswered;
    }
    
    public void setAverageQuestionsAnswered(BigDecimal averageQuestionsAnswered) {
        this.averageQuestionsAnswered = averageQuestionsAnswered;
    }
    
    public BigDecimal getAverageLeadQualityScore() {
        return averageLeadQualityScore;
    }
    
    public void setAverageLeadQualityScore(BigDecimal averageLeadQualityScore) {
        this.averageLeadQualityScore = averageLeadQualityScore;
    }
    
    public Integer getHighQualityInteractions() {
        return highQualityInteractions;
    }
    
    public void setHighQualityInteractions(Integer highQualityInteractions) {
        this.highQualityInteractions = highQualityInteractions;
    }
    
    public Integer getMediaUploadCount() {
        return mediaUploadCount;
    }
    
    public void setMediaUploadCount(Integer mediaUploadCount) {
        this.mediaUploadCount = mediaUploadCount;
    }
    
    public Integer getNotesCreatedCount() {
        return notesCreatedCount;
    }
    
    public void setNotesCreatedCount(Integer notesCreatedCount) {
        this.notesCreatedCount = notesCreatedCount;
    }
    
    public Integer getAverageTimeToFirstContact() {
        return averageTimeToFirstContact;
    }
    
    public void setAverageTimeToFirstContact(Integer averageTimeToFirstContact) {
        this.averageTimeToFirstContact = averageTimeToFirstContact;
    }
    
    public Integer getAverageTimeToComplete() {
        return averageTimeToComplete;
    }
    
    public void setAverageTimeToComplete(Integer averageTimeToComplete) {
        this.averageTimeToComplete = averageTimeToComplete;
    }
    
    public BigDecimal getActiveHoursLogged() {
        return activeHoursLogged;
    }
    
    public void setActiveHoursLogged(BigDecimal activeHoursLogged) {
        this.activeHoursLogged = activeHoursLogged;
    }
    
    public Integer getRankInEvent() {
        return rankInEvent;
    }
    
    public void setRankInEvent(Integer rankInEvent) {
        this.rankInEvent = rankInEvent;
    }
    
    public String getPerformanceRating() {
        return performanceRating;
    }
    
    public void setPerformanceRating(String performanceRating) {
        this.performanceRating = performanceRating;
    }
    
    public Integer getTargetLeads() {
        return targetLeads;
    }
    
    public void setTargetLeads(Integer targetLeads) {
        this.targetLeads = targetLeads;
    }
    
    public Integer getLeadsVariance() {
        return leadsVariance;
    }
    
    public void setLeadsVariance(Integer leadsVariance) {
        this.leadsVariance = leadsVariance;
    }
    
    public BigDecimal getTargetQualityScore() {
        return targetQualityScore;
    }
    
    public void setTargetQualityScore(BigDecimal targetQualityScore) {
        this.targetQualityScore = targetQualityScore;
    }
    
    public BigDecimal getQualityScoreVariance() {
        return qualityScoreVariance;
    }
    
    public void setQualityScoreVariance(BigDecimal qualityScoreVariance) {
        this.qualityScoreVariance = qualityScoreVariance;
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
