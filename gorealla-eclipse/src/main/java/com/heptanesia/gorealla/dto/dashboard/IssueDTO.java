package com.heptanesia.gorealla.dto.dashboard;

import java.time.LocalDateTime;

public class IssueDTO {
    private String issueId;
    private String issueType;
    private String description;
    private String severity;
    private String status;
    private LocalDateTime reportedDate;
    private String reportedBy;
    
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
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
    
    public LocalDateTime getReportedDate() {
        return reportedDate;
    }
    
    public void setReportedDate(LocalDateTime reportedDate) {
        this.reportedDate = reportedDate;
    }
    
    public String getReportedBy() {
        return reportedBy;
    }
    
    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }
}