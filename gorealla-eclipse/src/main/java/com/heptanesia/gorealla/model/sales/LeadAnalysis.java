package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "LeadAnalysis",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_event_lead_version", columnNames = {"EventLeadId", "AnalysisVersion"})
    },
    indexes = {
        @Index(name = "idx_event_lead_analysis", columnList = "EventLeadId,AnalysisTimestamp"),
        @Index(name = "idx_temperature_scores", columnList = "CurrentTemperatureScore,CurrentTemperatureCategory"),
        @Index(name = "idx_buying_intent", columnList = "BuyingIntent,PredictedConversionProbability"),
        @Index(name = "idx_analysis_timestamp", columnList = "AnalysisTimestamp"),
        @Index(name = "idx_confidence_level", columnList = "AIConfidenceLevel")
    })
public class LeadAnalysis extends BaseEntity {
    
    @Column(name = "EventLeadId", length = 36, nullable = false)
    private String eventLeadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventLeadId", insertable = false, updatable = false)
    private EventLeads eventLead;
    
    @Column(name = "AnalysisVersion", nullable = false)
    private Integer analysisVersion;
    
    @Column(name = "AnalysisTimestamp")
    private LocalDateTime analysisTimestamp;
    
    @Column(name = "PreviousTemperatureCategory", length = 20)
    private String previousTemperatureCategory;
    
    @Column(name = "CurrentTemperatureCategory", length = 20, nullable = false)
    private String currentTemperatureCategory;
    
    @Column(name = "PreviousTemperatureScore", precision = 5, scale = 2)
    private BigDecimal previousTemperatureScore;
    
    @Column(name = "CurrentTemperatureScore", precision = 5, scale = 2, nullable = false)
    private BigDecimal currentTemperatureScore;
    
    @Column(name = "ChecklistScore", precision = 5, scale = 2)
    private BigDecimal checklistScore;
    
    @Column(name = "ConversationScore", precision = 5, scale = 2)
    private BigDecimal conversationScore;
    
    @Column(name = "NotesScore", precision = 5, scale = 2)
    private BigDecimal notesScore;
    
    @Column(name = "BehavioralScore", precision = 5, scale = 2)
    private BigDecimal behavioralScore;
    
    @Column(name = "WeightedScore", precision = 5, scale = 2)
    private BigDecimal weightedScore;
    
    @Column(name = "AIConfidenceLevel", precision = 5, scale = 2)
    private BigDecimal aiConfidenceLevel;
    
    @Column(name = "KeyPositiveSignals", columnDefinition = "JSON")
    private String keyPositiveSignals;
    
    @Column(name = "KeyNegativeSignals", columnDefinition = "JSON")
    private String keyNegativeSignals;
    
    @Column(name = "BuyingIntent", length = 20)
    private String buyingIntent;
    
    @Column(name = "DecisionMakerLikelihood", length = 20)
    private String decisionMakerLikelihood;
    
    @Column(name = "AIRecommendedActions", columnDefinition = "JSON")
    private String aiRecommendedActions;
    
    @Column(name = "PredictedConversionProbability", precision = 5, scale = 2)
    private BigDecimal predictedConversionProbability;
    
    @Column(name = "EstimatedDealValue", precision = 15, scale = 2)
    private BigDecimal estimatedDealValue;
    
    @Column(name = "EstimatedClosingTimeline", length = 50)
    private String estimatedClosingTimeline;
    
    @Column(name = "TriggeredBy", length = 50)
    private String triggeredBy;
    
    @Column(name = "TriggerDetails", columnDefinition = "JSON")
    private String triggerDetails;
    
    @Column(name = "ProcessingDuration")
    private Integer processingDuration;
    
    @Column(name = "AIModelVersion", length = 50)
    private String aiModelVersion;
    
    @Column(name = "DataPointsAnalyzed")
    private Integer dataPointsAnalyzed;
    
