package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import com.heptanesia.gorealla.model.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "LeadInteractions", indexes = {
    @Index(name = "idx_event_lead_interactions", columnList = "EventLeadId,StartTime DESC"),
    @Index(name = "idx_interaction_status", columnList = "InteractionStatus,StartTime DESC"),
    @Index(name = "idx_user_interactions", columnList = "UserId,StartTime DESC"),
    @Index(name = "idx_external_interactions", columnList = "ExternalPersonId,StartTime DESC")
})
public class LeadInteractions extends BaseEntity {
    
    @Column(name = "EventLeadId", length = 36, nullable = false)
    private String eventLeadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventLeadId", insertable = false, updatable = false)
    private EventLeads eventLead;
    
    @Column(name = "InteractionType", length = 50)
    private String interactionType = "ChatSession";
    
    @Column(name = "InteractionStatus", length = 20)
    private String interactionStatus = "Active";
    
    @Column(name = "TeamMemberType", length = 20, nullable = false)
    private String teamMemberType;
    
    @Column(name = "UserId", length = 36)
    private String userId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "UserId", insertable = false, updatable = false)
    private User user;
    
    @Column(name = "ExternalPersonId", length = 36)
    private String externalPersonId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ExternalPersonId", insertable = false, updatable = false)
    private ExternalPeople externalPerson;
    
    @Column(name = "StartTime")
    private LocalDateTime startTime;
    
    @Column(name = "EndTime")
    private LocalDateTime endTime;
    
    @Column(name = "Duration")
    private Integer duration;
    
    @Column(name = "MessageCount")
    private Integer messageCount = 0;
    
    @Column(name = "QuestionsAsked")
    private Integer questionsAsked = 0;
    
    @Column(name = "QuestionsAnswered")
    private Integer questionsAnswered = 0;
    
    @Column(name = "MediaUploaded")
    private Integer mediaUploaded = 0;
    
    @Column(name = "AudioNotesCount")
    private Integer audioNotesCount = 0;
    
    @Column(name = "CompletionQuality", length = 20)
    private String completionQuality;
    
    @Column(name = "MissedMandatoryQuestions")
    private Integer missedMandatoryQuestions = 0;
    
    @Column(name = "InteractionLocation", length = 200)
    private String interactionLocation;
    
    @Column(name = "DeviceType", length = 50)
    private String deviceType;
    
    @Column(name = "InteractionNotes", columnDefinition = "TEXT")
    private String interactionNotes;
    
    /**
     * SummaryHistory stores incremental summaries as JSON array
     * Format: [
     *   {
     *     "summary": "User asked about pricing...",
     *     "timestamp": "2025-11-01T10:30:00",
     *     "messageCount": 5,
     *     "messageIdRange": "msg-1 to msg-5"
     *   },
     *   ...
     * ]
     */
    @Column(name = "SummaryHistory", columnDefinition = "JSON")
    private String summaryHistory;
    
    public LeadInteractions() {
        super();
        this.startTime = LocalDateTime.now();
    }
    
    // Getters/Setters abbreviated for space
    public String getEventLeadId() { return eventLeadId; }
    public void setEventLeadId(String eventLeadId) { this.eventLeadId = eventLeadId; }
    public EventLeads getEventLead() { return eventLead; }
    public void setEventLead(EventLeads eventLead) { this.eventLead = eventLead; }
    public String getInteractionType() { return interactionType; }
    public void setInteractionType(String interactionType) { this.interactionType = interactionType; }
    public String getInteractionStatus() { return interactionStatus; }
    public void setInteractionStatus(String interactionStatus) { this.interactionStatus = interactionStatus; }
    public String getTeamMemberType() { return teamMemberType; }
    public void setTeamMemberType(String teamMemberType) { this.teamMemberType = teamMemberType; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public Integer getMessageCount() { return messageCount; }
    public void setMessageCount(Integer messageCount) { this.messageCount = messageCount; }
    public String getCompletionQuality() { return completionQuality; }
    public void setCompletionQuality(String completionQuality) { this.completionQuality = completionQuality; }

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getExternalPersonId() {
		return externalPersonId;
	}

	public void setExternalPersonId(String externalPersonId) {
		this.externalPersonId = externalPersonId;
	}

	public ExternalPeople getExternalPerson() {
		return externalPerson;
	}

	public void setExternalPerson(ExternalPeople externalPerson) {
		this.externalPerson = externalPerson;
	}

	public Integer getQuestionsAsked() {
		return questionsAsked;
	}

	public void setQuestionsAsked(Integer questionsAsked) {
		this.questionsAsked = questionsAsked;
	}

	public Integer getQuestionsAnswered() {
		return questionsAnswered;
	}

	public void setQuestionsAnswered(Integer questionsAnswered) {
		this.questionsAnswered = questionsAnswered;
	}

	public Integer getMediaUploaded() {
		return mediaUploaded;
	}

	public void setMediaUploaded(Integer mediaUploaded) {
		this.mediaUploaded = mediaUploaded;
	}

	public Integer getAudioNotesCount() {
		return audioNotesCount;
	}

	public void setAudioNotesCount(Integer audioNotesCount) {
		this.audioNotesCount = audioNotesCount;
	}

	public Integer getMissedMandatoryQuestions() {
		return missedMandatoryQuestions;
	}

	public void setMissedMandatoryQuestions(Integer missedMandatoryQuestions) {
		this.missedMandatoryQuestions = missedMandatoryQuestions;
	}

	public String getInteractionLocation() {
		return interactionLocation;
	}

	public void setInteractionLocation(String interactionLocation) {
		this.interactionLocation = interactionLocation;
	}

	public String getDeviceType() {
		return deviceType;
	}

	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}

	public String getInteractionNotes() {
		return interactionNotes;
	}

	public void setInteractionNotes(String interactionNotes) {
		this.interactionNotes = interactionNotes;
	}

	public String getSummaryHistory() {
		return summaryHistory;
	}

	public void setSummaryHistory(String summaryHistory) {
		this.summaryHistory = summaryHistory;
	}
    
    
}