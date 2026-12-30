package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "FollowUpActivity",
    indexes = {
        @Index(name = "idx_event_lead_followup", columnList = "EventLeadId,FollowUpDate"),
        @Index(name = "idx_next_followup_date", columnList = "NextFollowUpDate")
    })
public class FollowUpActivity extends BaseEntity {

    @Column(name = "EventLeadId", length = 36, nullable = false)
    private String eventLeadId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventLeadId", insertable = false, updatable = false)
    private EventLeads eventLead;

    @Column(name = "ActivityType", length = 50, nullable = false)
    private String activityType;

    @Column(name = "ActivityDescription", columnDefinition = "TEXT")
    private String activityDescription;

    @Column(name = "NextFollowUpDate")
    private LocalDate nextFollowUpDate;

    @Column(name = "FollowUpDate")
    private LocalDate followUpDate;

    public String getEventLeadId() {
        return eventLeadId;
    }

    public void setEventLeadId(String eventLeadId) {
        this.eventLeadId = eventLeadId;
    }

    public EventLeads getEventLead() {
        return eventLead;
    }

    public void setEventLead(EventLeads eventLead) {
        this.eventLead = eventLead;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getActivityDescription() {
        return activityDescription;
    }

    public void setActivityDescription(String activityDescription) {
        this.activityDescription = activityDescription;
    }

    public LocalDate getNextFollowUpDate() {
        return nextFollowUpDate;
    }

    public void setNextFollowUpDate(LocalDate nextFollowUpDate) {
        this.nextFollowUpDate = nextFollowUpDate;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(LocalDate followUpDate) {
        this.followUpDate = followUpDate;
    }
}
