package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import com.heptanesia.gorealla.model.User;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "EventTeams", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_event_user_active", columnNames = {"EventId", "UserId", "IsActive"}),
        @UniqueConstraint(name = "uk_event_external_active", columnNames = {"EventId", "ExternalPersonId", "IsActive"})
    },
    indexes = {
        @Index(name = "idx_event_teams", columnList = "EventId,IsActive,ActiveFlag"),
        @Index(name = "idx_user_events", columnList = "UserId,IsActive"),
        @Index(name = "idx_external_events", columnList = "ExternalPersonId,IsActive"),
        @Index(name = "idx_event_role", columnList = "EventId,EventRole,IsActive"),
        @Index(name = "idx_member_type", columnList = "MemberType,IsActive")
    })
public class EventTeams extends BaseEntity {
    
    @Column(name = "EventId", length = 36, nullable = false)
    private String eventId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventId", insertable = false, updatable = false)
    private Events event;
    
    // Team Member (Either User or ExternalPerson)
    @Column(name = "MemberType", length = 20, nullable = false)
    private String memberType; // User, ExternalPerson
    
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
    
    // Role in this event
    @Column(name = "EventRole", length = 50, nullable = false)
    private String eventRole; // SalesRep, Supervisor, Head
    
    // Assignment Details
    @Column(name = "AssignmentDate", nullable = false)
    private LocalDate assignmentDate;
    
    @Column(name = "RemovedDate")
    private LocalDate removedDate;
    
    @Column(name = "IsActive")
    private Boolean isActive = true;
    
    @Column(name = "AssignmentNotes", columnDefinition = "TEXT")
    private String assignmentNotes;
    
    // Performance Targets
    @Column(name = "TargetLeads")
    private Integer targetLeads;
    
    @Column(name = "TargetQuality", length = 20)
    private String targetQuality;
    
    public EventTeams() {
        super();
    }
    
    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    
    public Events getEvent() { return event; }
    public void setEvent(Events event) { this.event = event; }
    
    public String getMemberType() { return memberType; }
    public void setMemberType(String memberType) { this.memberType = memberType; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public String getExternalPersonId() { return externalPersonId; }
    public void setExternalPersonId(String externalPersonId) { this.externalPersonId = externalPersonId; }
    
    public ExternalPeople getExternalPerson() { return externalPerson; }
    public void setExternalPerson(ExternalPeople externalPerson) { this.externalPerson = externalPerson; }
    
    public String getEventRole() { return eventRole; }
    public void setEventRole(String eventRole) { this.eventRole = eventRole; }
    
    public LocalDate getAssignmentDate() { return assignmentDate; }
    public void setAssignmentDate(LocalDate assignmentDate) { this.assignmentDate = assignmentDate; }
    
    public LocalDate getRemovedDate() { return removedDate; }
    public void setRemovedDate(LocalDate removedDate) { this.removedDate = removedDate; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public String getAssignmentNotes() { return assignmentNotes; }
    public void setAssignmentNotes(String assignmentNotes) { this.assignmentNotes = assignmentNotes; }
    
    public Integer getTargetLeads() { return targetLeads; }
    public void setTargetLeads(Integer targetLeads) { this.targetLeads = targetLeads; }
    
    public String getTargetQuality() { return targetQuality; }
    public void setTargetQuality(String targetQuality) { this.targetQuality = targetQuality; }
}