package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "LeadNotes",
    indexes = {
        @Index(name = "idx_event_lead_notes", columnList = "EventLeadId,NoteTimestamp"),
        @Index(name = "idx_interaction_notes", columnList = "InteractionId,NoteTimestamp"),
        @Index(name = "idx_note_type", columnList = "NoteType,NoteCategory"),
        @Index(name = "idx_important_notes", columnList = "IsImportant,NoteTimestamp"),
        @Index(name = "idx_ai_analyzed", columnList = "IsAnalyzedByAI,AISentimentScore")
    })
public class LeadNotes extends BaseEntity {
    
    @Column(name = "EventLeadId", length = 36, nullable = false)
    private String eventLeadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventLeadId", insertable = false, updatable = false)
    private EventLeads eventLead;
    
    @Column(name = "InteractionId", length = 36)
    private String interactionId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "InteractionId", insertable = false, updatable = false)
    private LeadInteractions interaction;
    
    @Column(name = "NoteType", length = 20, nullable = false)
    private String noteType;
    
    @Column(name = "NoteCategory", length = 50)
    private String noteCategory = "General";
    
    @Column(name = "NoteText", columnDefinition = "TEXT")
    private String noteText;
    
    @Column(name = "AudioPath", length = 500)
    private String audioPath;
    
    @Column(name = "AudioDuration")
    private Integer audioDuration;
    
    @Column(name = "AudioTranscription", columnDefinition = "TEXT")
    private String audioTranscription;
    
    @Column(name = "TranscriptionConfidence", precision = 5, scale = 2)
    private BigDecimal transcriptionConfidence;
    
    @Column(name = "NoteTimestamp")
    private LocalDateTime noteTimestamp;
    
    @Column(name = "IsPrivate")
    private Boolean isPrivate = false;
    
    @Column(name = "IsImportant")
    private Boolean isImportant = false;
    
    @Column(name = "IsAnalyzedByAI")
    private Boolean isAnalyzedByAI = false;
    
    @Column(name = "AISentimentScore", precision = 5, scale = 2)
    private BigDecimal aiSentimentScore;
    
    @Column(name = "AIKeyInsights", columnDefinition = "JSON")
    private String aiKeyInsights;
    
    @Column(name = "AIBuyingSignals", columnDefinition = "JSON")
    private String aiBuyingSignals;
    
    @Column(name = "AIPainPoints", columnDefinition = "JSON")
    private String aiPainPoints;
    
    @Column(name = "AIContributionToScore", precision = 5, scale = 2)
    private BigDecimal aiContributionToScore;
    
    @Column(name = "NoteTags", columnDefinition = "JSON")
    private String noteTags;
    
    public LeadNotes() {
        super();
        this.noteTimestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getEventLeadId() { return eventLeadId; }
    public void setEventLeadId(String eventLeadId) { this.eventLeadId = eventLeadId; }
    
    public EventLeads getEventLead() { return eventLead; }
    public void setEventLead(EventLeads eventLead) { this.eventLead = eventLead; }
    
    public String getInteractionId() { return interactionId; }
    public void setInteractionId(String interactionId) { this.interactionId = interactionId; }
    
    public LeadInteractions getInteraction() { return interaction; }
    public void setInteraction(LeadInteractions interaction) { this.interaction = interaction; }
    
    public String getNoteType() { return noteType; }
    public void setNoteType(String noteType) { this.noteType = noteType; }
    
    public String getNoteCategory() { return noteCategory; }
    public void setNoteCategory(String noteCategory) { this.noteCategory = noteCategory; }
    
    public String getNoteText() { return noteText; }
    public void setNoteText(String noteText) { this.noteText = noteText; }
    
    public String getAudioPath() { return audioPath; }
    public void setAudioPath(String audioPath) { this.audioPath = audioPath; }
    
    public Integer getAudioDuration() { return audioDuration; }
    public void setAudioDuration(Integer audioDuration) { this.audioDuration = audioDuration; }
    
    public String getAudioTranscription() { return audioTranscription; }
    public void setAudioTranscription(String audioTranscription) { this.audioTranscription = audioTranscription; }
    
    public BigDecimal getTranscriptionConfidence() { return transcriptionConfidence; }
    public void setTranscriptionConfidence(BigDecimal transcriptionConfidence) { this.transcriptionConfidence = transcriptionConfidence; }
    
    public LocalDateTime getNoteTimestamp() { return noteTimestamp; }
    public void setNoteTimestamp(LocalDateTime noteTimestamp) { this.noteTimestamp = noteTimestamp; }
    
    public Boolean getIsPrivate() { return isPrivate; }
    public void setIsPrivate(Boolean isPrivate) { this.isPrivate = isPrivate; }
    
    public Boolean getIsImportant() { return isImportant; }
    public void setIsImportant(Boolean isImportant) { this.isImportant = isImportant; }
    
    public Boolean getIsAnalyzedByAI() { return isAnalyzedByAI; }
    public void setIsAnalyzedByAI(Boolean isAnalyzedByAI) { this.isAnalyzedByAI = isAnalyzedByAI; }
    
    public BigDecimal getAiSentimentScore() { return aiSentimentScore; }
    public void setAiSentimentScore(BigDecimal aiSentimentScore) { this.aiSentimentScore = aiSentimentScore; }
    
    public String getAiKeyInsights() { return aiKeyInsights; }
    public void setAiKeyInsights(String aiKeyInsights) { this.aiKeyInsights = aiKeyInsights; }
    
    public String getAiBuyingSignals() { return aiBuyingSignals; }
    public void setAiBuyingSignals(String aiBuyingSignals) { this.aiBuyingSignals = aiBuyingSignals; }
    
    public String getAiPainPoints() { return aiPainPoints; }
    public void setAiPainPoints(String aiPainPoints) { this.aiPainPoints = aiPainPoints; }
    
    public BigDecimal getAiContributionToScore() { return aiContributionToScore; }
    public void setAiContributionToScore(BigDecimal aiContributionToScore) { this.aiContributionToScore = aiContributionToScore; }
    
    public String getNoteTags() { return noteTags; }
    public void setNoteTags(String noteTags) { this.noteTags = noteTags; }
}