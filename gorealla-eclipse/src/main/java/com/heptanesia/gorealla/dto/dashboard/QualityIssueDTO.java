package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class QualityIssueDTO {
    private String issueId;
    private String issueType; // DEFECT, NON_CONFORMANCE, SAFETY, REWORK
    private String severity; // CRITICAL, HIGH, MEDIUM, LOW
    private String status; // OPEN, IN_PROGRESS, RESOLVED, CLOSED
    private String title;
    private String description;
    private String nodeId;
    private String nodeName;
    private String reportedBy;
    private LocalDateTime reportedAt;
    private String assignedTo;
    private LocalDateTime resolvedAt;
    private String resolution;
    private List<String> affectedAreas;
    private String rootCause;
    private String correctiveAction;
    private String preventiveAction;
    private Integer daysOpen;
    private Boolean isRecurring;
    private List<String> relatedIssues;
    private List<String> attachmentIds;
    
    // Getters and Setters
    public String getIssueId() {
        return issueId;
    }
    
    public void setIssueId(String issueId) {
        this.issueId = issueId;
    }
    
    public String getIssueType() {
        return issueType;
    }
    
    public void setIssueType(String issueType) {
        this.issueType = issueType;
    }
    
    public String getSeverity() {
        return severity;
    }
    
    public void setSeverity(String severity) {
        this.severity = severity;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
    
    public String getReportedBy() {
        return reportedBy;
    }
    
    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }
    
    public LocalDateTime getReportedAt() {
        return reportedAt;
    }
    
    public void setReportedAt(LocalDateTime reportedAt) {
        this.reportedAt = reportedAt;
    }
    
    public String getAssignedTo() {
        return assignedTo;
    }
    
    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }
    
    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }
    
    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
    
    public String getResolution() {
        return resolution;
    }
    
    public void setResolution(String resolution) {
        this.resolution = resolution;
    }
    
    public List<String> getAffectedAreas() {
        return affectedAreas;
    }
    
    public void setAffectedAreas(List<String> affectedAreas) {
        this.affectedAreas = affectedAreas;
    }
    
    public String getRootCause() {
        return rootCause;
    }
    
    public void setRootCause(String rootCause) {
        this.rootCause = rootCause;
    }
    
    public String getCorrectiveAction() {
        return correctiveAction;
    }
    
    public void setCorrectiveAction(String correctiveAction) {
        this.correctiveAction = correctiveAction;
    }
    
    public String getPreventiveAction() {
        return preventiveAction;
    }
    
    public void setPreventiveAction(String preventiveAction) {
        this.preventiveAction = preventiveAction;
    }
    
    public Integer getDaysOpen() {
        return daysOpen;
    }
    
    public void setDaysOpen(Integer daysOpen) {
        this.daysOpen = daysOpen;
    }
    
    public Boolean getIsRecurring() {
        return isRecurring;
    }
    
    public void setIsRecurring(Boolean isRecurring) {
        this.isRecurring = isRecurring;
    }
    
    public List<String> getRelatedIssues() {
        return relatedIssues;
    }
    
    public void setRelatedIssues(List<String> relatedIssues) {
        this.relatedIssues = relatedIssues;
    }
    
    public List<String> getAttachmentIds() {
        return attachmentIds;
    }
    
    public void setAttachmentIds(List<String> attachmentIds) {
        this.attachmentIds = attachmentIds;
    }
}