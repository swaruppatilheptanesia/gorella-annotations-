package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class InteractionMetricsDTO {
    
    private String recCode;
    
    @NotBlank(message = "Interaction ID is required")
    private String interactionId;
    
    @NotBlank(message = "Event lead ID is required")
    private String eventLeadId;
    
    @NotNull(message = "Start timestamp is required")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTimestamp;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTimestamp;
    
    private Integer totalDuration;
    
    private Integer activeDuration;
    
    private Integer idleDuration;
    
    private Integer totalMessages;
    
    private Integer teamMemberMessages;
    
    private Integer chatBotMessages;
    
    private Integer averageResponseTime;
    
    private Integer totalQuestionsInChecklist;
    
    private Integer questionsAnswered;
    
    private Integer mandatoryQuestionsAsked;
    
    private Integer mandatoryQuestionsMissed;
    
    private Integer optionalQuestionsAsked;
    
    private BigDecimal completionPercentage;
    
    private Integer photosUploaded;
    
    private Integer audioNotesRecorded;
    
    private Integer textNotesCreated;
    
    private Integer contactCardsScanned;
    
    @Size(max = 20, message = "Interaction quality must not exceed 20 characters")
    private String interactionQuality;
    
    private BigDecimal qualityScore;
    
    private BigDecimal dataCompletenessScore;
    
    private Integer timeToFirstQuestion;
    
    private Integer averageTimePerQuestion;
    
    private BigDecimal questionAnswerRatio;
    
    private Integer interactionPauses;
    
    private Integer longestPauseDuration;
    
    private Integer deviceSwitches;
    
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
    public InteractionMetricsDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getInteractionId() {
        return interactionId;
    }
    
    public void setInteractionId(String interactionId) {
        this.interactionId = interactionId;
    }
    
    public String getEventLeadId() {
        return eventLeadId;
    }
    
    public void setEventLeadId(String eventLeadId) {
        this.eventLeadId = eventLeadId;
    }
    
    public LocalDateTime getStartTimestamp() {
        return startTimestamp;
    }
    
    public void setStartTimestamp(LocalDateTime startTimestamp) {
        this.startTimestamp = startTimestamp;
    }
    
    public LocalDateTime getEndTimestamp() {
        return endTimestamp;
    }
    
    public void setEndTimestamp(LocalDateTime endTimestamp) {
        this.endTimestamp = endTimestamp;
    }
    
    public Integer getTotalDuration() {
        return totalDuration;
    }
    
    public void setTotalDuration(Integer totalDuration) {
        this.totalDuration = totalDuration;
    }
    
    public Integer getActiveDuration() {
        return activeDuration;
    }
    
    public void setActiveDuration(Integer activeDuration) {
        this.activeDuration = activeDuration;
    }
    
    public Integer getIdleDuration() {
        return idleDuration;
    }
    
    public void setIdleDuration(Integer idleDuration) {
        this.idleDuration = idleDuration;
    }
    
    public Integer getTotalMessages() {
        return totalMessages;
    }
    
    public void setTotalMessages(Integer totalMessages) {
        this.totalMessages = totalMessages;
    }
    
    public Integer getTeamMemberMessages() {
        return teamMemberMessages;
    }
    
    public void setTeamMemberMessages(Integer teamMemberMessages) {
        this.teamMemberMessages = teamMemberMessages;
    }
    
    public Integer getChatBotMessages() {
        return chatBotMessages;
    }
    
    public void setChatBotMessages(Integer chatBotMessages) {
        this.chatBotMessages = chatBotMessages;
    }
    
    public Integer getAverageResponseTime() {
        return averageResponseTime;
    }
    
    public void setAverageResponseTime(Integer averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }
    
    public Integer getTotalQuestionsInChecklist() {
        return totalQuestionsInChecklist;
    }
    
    public void setTotalQuestionsInChecklist(Integer totalQuestionsInChecklist) {
        this.totalQuestionsInChecklist = totalQuestionsInChecklist;
    }
    
    public Integer getQuestionsAnswered() {
        return questionsAnswered;
    }
    
    public void setQuestionsAnswered(Integer questionsAnswered) {
        this.questionsAnswered = questionsAnswered;
    }
    
    public Integer getMandatoryQuestionsAsked() {
        return mandatoryQuestionsAsked;
    }
    
    public void setMandatoryQuestionsAsked(Integer mandatoryQuestionsAsked) {
        this.mandatoryQuestionsAsked = mandatoryQuestionsAsked;
    }
    
    public Integer getMandatoryQuestionsMissed() {
        return mandatoryQuestionsMissed;
    }
    
    public void setMandatoryQuestionsMissed(Integer mandatoryQuestionsMissed) {
        this.mandatoryQuestionsMissed = mandatoryQuestionsMissed;
    }
    
    public Integer getOptionalQuestionsAsked() {
        return optionalQuestionsAsked;
    }
    
    public void setOptionalQuestionsAsked(Integer optionalQuestionsAsked) {
        this.optionalQuestionsAsked = optionalQuestionsAsked;
    }
    
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public Integer getPhotosUploaded() {
        return photosUploaded;
    }
    
    public void setPhotosUploaded(Integer photosUploaded) {
        this.photosUploaded = photosUploaded;
    }
    
    public Integer getAudioNotesRecorded() {
        return audioNotesRecorded;
    }
    
    public void setAudioNotesRecorded(Integer audioNotesRecorded) {
        this.audioNotesRecorded = audioNotesRecorded;
    }
    
    public Integer getTextNotesCreated() {
        return textNotesCreated;
    }
    
    public void setTextNotesCreated(Integer textNotesCreated) {
        this.textNotesCreated = textNotesCreated;
    }
    
    public Integer getContactCardsScanned() {
        return contactCardsScanned;
    }
    
    public void setContactCardsScanned(Integer contactCardsScanned) {
        this.contactCardsScanned = contactCardsScanned;
    }
    
    public String getInteractionQuality() {
        return interactionQuality;
    }
    
    public void setInteractionQuality(String interactionQuality) {
        this.interactionQuality = interactionQuality;
    }
    
    public BigDecimal getQualityScore() {
        return qualityScore;
    }
    
    public void setQualityScore(BigDecimal qualityScore) {
        this.qualityScore = qualityScore;
    }
    
    public BigDecimal getDataCompletenessScore() {
        return dataCompletenessScore;
    }
    
    public void setDataCompletenessScore(BigDecimal dataCompletenessScore) {
        this.dataCompletenessScore = dataCompletenessScore;
    }
    
    public Integer getTimeToFirstQuestion() {
        return timeToFirstQuestion;
    }
    
    public void setTimeToFirstQuestion(Integer timeToFirstQuestion) {
        this.timeToFirstQuestion = timeToFirstQuestion;
    }
    
    public Integer getAverageTimePerQuestion() {
        return averageTimePerQuestion;
    }
    
    public void setAverageTimePerQuestion(Integer averageTimePerQuestion) {
        this.averageTimePerQuestion = averageTimePerQuestion;
    }
    
    public BigDecimal getQuestionAnswerRatio() {
        return questionAnswerRatio;
    }
    
    public void setQuestionAnswerRatio(BigDecimal questionAnswerRatio) {
        this.questionAnswerRatio = questionAnswerRatio;
    }
    
    public Integer getInteractionPauses() {
        return interactionPauses;
    }
    
    public void setInteractionPauses(Integer interactionPauses) {
        this.interactionPauses = interactionPauses;
    }
    
    public Integer getLongestPauseDuration() {
        return longestPauseDuration;
    }
    
    public void setLongestPauseDuration(Integer longestPauseDuration) {
        this.longestPauseDuration = longestPauseDuration;
    }
    
    public Integer getDeviceSwitches() {
        return deviceSwitches;
    }
    
    public void setDeviceSwitches(Integer deviceSwitches) {
        this.deviceSwitches = deviceSwitches;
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
