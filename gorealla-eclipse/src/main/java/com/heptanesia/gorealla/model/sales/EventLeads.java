package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "EventLeads",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_event_lead", columnNames = {"EventId", "LeadId"})
    },
    indexes = {
        @Index(name = "idx_event_leads", columnList = "EventId,LeadStatus,ActiveFlag"),
        @Index(name = "idx_lead_events", columnList = "LeadId,EventId"),
        @Index(name = "idx_temperature_category", columnList = "TemperatureCategory,TemperatureScore DESC"),
        @Index(name = "idx_lead_status", columnList = "LeadStatus,LeadPriority"),
        @Index(name = "idx_assigned_member", columnList = "AssignedTeamMemberId,LeadStatus"),
        @Index(name = "idx_reanalysis_required", columnList = "RequiresReanalysis,LastAnalyzedDate"),
        @Index(name = "idx_follow_up", columnList = "NextFollowUpDate,LeadStatus")
    })
public class EventLeads extends BaseEntity {
    
    @Column(name = "EventId", length = 36, nullable = false)
    private String eventId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventId", insertable = false, updatable = false)
    private Events event;
    
    @Column(name = "LeadId", length = 36, nullable = true)
    private String leadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LeadId", insertable = false, updatable = false,nullable = true)
    private Leads lead;
    
    // Lead Temperature
    @Column(name = "TemperatureCategory", length = 20)
    private String temperatureCategory = "Cold";
    
    @Column(name = "TemperatureScore", precision = 5, scale = 2)
    private BigDecimal temperatureScore = BigDecimal.ZERO;
    
    // Lead Status
    @Column(name = "LeadStatus", length = 50)
    private String leadStatus = "New";
    
    @Column(name = "LeadPriority", length = 20)
    private String leadPriority = "Medium";
    
    // Assignment
    @Column(name = "AssignedTeamMemberId", length = 36)
    private String assignedTeamMemberId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AssignedTeamMemberId", insertable = false, updatable = false)
    private EventTeams assignedTeamMember;
    
    @Column(name = "AssignmentDate")
    private LocalDateTime assignmentDate;
    
    // Interaction Summary
    @Column(name = "FirstInteractionDate")
    private LocalDateTime firstInteractionDate;
    
    @Column(name = "LastInteractionDate")
    private LocalDateTime lastInteractionDate;
    
    @Column(name = "TotalInteractions")
    private Integer totalInteractions = 0;
    
    @Column(name = "TotalDuration")
    private Integer totalDuration = 0;
    
    // Checklist Completion
    @Column(name = "ChecklistCompletionPercentage", precision = 5, scale = 2)
    private BigDecimal checklistCompletionPercentage = BigDecimal.ZERO;
    
    @Column(name = "MandatoryQuestionsAnswered")
    private Integer mandatoryQuestionsAnswered = 0;
    
    @Column(name = "TotalQuestionsAnswered")
    private Integer totalQuestionsAnswered = 0;
    
    // AI Analysis Status
    @Column(name = "LastAnalyzedDate")
    private LocalDateTime lastAnalyzedDate;
    
    @Column(name = "AnalysisVersion")
    private Integer analysisVersion = 0;
    
    @Column(name = "RequiresReanalysis")
    private Boolean requiresReanalysis = false;
    
    // Follow-up
    @Column(name = "NextFollowUpDate")
    private LocalDate nextFollowUpDate;
    
    @Column(name = "FollowUpNotes", columnDefinition = "TEXT")
    private String followUpNotes;
    
    @Column(name = "EventSpecificNotes", columnDefinition = "TEXT")
    private String eventSpecificNotes;
    
    public EventLeads() {
        super();
    }
    
    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    
    public Events getEvent() { return event; }
    public void setEvent(Events event) { this.event = event; }
    
    public String getLeadId() { return leadId; }
    public void setLeadId(String leadId) { this.leadId = leadId; }
    
    public Leads getLead() { return lead; }
    public void setLead(Leads lead) { this.lead = lead; }
    
