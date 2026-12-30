package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadAnalysisDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event lead ID is required")
    private String eventLeadId;
    
    @NotNull(message = "Analysis version is required")
    private Integer analysisVersion;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime analysisTimestamp;
    
    @Size(max = 20, message = "Previous temperature category must not exceed 20 characters")
    private String previousTemperatureCategory;
    
    @NotBlank(message = "Current temperature category is required")
    @Size(max = 20, message = "Current temperature category must not exceed 20 characters")
    private String currentTemperatureCategory;
    
    private BigDecimal previousTemperatureScore;
    
    @NotNull(message = "Current temperature score is required")
    private BigDecimal currentTemperatureScore;
    
    private BigDecimal checklistScore;
    
    private BigDecimal conversationScore;
    
    private BigDecimal notesScore;
    
    private BigDecimal behavioralScore;
    
    private BigDecimal weightedScore;
    
    private BigDecimal aiConfidenceLevel;
    
    private String keyPositiveSignals;
    
    private String keyNegativeSignals;
    
    @Size(max = 20, message = "Buying intent must not exceed 20 characters")
    private String buyingIntent;
    
    @Size(max = 20, message = "Decision maker likelihood must not exceed 20 characters")
    private String decisionMakerLikelihood;
    
    private String aiRecommendedActions;
    
    private BigDecimal predictedConversionProbability;
    
    private BigDecimal estimatedDealValue;
    
    @Size(max = 50, message = "Estimated closing timeline must not exceed 50 characters")
    private String estimatedClosingTimeline;
    
    @Size(max = 50, message = "Triggered by must not exceed 50 characters")
    private String triggeredBy;
    
    private String triggerDetails;
    
    private Integer processingDuration;
    
    @Size(max = 50, message = "AI model version must not exceed 50 characters")
    private String aiModelVersion;
    
    private Integer dataPointsAnalyzed;
    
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
    public LeadAnalysisDTO() {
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
    
    public Integer getAnalysisVersion() {
        return analysisVersion;
    }
    
    public void setAnalysisVersion(Integer analysisVersion) {
        this.analysisVersion = analysisVersion;
    }
    
    public LocalDateTime getAnalysisTimestamp() {
        return analysisTimestamp;
    }
    
    public void setAnalysisTimestamp(LocalDateTime analysisTimestamp) {
        this.analysisTimestamp = analysisTimestamp;
    }
    
    public String getPreviousTemperatureCategory() {
        return previousTemperatureCategory;
    }
    
    public void setPreviousTemperatureCategory(String previousTemperatureCategory) {
        this.previousTemperatureCategory = previousTemperatureCategory;
    }
    
    public String getCurrentTemperatureCategory() {
        return currentTemperatureCategory;
    }
    
    public void setCurrentTemperatureCategory(String currentTemperatureCategory) {
        this.currentTemperatureCategory = currentTemperatureCategory;
    }
    
    public BigDecimal getPreviousTemperatureScore() {
        return previousTemperatureScore;
    }
    
    public void setPreviousTemperatureScore(BigDecimal previousTemperatureScore) {
        this.previousTemperatureScore = previousTemperatureScore;
    }
    
    public BigDecimal getCurrentTemperatureScore() {
        return currentTemperatureScore;
    }
    
    public void setCurrentTemperatureScore(BigDecimal currentTemperatureScore) {
        this.currentTemperatureScore = currentTemperatureScore;
    }
    
    public BigDecimal getChecklistScore() {
        return checklistScore;
    }
    
    public void setChecklistScore(BigDecimal checklistScore) {
        this.checklistScore = checklistScore;
    }
    
    public BigDecimal getConversationScore() {
        return conversationScore;
    }
    
    public void setConversationScore(BigDecimal conversationScore) {
        this.conversationScore = conversationScore;
    }
    
    public BigDecimal getNotesScore() {
        return notesScore;
    }
    
    public void setNotesScore(BigDecimal notesScore) {
        this.notesScore = notesScore;
    }
    
    public BigDecimal getBehavioralScore() {
        return behavioralScore;
    }
    
    public void setBehavioralScore(BigDecimal behavioralScore) {
        this.behavioralScore = behavioralScore;
    }
    
    public BigDecimal getWeightedScore() {
        return weightedScore;
    }
    
    public void setWeightedScore(BigDecimal weightedScore) {
        this.weightedScore = weightedScore;
    }
    
    public BigDecimal getAiConfidenceLevel() {
        return aiConfidenceLevel;
    }
    
    public void setAiConfidenceLevel(BigDecimal aiConfidenceLevel) {
        this.aiConfidenceLevel = aiConfidenceLevel;
    }
    
    public String getKeyPositiveSignals() {
        return keyPositiveSignals;
    }
    
    public void setKeyPositiveSignals(String keyPositiveSignals) {
        this.keyPositiveSignals = keyPositiveSignals;
    }
    
    public String getKeyNegativeSignals() {
        return keyNegativeSignals;
    }
    
    public void setKeyNegativeSignals(String keyNegativeSignals) {
        this.keyNegativeSignals = keyNegativeSignals;
    }
    
    public String getBuyingIntent() {
        return buyingIntent;
    }
    
    public void setBuyingIntent(String buyingIntent) {
        this.buyingIntent = buyingIntent;
    }
    
    public String getDecisionMakerLikelihood() {
        return decisionMakerLikelihood;
    }
    
    public void setDecisionMakerLikelihood(String decisionMakerLikelihood) {
        this.decisionMakerLikelihood = decisionMakerLikelihood;
    }
    
    public String getAiRecommendedActions() {
        return aiRecommendedActions;
    }
    
    public void setAiRecommendedActions(String aiRecommendedActions) {
        this.aiRecommendedActions = aiRecommendedActions;
    }
    
    public BigDecimal getPredictedConversionProbability() {
        return predictedConversionProbability;
    }
    
    public void setPredictedConversionProbability(BigDecimal predictedConversionProbability) {
        this.predictedConversionProbability = predictedConversionProbability;
    }
    
    public BigDecimal getEstimatedDealValue() {
        return estimatedDealValue;
    }
    
    public void setEstimatedDealValue(BigDecimal estimatedDealValue) {
        this.estimatedDealValue = estimatedDealValue;
    }
    
    public String getEstimatedClosingTimeline() {
        return estimatedClosingTimeline;
    }
    
    public void setEstimatedClosingTimeline(String estimatedClosingTimeline) {
        this.estimatedClosingTimeline = estimatedClosingTimeline;
    }
    
    public String getTriggeredBy() {
        return triggeredBy;
    }
    
    public void setTriggeredBy(String triggeredBy) {
        this.triggeredBy = triggeredBy;
    }
    
    public String getTriggerDetails() {
        return triggerDetails;
    }
    
    public void setTriggerDetails(String triggerDetails) {
        this.triggerDetails = triggerDetails;
    }
    
    public Integer getProcessingDuration() {
        return processingDuration;
    }
    
    public void setProcessingDuration(Integer processingDuration) {
        this.processingDuration = processingDuration;
    }
    
    public String getAiModelVersion() {
        return aiModelVersion;
    }
    
    public void setAiModelVersion(String aiModelVersion) {
        this.aiModelVersion = aiModelVersion;
    }
    
    public Integer getDataPointsAnalyzed() {
        return dataPointsAnalyzed;
    }
    
    public void setDataPointsAnalyzed(Integer dataPointsAnalyzed) {
        this.dataPointsAnalyzed = dataPointsAnalyzed;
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