    public LeadAnalysis() {
        super();
        this.analysisTimestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getEventLeadId() { return eventLeadId; }
    public void setEventLeadId(String eventLeadId) { this.eventLeadId = eventLeadId; }
    
    public EventLeads getEventLead() { return eventLead; }
    public void setEventLead(EventLeads eventLead) { this.eventLead = eventLead; }
    
    public Integer getAnalysisVersion() { return analysisVersion; }
    public void setAnalysisVersion(Integer analysisVersion) { this.analysisVersion = analysisVersion; }
    
    public LocalDateTime getAnalysisTimestamp() { return analysisTimestamp; }
    public void setAnalysisTimestamp(LocalDateTime analysisTimestamp) { this.analysisTimestamp = analysisTimestamp; }
    
    public String getPreviousTemperatureCategory() { return previousTemperatureCategory; }
    public void setPreviousTemperatureCategory(String previousTemperatureCategory) { this.previousTemperatureCategory = previousTemperatureCategory; }
    
    public String getCurrentTemperatureCategory() { return currentTemperatureCategory; }
    public void setCurrentTemperatureCategory(String currentTemperatureCategory) { this.currentTemperatureCategory = currentTemperatureCategory; }
    
    public BigDecimal getPreviousTemperatureScore() { return previousTemperatureScore; }
    public void setPreviousTemperatureScore(BigDecimal previousTemperatureScore) { this.previousTemperatureScore = previousTemperatureScore; }
    
    public BigDecimal getCurrentTemperatureScore() { return currentTemperatureScore; }
    public void setCurrentTemperatureScore(BigDecimal currentTemperatureScore) { this.currentTemperatureScore = currentTemperatureScore; }
    
    public BigDecimal getChecklistScore() { return checklistScore; }
    public void setChecklistScore(BigDecimal checklistScore) { this.checklistScore = checklistScore; }
    
    public BigDecimal getConversationScore() { return conversationScore; }
    public void setConversationScore(BigDecimal conversationScore) { this.conversationScore = conversationScore; }
    
    public BigDecimal getNotesScore() { return notesScore; }
    public void setNotesScore(BigDecimal notesScore) { this.notesScore = notesScore; }
    
    public BigDecimal getBehavioralScore() { return behavioralScore; }
    public void setBehavioralScore(BigDecimal behavioralScore) { this.behavioralScore = behavioralScore; }
    
    public BigDecimal getWeightedScore() { return weightedScore; }
    public void setWeightedScore(BigDecimal weightedScore) { this.weightedScore = weightedScore; }
    
    public BigDecimal getAiConfidenceLevel() { return aiConfidenceLevel; }
    public void setAiConfidenceLevel(BigDecimal aiConfidenceLevel) { this.aiConfidenceLevel = aiConfidenceLevel; }
    
    public String getKeyPositiveSignals() { return keyPositiveSignals; }
    public void setKeyPositiveSignals(String keyPositiveSignals) { this.keyPositiveSignals = keyPositiveSignals; }
    
    public String getKeyNegativeSignals() { return keyNegativeSignals; }
    public void setKeyNegativeSignals(String keyNegativeSignals) { this.keyNegativeSignals = keyNegativeSignals; }
    
    public String getBuyingIntent() { return buyingIntent; }
    public void setBuyingIntent(String buyingIntent) { this.buyingIntent = buyingIntent; }
    
    public String getDecisionMakerLikelihood() { return decisionMakerLikelihood; }
    public void setDecisionMakerLikelihood(String decisionMakerLikelihood) { this.decisionMakerLikelihood = decisionMakerLikelihood; }
    
    public String getAiRecommendedActions() { return aiRecommendedActions; }
    public void setAiRecommendedActions(String aiRecommendedActions) { this.aiRecommendedActions = aiRecommendedActions; }
    
    public BigDecimal getPredictedConversionProbability() { return predictedConversionProbability; }
    public void setPredictedConversionProbability(BigDecimal predictedConversionProbability) { this.predictedConversionProbability = predictedConversionProbability; }
    
    public BigDecimal getEstimatedDealValue() { return estimatedDealValue; }
    public void setEstimatedDealValue(BigDecimal estimatedDealValue) { this.estimatedDealValue = estimatedDealValue; }
    
    public String getEstimatedClosingTimeline() { return estimatedClosingTimeline; }
    public void setEstimatedClosingTimeline(String estimatedClosingTimeline) { this.estimatedClosingTimeline = estimatedClosingTimeline; }
    
    public String getTriggeredBy() { return triggeredBy; }
    public void setTriggeredBy(String triggeredBy) { this.triggeredBy = triggeredBy; }
    
    public String getTriggerDetails() { return triggerDetails; }
    public void setTriggerDetails(String triggerDetails) { this.triggerDetails = triggerDetails; }
    
    public Integer getProcessingDuration() { return processingDuration; }
    public void setProcessingDuration(Integer processingDuration) { this.processingDuration = processingDuration; }
    
    public String getAiModelVersion() { return aiModelVersion; }
    public void setAiModelVersion(String aiModelVersion) { this.aiModelVersion = aiModelVersion; }
    
    public Integer getDataPointsAnalyzed() { return dataPointsAnalyzed; }
    public void setDataPointsAnalyzed(Integer dataPointsAnalyzed) { this.dataPointsAnalyzed = dataPointsAnalyzed; }
}