    public String getTemperatureCategory() { return temperatureCategory; }
    public void setTemperatureCategory(String temperatureCategory) { this.temperatureCategory = temperatureCategory; }
    
    public BigDecimal getTemperatureScore() { return temperatureScore; }
    public void setTemperatureScore(BigDecimal temperatureScore) { this.temperatureScore = temperatureScore; }
    
    public String getLeadStatus() { return leadStatus; }
    public void setLeadStatus(String leadStatus) { this.leadStatus = leadStatus; }
    
    public String getLeadPriority() { return leadPriority; }
    public void setLeadPriority(String leadPriority) { this.leadPriority = leadPriority; }
    
    public String getAssignedTeamMemberId() { return assignedTeamMemberId; }
    public void setAssignedTeamMemberId(String assignedTeamMemberId) { this.assignedTeamMemberId = assignedTeamMemberId; }
    
    public EventTeams getAssignedTeamMember() { return assignedTeamMember; }
    public void setAssignedTeamMember(EventTeams assignedTeamMember) { this.assignedTeamMember = assignedTeamMember; }
    
    public LocalDateTime getAssignmentDate() { return assignmentDate; }
    public void setAssignmentDate(LocalDateTime assignmentDate) { this.assignmentDate = assignmentDate; }
    
    public LocalDateTime getFirstInteractionDate() { return firstInteractionDate; }
    public void setFirstInteractionDate(LocalDateTime firstInteractionDate) { this.firstInteractionDate = firstInteractionDate; }
    
    public LocalDateTime getLastInteractionDate() { return lastInteractionDate; }
    public void setLastInteractionDate(LocalDateTime lastInteractionDate) { this.lastInteractionDate = lastInteractionDate; }
    
    public Integer getTotalInteractions() { return totalInteractions; }
    public void setTotalInteractions(Integer totalInteractions) { this.totalInteractions = totalInteractions; }
    
    public Integer getTotalDuration() { return totalDuration; }
    public void setTotalDuration(Integer totalDuration) { this.totalDuration = totalDuration; }
    
    public BigDecimal getChecklistCompletionPercentage() { return checklistCompletionPercentage; }
    public void setChecklistCompletionPercentage(BigDecimal checklistCompletionPercentage) { this.checklistCompletionPercentage = checklistCompletionPercentage; }
    
    public Integer getMandatoryQuestionsAnswered() { return mandatoryQuestionsAnswered; }
    public void setMandatoryQuestionsAnswered(Integer mandatoryQuestionsAnswered) { this.mandatoryQuestionsAnswered = mandatoryQuestionsAnswered; }
    
    public Integer getTotalQuestionsAnswered() { return totalQuestionsAnswered; }
    public void setTotalQuestionsAnswered(Integer totalQuestionsAnswered) { this.totalQuestionsAnswered = totalQuestionsAnswered; }
    
    public LocalDateTime getLastAnalyzedDate() { return lastAnalyzedDate; }
    public void setLastAnalyzedDate(LocalDateTime lastAnalyzedDate) { this.lastAnalyzedDate = lastAnalyzedDate; }
    
    public Integer getAnalysisVersion() { return analysisVersion; }
    public void setAnalysisVersion(Integer analysisVersion) { this.analysisVersion = analysisVersion; }
    
    public Boolean getRequiresReanalysis() { return requiresReanalysis; }
    public void setRequiresReanalysis(Boolean requiresReanalysis) { this.requiresReanalysis = requiresReanalysis; }
    
    public LocalDate getNextFollowUpDate() { return nextFollowUpDate; }
    public void setNextFollowUpDate(LocalDate nextFollowUpDate) { this.nextFollowUpDate = nextFollowUpDate; }
    
    public String getFollowUpNotes() { return followUpNotes; }
    public void setFollowUpNotes(String followUpNotes) { this.followUpNotes = followUpNotes; }
    
    public String getEventSpecificNotes() { return eventSpecificNotes; }
    public void setEventSpecificNotes(String eventSpecificNotes) { this.eventSpecificNotes = eventSpecificNotes; }
}