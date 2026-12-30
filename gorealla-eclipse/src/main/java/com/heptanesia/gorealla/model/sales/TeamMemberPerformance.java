package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "TeamMemberPerformance",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_team_period", columnNames = {"EventTeamId", "PeriodType", "PeriodStartDate"})
    },
    indexes = {
        @Index(name = "idx_event_performance", columnList = "EventId,PeriodType,PeriodStartDate"),
        @Index(name = "idx_performance_rating", columnList = "PerformanceRating,ConversionRate"),
        @Index(name = "idx_conversion_metrics", columnList = "ConversionRate,HotLeadRate"),
        @Index(name = "idx_quality_metrics", columnList = "AverageLeadQualityScore"),
        @Index(name = "idx_period_type", columnList = "PeriodType,PeriodStartDate")
    })
public class TeamMemberPerformance extends BaseEntity {
    
    @Column(name = "EventId", length = 36, nullable = false)
    private String eventId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventId", insertable = false, updatable = false)
    private Events event;
    
    @Column(name = "EventTeamId", length = 36, nullable = false)
    private String eventTeamId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventTeamId", insertable = false, updatable = false)
    private EventTeams eventTeam;
    
    // Performance Period
    @Column(name = "PeriodType", length = 20, nullable = false)
    private String periodType; // Daily, Weekly, EventTotal
    
    @Column(name = "PeriodStartDate", nullable = false)
    private LocalDate periodStartDate;
    
    @Column(name = "PeriodEndDate", nullable = false)
    private LocalDate periodEndDate;
    
    // Lead Metrics
    @Column(name = "TotalLeadsAssigned")
    private Integer totalLeadsAssigned = 0;
    
    @Column(name = "TotalLeadsContacted")
    private Integer totalLeadsContacted = 0;
    
    @Column(name = "HotLeads")
    private Integer hotLeads = 0;
    
    @Column(name = "WarmLeads")
    private Integer warmLeads = 0;
    
    @Column(name = "ColdLeads")
    private Integer coldLeads = 0;
    
    @Column(name = "QualifiedLeads")
    private Integer qualifiedLeads = 0;
    
    @Column(name = "ConvertedLeads")
    private Integer convertedLeads = 0;
    
    // Conversion Rates
    @Column(name = "ContactRate", precision = 5, scale = 2)
    private BigDecimal contactRate;
    
    @Column(name = "HotLeadRate", precision = 5, scale = 2)
    private BigDecimal hotLeadRate;
    
    @Column(name = "QualificationRate", precision = 5, scale = 2)
    private BigDecimal qualificationRate;
    
    @Column(name = "ConversionRate", precision = 5, scale = 2)
    private BigDecimal conversionRate;
    
    // Interaction Metrics
    @Column(name = "TotalInteractions")
    private Integer totalInteractions = 0;
    
    @Column(name = "AverageInteractionDuration")
    private Integer averageInteractionDuration;
    
    @Column(name = "TotalInteractionTime")
    private Integer totalInteractionTime;
    
    @Column(name = "CompletedInteractions")
    private Integer completedInteractions = 0;
    
    @Column(name = "AbandonedInteractions")
    private Integer abandonedInteractions = 0;
    
    // Checklist Metrics
    @Column(name = "AverageChecklistCompletion", precision = 5, scale = 2)
    private BigDecimal averageChecklistCompletion;
    
    @Column(name = "MandatoryQuestionsMissed")
    private Integer mandatoryQuestionsMissed = 0;
    
    @Column(name = "AverageQuestionsAnswered", precision = 5, scale = 2)
    private BigDecimal averageQuestionsAnswered;
    
    // Quality Metrics
    @Column(name = "AverageLeadQualityScore", precision = 5, scale = 2)
    private BigDecimal averageLeadQualityScore;
    
    @Column(name = "HighQualityInteractions")
    private Integer highQualityInteractions = 0;
    
    @Column(name = "MediaUploadCount")
    private Integer mediaUploadCount = 0;
    
    @Column(name = "NotesCreatedCount")
    private Integer notesCreatedCount = 0;
    
    // Time Metrics
    @Column(name = "AverageTimeToFirstContact")
    private Integer averageTimeToFirstContact;
    
    @Column(name = "AverageTimeToComplete")
    private Integer averageTimeToComplete;
    
    @Column(name = "ActiveHoursLogged", precision = 8, scale = 2)
    private BigDecimal activeHoursLogged;
    
    // Ranking
    @Column(name = "RankInEvent")
    private Integer rankInEvent;
    
    @Column(name = "PerformanceRating", length = 20)
    private String performanceRating;
    
    // Targets vs Actuals
    @Column(name = "TargetLeads")
    private Integer targetLeads;
    
    @Column(name = "LeadsVariance")
    private Integer leadsVariance;
    
    @Column(name = "TargetQualityScore", precision = 5, scale = 2)
    private BigDecimal targetQualityScore;
    
    @Column(name = "QualityScoreVariance", precision = 5, scale = 2)
    private BigDecimal qualityScoreVariance;
    
    public TeamMemberPerformance() {
        super();
    }
    
    // Getters and Setters
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public Events getEvent() {
        return event;
    }
    
    public void setEvent(Events event) {
        this.event = event;
    }
    
    public String getEventTeamId() {
        return eventTeamId;
    }
    
    public void setEventTeamId(String eventTeamId) {
        this.eventTeamId = eventTeamId;
    }
    
    public EventTeams getEventTeam() {
        return eventTeam;
    }
    
    public void setEventTeam(EventTeams eventTeam) {
        this.eventTeam = eventTeam;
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
}