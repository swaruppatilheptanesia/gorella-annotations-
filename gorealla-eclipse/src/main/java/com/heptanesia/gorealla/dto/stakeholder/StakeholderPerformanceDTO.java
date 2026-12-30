package com.heptanesia.gorealla.dto.stakeholder;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StakeholderPerformanceDTO {
    private String stakeholderId;
    private String stakeholderName;
    private BigDecimal averageRating;
    private Integer totalProjects;
    private Integer completedOnTime;
    private Integer delayedProjects;
    private BigDecimal onTimePercentage;
    private BigDecimal totalContractValue;
    private int completedAssignments;
    private int totalAssignments;
    private BigDecimal averageCompletions;
    private BigDecimal averageProjectValue;
    private List<ProjectPerformance> recentProjects;
    
    // Inner class for project performance
    public static class ProjectPerformance {
        private String projectName;
        private LocalDate startDate;
        private LocalDate endDate;
        private String status;
        private BigDecimal completionPercentage;
        private Boolean wasDelayed;
        
        // Getters and Setters
        public String getProjectName() {
            return projectName;
        }
        
        public void setProjectName(String projectName) {
            this.projectName = projectName;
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
        
        public Boolean getWasDelayed() {
            return wasDelayed;
        }
        
        public void setWasDelayed(Boolean wasDelayed) {
            this.wasDelayed = wasDelayed;
        }
    }
    
    // Getters and Setters
    public String getStakeholderId() {
        return stakeholderId;
    }
    
    public void setStakeholderId(String stakeholderId) {
        this.stakeholderId = stakeholderId;
    }
    
    public String getStakeholderName() {
        return stakeholderName;
    }
    
    public void setStakeholderName(String stakeholderName) {
        this.stakeholderName = stakeholderName;
    }
    
    public BigDecimal getAverageRating() {
        return averageRating;
    }
    
    public void setAverageRating(BigDecimal averageRating) {
        this.averageRating = averageRating;
    }
    
    public Integer getTotalProjects() {
        return totalProjects;
    }
    
    public void setTotalProjects(Integer totalProjects) {
        this.totalProjects = totalProjects;
    }
    
    public Integer getCompletedOnTime() {
        return completedOnTime;
    }
    
    public void setCompletedOnTime(Integer completedOnTime) {
        this.completedOnTime = completedOnTime;
    }
    
    public Integer getDelayedProjects() {
        return delayedProjects;
    }
    
    public void setDelayedProjects(Integer delayedProjects) {
        this.delayedProjects = delayedProjects;
    }
    
    public BigDecimal getOnTimePercentage() {
        return onTimePercentage;
    }
    
    public void setOnTimePercentage(BigDecimal onTimePercentage) {
        this.onTimePercentage = onTimePercentage;
    }
    
    public BigDecimal getTotalContractValue() {
        return totalContractValue;
    }
    
    public void setTotalContractValue(BigDecimal totalContractValue) {
        this.totalContractValue = totalContractValue;
    }
    
    public int getCompletedAssignments() {
        return completedAssignments;
    }
    
    public void setCompletedAssignments(int completedAssignments) {
        this.completedAssignments = completedAssignments;
    }
    
    public int getTotalAssignments() {
        return totalAssignments;
    }
    
    public void setAverageCompletion(BigDecimal averageCompletions) {
        this.averageCompletions = averageCompletions;
    }
    
    public BigDecimal getAverageCompletion() {
        return averageCompletions;
    }
    
    public void setTotalAssignments(int totalAssignments) {
        this.totalAssignments = totalAssignments;
    }
    
    public BigDecimal getAverageProjectValue() {
        return averageProjectValue;
    }
    
    public void setAverageProjectValue(BigDecimal averageProjectValue) {
        this.averageProjectValue = averageProjectValue;
    }
    
    public List<ProjectPerformance> getRecentProjects() {
        return recentProjects;
    }
    
    public void setRecentProjects(List<ProjectPerformance> recentProjects) {
        this.recentProjects = recentProjects;
    }
}