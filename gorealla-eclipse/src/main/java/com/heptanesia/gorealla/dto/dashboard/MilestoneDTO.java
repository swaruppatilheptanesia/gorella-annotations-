package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MilestoneDTO {
    private String milestoneId;
    private String milestoneName;
    private String description;
    private String projectId;
    private String projectName;
    private LocalDate dueDate;
    private LocalDate completedDate;
    private String status; // NOT_STARTED, IN_PROGRESS, COMPLETED, DELAYED
    private BigDecimal completionPercentage;
    private String priority;
    private String owner;
    private List<String> dependencies;
    private List<String> deliverables;
    private Boolean isCritical;
    private Integer daysRemaining;
    private String healthStatus; // ON_TRACK, AT_RISK, DELAYED
    
    // Getters and Setters
    public String getMilestoneId() {
        return milestoneId;
    }
    
    public void setMilestoneId(String milestoneId) {
        this.milestoneId = milestoneId;
    }
    
    public String getMilestoneName() {
        return milestoneName;
    }
    
    public void setMilestoneName(String milestoneName) {
        this.milestoneName = milestoneName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public LocalDate getCompletedDate() {
        return completedDate;
    }
    
    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public String getOwner() {
        return owner;
    }
    
    public void setOwner(String owner) {
        this.owner = owner;
    }
    
    public List<String> getDependencies() {
        return dependencies;
    }
    
    public void setDependencies(List<String> dependencies) {
        this.dependencies = dependencies;
    }
    
    public List<String> getDeliverables() {
        return deliverables;
    }
    
    public void setDeliverables(List<String> deliverables) {
        this.deliverables = deliverables;
    }
    
    public Boolean getIsCritical() {
        return isCritical;
    }
    
    public void setIsCritical(Boolean isCritical) {
        this.isCritical = isCritical;
    }
    
    public Integer getDaysRemaining() {
        return daysRemaining;
    }
    
    public void setDaysRemaining(Integer daysRemaining) {
        this.daysRemaining = daysRemaining;
    }
    
    public String getHealthStatus() {
        return healthStatus;
    }
    
    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }
}