package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "AnalysisHistory",
    indexes = {
        @Index(name = "idx_event_lead_history", columnList = "EventLeadId,ChangeTimestamp"),
        @Index(name = "idx_change_type", columnList = "ChangeType,ChangeTimestamp"),
        @Index(name = "idx_score_changes", columnList = "ScoreDelta"),
        @Index(name = "idx_impact_level", columnList = "ImpactLevel,ChangeTimestamp")
    })
public class AnalysisHistory extends BaseEntity {
    
    @Column(name = "EventLeadId", length = 36, nullable = false)
    private String eventLeadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventLeadId", insertable = false, updatable = false)
    private EventLeads eventLead;
    
    @Column(name = "AnalysisId", length = 36, nullable = false)
    private String analysisId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AnalysisId", insertable = false, updatable = false)
    private LeadAnalysis analysis;
    
    @Column(name = "ChangeType", length = 50)
    private String changeType;
    
    @Column(name = "ChangeTimestamp")
    private LocalDateTime changeTimestamp;
    
    @Column(name = "OldTemperatureCategory", length = 20)
    private String oldTemperatureCategory;
    
    @Column(name = "NewTemperatureCategory", length = 20)
    private String newTemperatureCategory;
    
    @Column(name = "OldScore", precision = 5, scale = 2)
    private BigDecimal oldScore;
    
    @Column(name = "NewScore", precision = 5, scale = 2)
    private BigDecimal newScore;
    
    @Column(name = "ScoreDelta", precision = 5, scale = 2)
    private BigDecimal scoreDelta;
    
    @Column(name = "ChangeReason", columnDefinition = "TEXT")
    private String changeReason;
    
    @Column(name = "TriggeringDataType", length = 50)
    private String triggeringDataType;
    
    @Column(name = "TriggeringDataId", length = 36)
    private String triggeringDataId;
    
    @Column(name = "ImpactLevel", length = 20)
    private String impactLevel;
    
    public AnalysisHistory() {
        super();
        this.changeTimestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getEventLeadId() { return eventLeadId; }
    public void setEventLeadId(String eventLeadId) { this.eventLeadId = eventLeadId; }
    
    public EventLeads getEventLead() { return eventLead; }
    public void setEventLead(EventLeads eventLead) { this.eventLead = eventLead; }
    
    public String getAnalysisId() { return analysisId; }
    public void setAnalysisId(String analysisId) { this.analysisId = analysisId; }
    
    public LeadAnalysis getAnalysis() { return analysis; }
    public void setAnalysis(LeadAnalysis analysis) { this.analysis = analysis; }
    
    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }
    
    public LocalDateTime getChangeTimestamp() { return changeTimestamp; }
    public void setChangeTimestamp(LocalDateTime changeTimestamp) { this.changeTimestamp = changeTimestamp; }
    
    public String getOldTemperatureCategory() { return oldTemperatureCategory; }
    public void setOldTemperatureCategory(String oldTemperatureCategory) { this.oldTemperatureCategory = oldTemperatureCategory; }
    
    public String getNewTemperatureCategory() { return newTemperatureCategory; }
    public void setNewTemperatureCategory(String newTemperatureCategory) { this.newTemperatureCategory = newTemperatureCategory; }
    
    public BigDecimal getOldScore() { return oldScore; }
    public void setOldScore(BigDecimal oldScore) { this.oldScore = oldScore; }
    
    public BigDecimal getNewScore() { return newScore; }
    public void setNewScore(BigDecimal newScore) { this.newScore = newScore; }
    
    public BigDecimal getScoreDelta() { return scoreDelta; }
    public void setScoreDelta(BigDecimal scoreDelta) { this.scoreDelta = scoreDelta; }
    
    public String getChangeReason() { return changeReason; }
    public void setChangeReason(String changeReason) { this.changeReason = changeReason; }
    
    public String getTriggeringDataType() { return triggeringDataType; }
    public void setTriggeringDataType(String triggeringDataType) { this.triggeringDataType = triggeringDataType; }
    
    public String getTriggeringDataId() { return triggeringDataId; }
    public void setTriggeringDataId(String triggeringDataId) { this.triggeringDataId = triggeringDataId; }
    
    public String getImpactLevel() { return impactLevel; }
    public void setImpactLevel(String impactLevel) { this.impactLevel = impactLevel; }
}