package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "LeadActivityLog",
    indexes = {
        @Index(name = "idx_event_lead_activity", columnList = "EventLeadId,ActivityTimestamp"),
        @Index(name = "idx_activity_type", columnList = "ActivityType,ActivityTimestamp"),
        @Index(name = "idx_actor", columnList = "ActorType,ActorId,ActivityTimestamp"),
        @Index(name = "idx_related_entity", columnList = "RelatedEntityType,RelatedEntityId")
    })
public class LeadActivityLog extends BaseEntity {
    
    @Column(name = "EventLeadId", length = 36, nullable = false)
    private String eventLeadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventLeadId", insertable = false, updatable = false)
    private EventLeads eventLead;
    
    @Column(name = "ActivityType", length = 50, nullable = false)
    private String activityType;
    
    @Column(name = "ActivityCategory", length = 50)
    private String activityCategory;
    
    @Column(name = "ActivityTimestamp")
    private LocalDateTime activityTimestamp;
    
    @Column(name = "ActorType", length = 20, nullable = false)
    private String actorType;
    
    @Column(name = "ActorId", length = 36)
    private String actorId;
    
    @Column(name = "ActivityDescription", columnDefinition = "TEXT")
    private String activityDescription;
    
    @Column(name = "RelatedEntityType", length = 50)
    private String relatedEntityType;
    
    @Column(name = "RelatedEntityId", length = 36)
    private String relatedEntityId;
    
    @Column(name = "ActivityMetadata", columnDefinition = "JSON")
    private String activityMetadata;
    
    @Column(name = "ActivityDuration")
    private Integer activityDuration;
    
    public LeadActivityLog() {
        super();
        this.activityTimestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getEventLeadId() { return eventLeadId; }
    public void setEventLeadId(String eventLeadId) { this.eventLeadId = eventLeadId; }
    
    public EventLeads getEventLead() { return eventLead; }
    public void setEventLead(EventLeads eventLead) { this.eventLead = eventLead; }
    
    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }
    
    public String getActivityCategory() { return activityCategory; }
    public void setActivityCategory(String activityCategory) { this.activityCategory = activityCategory; }
    
    public LocalDateTime getActivityTimestamp() { return activityTimestamp; }
    public void setActivityTimestamp(LocalDateTime activityTimestamp) { this.activityTimestamp = activityTimestamp; }
    
    public String getActorType() { return actorType; }
    public void setActorType(String actorType) { this.actorType = actorType; }
    
    public String getActorId() { return actorId; }
    public void setActorId(String actorId) { this.actorId = actorId; }
    
    public String getActivityDescription() { return activityDescription; }
    public void setActivityDescription(String activityDescription) { this.activityDescription = activityDescription; }
    
    public String getRelatedEntityType() { return relatedEntityType; }
    public void setRelatedEntityType(String relatedEntityType) { this.relatedEntityType = relatedEntityType; }
    
    public String getRelatedEntityId() { return relatedEntityId; }
    public void setRelatedEntityId(String relatedEntityId) { this.relatedEntityId = relatedEntityId; }
    
    public String getActivityMetadata() { return activityMetadata; }
    public void setActivityMetadata(String activityMetadata) { this.activityMetadata = activityMetadata; }
    
    public Integer getActivityDuration() { return activityDuration; }
    public void setActivityDuration(Integer activityDuration) { this.activityDuration = activityDuration; }
}