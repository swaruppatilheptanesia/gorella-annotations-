package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "InteractionMetrics",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_interaction_metrics", columnNames = {"InteractionId"})
    },
    indexes = {
        @Index(name = "idx_event_lead_metrics", columnList = "EventLeadId,StartTimestamp"),
        @Index(name = "idx_quality_scores", columnList = "QualityScore,InteractionQuality"),
        @Index(name = "idx_completion", columnList = "CompletionPercentage"),
        @Index(name = "idx_duration_metrics", columnList = "TotalDuration,ActiveDuration"),
        @Index(name = "idx_efficiency_metrics", columnList = "TimeToFirstQuestion,AverageTimePerQuestion")
    })
public class InteractionMetrics extends BaseEntity {
    
    @Column(name = "InteractionId", length = 36, nullable = false)
    private String interactionId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "InteractionId", insertable = false, updatable = false)
    private LeadInteractions interaction;
    
    @Column(name = "EventLeadId", length = 36, nullable = false)
    private String eventLeadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventLeadId", insertable = false, updatable = false)
    private EventLeads eventLead;
    
    @Column(name = "StartTimestamp", nullable = false)
    private LocalDateTime startTimestamp;
    
    @Column(name = "EndTimestamp")
    private LocalDateTime endTimestamp;
    
    @Column(name = "TotalDuration")
    private Integer totalDuration;
    
    @Column(name = "ActiveDuration")
    private Integer activeDuration;
    
    @Column(name = "IdleDuration")
    private Integer idleDuration;
    
    @Column(name = "TotalMessages")
    private Integer totalMessages = 0;
    
    @Column(name = "TeamMemberMessages")
    private Integer teamMemberMessages = 0;
    
    @Column(name = "ChatBotMessages")
    private Integer chatBotMessages = 0;
    
    @Column(name = "AverageResponseTime")
    private Integer averageResponseTime;
    
    @Column(name = "TotalQuestionsInChecklist")
    private Integer totalQuestionsInChecklist = 0;
    
    @Column(name = "QuestionsAnswered")
    private Integer questionsAnswered = 0;
    
    @Column(name = "MandatoryQuestionsAsked")
    private Integer mandatoryQuestionsAsked = 0;
    
    @Column(name = "MandatoryQuestionsMissed")
    private Integer mandatoryQuestionsMissed = 0;
    
    @Column(name = "OptionalQuestionsAsked")
    private Integer optionalQuestionsAsked = 0;
    
    @Column(name = "CompletionPercentage", precision = 5, scale = 2)
    private BigDecimal completionPercentage;
    
    @Column(name = "PhotosUploaded")
    private Integer photosUploaded = 0;
    
    @Column(name = "AudioNotesRecorded")
    private Integer audioNotesRecorded = 0;
    
    @Column(name = "TextNotesCreated")
    private Integer textNotesCreated = 0;
    
    @Column(name = "ContactCardsScanned")
    private Integer contactCardsScanned = 0;
    
    @Column(name = "InteractionQuality", length = 20)
    private String interactionQuality;
    
    @Column(name = "QualityScore", precision = 5, scale = 2)
    private BigDecimal qualityScore;
    
    @Column(name = "DataCompletenessScore", precision = 5, scale = 2)
    private BigDecimal dataCompletenessScore;
    
    @Column(name = "TimeToFirstQuestion")
    private Integer timeToFirstQuestion;
    
    @Column(name = "AverageTimePerQuestion")
    private Integer averageTimePerQuestion;
    
    @Column(name = "QuestionAnswerRatio", precision = 5, scale = 2)
    private BigDecimal questionAnswerRatio;
    
    @Column(name = "InteractionPauses")
    private Integer interactionPauses = 0;
    
    @Column(name = "LongestPauseDuration")
    private Integer longestPauseDuration;
    
    @Column(name = "DeviceSwitches")
    private Integer deviceSwitches = 0;
    
    public InteractionMetrics() {
        super();
    }
    
    // Getters and Setters
    public String getInteractionId() { return interactionId; }
    public void setInteractionId(String interactionId) { this.interactionId = interactionId; }
    
    public LeadInteractions getInteraction() { return interaction; }
    public void setInteraction(LeadInteractions interaction) { this.interaction = interaction; }
    
    public String getEventLeadId() { return eventLeadId; }
    public void setEventLeadId(String eventLeadId) { this.eventLeadId = eventLeadId; }
    
    public EventLeads getEventLead() { return eventLead; }
    public void setEventLead(EventLeads eventLead) { this.eventLead = eventLead; }
    
    public LocalDateTime getStartTimestamp() { return startTimestamp; }
    public void setStartTimestamp(LocalDateTime startTimestamp) { this.startTimestamp = startTimestamp; }
    
    public LocalDateTime getEndTimestamp() { return endTimestamp; }
    public void setEndTimestamp(LocalDateTime endTimestamp) { this.endTimestamp = endTimestamp; }
    
    public Integer getTotalDuration() { return totalDuration; }
    public void setTotalDuration(Integer totalDuration) { this.totalDuration = totalDuration; }
    
    public Integer getActiveDuration() { return activeDuration; }
    public void setActiveDuration(Integer activeDuration) { this.activeDuration = activeDuration; }
    
    public Integer getIdleDuration() { return idleDuration; }
    public void setIdleDuration(Integer idleDuration) { this.idleDuration = idleDuration; }
    
    public Integer getTotalMessages() { return totalMessages; }
    public void setTotalMessages(Integer totalMessages) { this.totalMessages = totalMessages; }
    
    public Integer getTeamMemberMessages() { return teamMemberMessages; }
    public void setTeamMemberMessages(Integer teamMemberMessages) { this.teamMemberMessages = teamMemberMessages; }
    
    public Integer getChatBotMessages() { return chatBotMessages; }
    public void setChatBotMessages(Integer chatBotMessages) { this.chatBotMessages = chatBotMessages; }
    
    public Integer getAverageResponseTime() { return averageResponseTime; }
    public void setAverageResponseTime(Integer averageResponseTime) { this.averageResponseTime = averageResponseTime; }
    
    public Integer getTotalQuestionsInChecklist() { return totalQuestionsInChecklist; }
    public void setTotalQuestionsInChecklist(Integer totalQuestionsInChecklist) { this.totalQuestionsInChecklist = totalQuestionsInChecklist; }
    
    public Integer getQuestionsAnswered() { return questionsAnswered; }
    public void setQuestionsAnswered(Integer questionsAnswered) { this.questionsAnswered = questionsAnswered; }
    
    public Integer getMandatoryQuestionsAsked() { return mandatoryQuestionsAsked; }
    public void setMandatoryQuestionsAsked(Integer mandatoryQuestionsAsked) { this.mandatoryQuestionsAsked = mandatoryQuestionsAsked; }
    
    public Integer getMandatoryQuestionsMissed() { return mandatoryQuestionsMissed; }
    public void setMandatoryQuestionsMissed(Integer mandatoryQuestionsMissed) { this.mandatoryQuestionsMissed = mandatoryQuestionsMissed; }
    
    public Integer getOptionalQuestionsAsked() { return optionalQuestionsAsked; }
    public void setOptionalQuestionsAsked(Integer optionalQuestionsAsked) { this.optionalQuestionsAsked = optionalQuestionsAsked; }
    
    public BigDecimal getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(BigDecimal completionPercentage) { this.completionPercentage = completionPercentage; }
    
    public Integer getPhotosUploaded() { return photosUploaded; }
    public void setPhotosUploaded(Integer photosUploaded) { this.photosUploaded = photosUploaded; }
    
    public Integer getAudioNotesRecorded() { return audioNotesRecorded; }
    public void setAudioNotesRecorded(Integer audioNotesRecorded) { this.audioNotesRecorded = audioNotesRecorded; }
    
    public Integer getTextNotesCreated() { return textNotesCreated; }
    public void setTextNotesCreated(Integer textNotesCreated) { this.textNotesCreated = textNotesCreated; }
    
    public Integer getContactCardsScanned() { return contactCardsScanned; }
    public void setContactCardsScanned(Integer contactCardsScanned) { this.contactCardsScanned = contactCardsScanned; }
    
    public String getInteractionQuality() { return interactionQuality; }
    public void setInteractionQuality(String interactionQuality) { this.interactionQuality = interactionQuality; }
    
    public BigDecimal getQualityScore() { return qualityScore; }
    public void setQualityScore(BigDecimal qualityScore) { this.qualityScore = qualityScore; }
    
    public BigDecimal getDataCompletenessScore() { return dataCompletenessScore; }
    public void setDataCompletenessScore(BigDecimal dataCompletenessScore) { this.dataCompletenessScore = dataCompletenessScore; }
    
    public Integer getTimeToFirstQuestion() { return timeToFirstQuestion; }
    public void setTimeToFirstQuestion(Integer timeToFirstQuestion) { this.timeToFirstQuestion = timeToFirstQuestion; }
    
    public Integer getAverageTimePerQuestion() { return averageTimePerQuestion; }
    public void setAverageTimePerQuestion(Integer averageTimePerQuestion) { this.averageTimePerQuestion = averageTimePerQuestion; }
    
    public BigDecimal getQuestionAnswerRatio() { return questionAnswerRatio; }
    public void setQuestionAnswerRatio(BigDecimal questionAnswerRatio) { this.questionAnswerRatio = questionAnswerRatio; }
    
    public Integer getInteractionPauses() { return interactionPauses; }
    public void setInteractionPauses(Integer interactionPauses) { this.interactionPauses = interactionPauses; }
    
    public Integer getLongestPauseDuration() { return longestPauseDuration; }
    public void setLongestPauseDuration(Integer longestPauseDuration) { this.longestPauseDuration = longestPauseDuration; }
    
    public Integer getDeviceSwitches() { return deviceSwitches; }
    public void setDeviceSwitches(Integer deviceSwitches) { this.deviceSwitches = deviceSwitches; }
}