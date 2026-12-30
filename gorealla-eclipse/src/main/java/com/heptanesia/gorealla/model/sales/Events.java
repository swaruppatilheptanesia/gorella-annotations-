package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import com.heptanesia.gorealla.model.TreeNodes;
import com.heptanesia.gorealla.model.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "Events", indexes = {
    @Index(name = "idx_event_status", columnList = "EventStatus,ActiveFlag"),
    @Index(name = "idx_event_dates", columnList = "StartDate,EndDate"),
    @Index(name = "idx_event_manager", columnList = "EventManager,EventStatus"),
    @Index(name = "idx_linked_project", columnList = "LinkedProjectId,ActiveFlag"),
    @Index(name = "idx_event_type", columnList = "EventType,EventStatus")
})
public class Events extends BaseEntity {
    
    @Column(name = "EventName", length = 200, nullable = false)
    private String eventName;
    
    @Column(name = "EventDescription", columnDefinition = "TEXT")
    private String eventDescription;
    
    @Column(name = "EventType", length = 50)
    private String eventType = "Exhibition";
    
    // Optional link to existing projects
    @Column(name = "LinkedProjectId", length = 36)
    private String linkedProjectId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LinkedProjectId", insertable = false, updatable = false)
    private TreeNodes linkedProject;
    
    // Event Details
    @Column(name = "EventLocation", length = 500)
    private String eventLocation;
    
    @Column(name = "VenueDetails", columnDefinition = "TEXT")
    private String venueDetails;
    
    @Column(name = "StartDate", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "EndDate", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "TimeZone", length = 50)
    private String timeZone = "Asia/Kolkata";
    
    // Event Configuration
    @Column(name = "EventStatus", length = 50)
    private String eventStatus = "Planning";
    
    @Column(name = "EventManager", length = 36)
    private String eventManager;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventManager", insertable = false, updatable = false)
    private User eventManagerUser;
    
    // Checklist Configuration
    @Column(name = "HasChecklist")
    private Boolean hasChecklist = true;
    
    @Column(name = "ChecklistTemplateId", length = 36)
    private String checklistTemplateId;
    
    @Column(name = "AllowChecklistModification")
    private Boolean allowChecklistModification = true;
    
    // Event Metadata
    @Column(name = "BoothNumber", length = 50)
    private String boothNumber;
    
    @Column(name = "ExpectedFootfall")
    private Integer expectedFootfall;
    
    @Column(name = "TargetLeads")
    private Integer targetLeads;
    
    @Column(name = "EventBudget", precision = 15, scale = 2)
    private BigDecimal eventBudget;
    
    @Column(name = "EventTags", columnDefinition = "JSON")
    private String eventTags;
    
    // Constructors
    public Events() {
        super();
    }
    
    // Helper methods
    public boolean isOngoing() {
        LocalDate today = LocalDate.now();
        return !today.isBefore(startDate) && !today.isAfter(endDate);
    }
    
    public boolean isUpcoming() {
        return LocalDate.now().isBefore(startDate);
    }
    
    public boolean isCompleted() {
        return LocalDate.now().isAfter(endDate);
    }
    
    // Getters and Setters
    public String getEventName() {
        return eventName;
    }
    
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    
    public String getEventDescription() {
        return eventDescription;
    }
    
    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }
    
    public String getEventType() {
        return eventType;
    }
    
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
    
    public String getLinkedProjectId() {
        return linkedProjectId;
    }
    
    public void setLinkedProjectId(String linkedProjectId) {
        this.linkedProjectId = linkedProjectId;
    }
    
    public TreeNodes getLinkedProject() {
        return linkedProject;
    }
    
    public void setLinkedProject(TreeNodes linkedProject) {
        this.linkedProject = linkedProject;
    }
    
    public String getEventLocation() {
        return eventLocation;
    }
    
    public void setEventLocation(String eventLocation) {
        this.eventLocation = eventLocation;
    }
    
    public String getVenueDetails() {
        return venueDetails;
    }
    
    public void setVenueDetails(String venueDetails) {
        this.venueDetails = venueDetails;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public String getTimeZone() {
        return timeZone;
    }
    
    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }
    
    public String getEventStatus() {
        return eventStatus;
    }
    
    public void setEventStatus(String eventStatus) {
        this.eventStatus = eventStatus;
    }
    
    public String getEventManager() {
        return eventManager;
    }
    
    public void setEventManager(String eventManager) {
        this.eventManager = eventManager;
    }
    
    public User getEventManagerUser() {
        return eventManagerUser;
    }
    
    public void setEventManagerUser(User eventManagerUser) {
        this.eventManagerUser = eventManagerUser;
    }
    
    public Boolean getHasChecklist() {
        return hasChecklist;
    }
    
    public void setHasChecklist(Boolean hasChecklist) {
        this.hasChecklist = hasChecklist;
    }
    
    public String getChecklistTemplateId() {
        return checklistTemplateId;
    }
    
    public void setChecklistTemplateId(String checklistTemplateId) {
        this.checklistTemplateId = checklistTemplateId;
    }
    
    public Boolean getAllowChecklistModification() {
        return allowChecklistModification;
    }
    
    public void setAllowChecklistModification(Boolean allowChecklistModification) {
        this.allowChecklistModification = allowChecklistModification;
    }
    
    public String getBoothNumber() {
        return boothNumber;
    }
    
    public void setBoothNumber(String boothNumber) {
        this.boothNumber = boothNumber;
    }
    
    public Integer getExpectedFootfall() {
        return expectedFootfall;
    }
    
    public void setExpectedFootfall(Integer expectedFootfall) {
        this.expectedFootfall = expectedFootfall;
    }
    
    public Integer getTargetLeads() {
        return targetLeads;
    }
    
    public void setTargetLeads(Integer targetLeads) {
        this.targetLeads = targetLeads;
    }
    
    public BigDecimal getEventBudget() {
        return eventBudget;
    }
    
    public void setEventBudget(BigDecimal eventBudget) {
        this.eventBudget = eventBudget;
    }
    
    public String getEventTags() {
        return eventTags;
    }
    
    public void setEventTags(String eventTags) {
        this.eventTags = eventTags;
    }
}
