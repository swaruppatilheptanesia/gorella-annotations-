package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "LeadResponses",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_interaction_question", columnNames = {"InteractionId", "QuestionId"})
    },
    indexes = {
        @Index(name = "idx_event_lead_responses", columnList = "EventLeadId,ResponseTimestamp"),
        @Index(name = "idx_question_responses", columnList = "QuestionId,ResponseType"),
        @Index(name = "idx_response_quality", columnList = "ResponseQuality,ConfidenceScore"),
        @Index(name = "idx_response_source", columnList = "ResponseSource,ResponseTimestamp")
    })
public class LeadResponses extends BaseEntity {
    
    @Column(name = "EventLeadId", length = 36, nullable = false)
    private String eventLeadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventLeadId", insertable = false, updatable = false)
    private EventLeads eventLead;
    
    @Column(name = "InteractionId", length = 36, nullable = false)
    private String interactionId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "InteractionId", insertable = false, updatable = false)
    private LeadInteractions interaction;
    
    @Column(name = "QuestionId", length = 36, nullable = false)
    private String questionId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "QuestionId", insertable = false, updatable = false)
    private ChecklistQuestions checklistQuestion;
    
    @Column(name = "TextResponse", columnDefinition = "TEXT")
    private String textResponse;
    
    @Column(name = "NumericResponse", precision = 15, scale = 4)
    private BigDecimal numericResponse;
    
    @Column(name = "DateResponse")
    private java.time.LocalDate dateResponse;
    
    @Column(name = "SingleChoiceResponse", length = 200)
    private String singleChoiceResponse;
    
    @Column(name = "MultipleChoiceResponse", columnDefinition = "JSON")
    private String multipleChoiceResponse;
    
    @Column(name = "ResponseType", length = 20, nullable = false)
    private String responseType;
    
    @Column(name = "ResponseTimestamp")
    private LocalDateTime responseTimestamp;
    
    @Column(name = "ResponseDuration")
    private Integer responseDuration;
    
    @Column(name = "ResponseSource", length = 20)
    private String responseSource = "Manual";
    
    @Column(name = "IsEdited")
    private Boolean isEdited = false;
    
    @Column(name = "EditHistory", columnDefinition = "JSON")
    private String editHistory;
    
    @Column(name = "ConfidenceScore", precision = 5, scale = 2)
    private BigDecimal confidenceScore;
    
    @Column(name = "ResponseQuality", length = 20)
    private String responseQuality;
    
    @Column(name = "ContributionToScore", precision = 5, scale = 2)
    private BigDecimal contributionToScore;
    
    public LeadResponses() {
        super();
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
    
    public String getQuestionId() { return questionId; }
    public void setQuestionId(String questionId) { this.questionId = questionId; }
    
    public ChecklistQuestions getChecklistQuestion() { return checklistQuestion; }
    public void setChecklistQuestion(ChecklistQuestions checklistQuestion) { this.checklistQuestion = checklistQuestion; }
    
    public String getTextResponse() { return textResponse; }
    public void setTextResponse(String textResponse) { this.textResponse = textResponse; }
    
    public BigDecimal getNumericResponse() { return numericResponse; }
    public void setNumericResponse(BigDecimal numericResponse) { this.numericResponse = numericResponse; }
    
    public java.time.LocalDate getDateResponse() { return dateResponse; }
    public void setDateResponse(java.time.LocalDate dateResponse) { this.dateResponse = dateResponse; }
    
    public String getSingleChoiceResponse() { return singleChoiceResponse; }
    public void setSingleChoiceResponse(String singleChoiceResponse) { this.singleChoiceResponse = singleChoiceResponse; }
    
    public String getMultipleChoiceResponse() { return multipleChoiceResponse; }
    public void setMultipleChoiceResponse(String multipleChoiceResponse) { this.multipleChoiceResponse = multipleChoiceResponse; }
    
    public String getResponseType() { return responseType; }
    public void setResponseType(String responseType) { this.responseType = responseType; }
    
    public LocalDateTime getResponseTimestamp() { return responseTimestamp; }
    public void setResponseTimestamp(LocalDateTime responseTimestamp) { this.responseTimestamp = responseTimestamp; }
    
    public Integer getResponseDuration() { return responseDuration; }
    public void setResponseDuration(Integer responseDuration) { this.responseDuration = responseDuration; }
    
    public String getResponseSource() { return responseSource; }
    public void setResponseSource(String responseSource) { this.responseSource = responseSource; }
    
    public Boolean getIsEdited() { return isEdited; }
    public void setIsEdited(Boolean isEdited) { this.isEdited = isEdited; }
    
    public String getEditHistory() { return editHistory; }
    public void setEditHistory(String editHistory) { this.editHistory = editHistory; }
    
    public BigDecimal getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(BigDecimal confidenceScore) { this.confidenceScore = confidenceScore; }
    
    public String getResponseQuality() { return responseQuality; }
    public void setResponseQuality(String responseQuality) { this.responseQuality = responseQuality; }
    
    public BigDecimal getContributionToScore() { return contributionToScore; }
    public void setContributionToScore(BigDecimal contributionToScore) { this.contributionToScore = contributionToScore; }
}