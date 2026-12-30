package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StakeholderPerformanceDTO {
    private String stakeholderId;
    private String stakeholderName;
    private String stakeholderType; // CONTRACTOR, SUPPLIER, CONSULTANT, etc.
    private String specialization;
    private BigDecimal rating;
    private Boolean isPreferred;
    
    // Performance Metrics
    private Integer totalProjects;
    private Integer completedProjects;
    private Integer activeProjects;
    private Integer completedOnTime;
    private Integer delayedProjects;
    private BigDecimal onTimePercentage;
    
    // Financial Metrics
    private BigDecimal totalContractValue;
    private BigDecimal averageProjectValue;
    private BigDecimal totalPaidAmount;
    private BigDecimal outstandingAmount;
    
    // Quality Metrics
    private BigDecimal qualityScore;
    private Integer issuesReported;
    private Integer issuesResolved;
    private BigDecimal defectRate;
    
    // Efficiency Metrics
    private Integer averageProjectDuration;
    private BigDecimal costEfficiency;
    private BigDecimal resourceUtilization;
    
    // Recent Projects
    private List<ProjectPerformance> recentProjects;
    
    // Trends
    private String performanceTrend; // IMPROVING, STABLE, DECLINING
    private LocalDate lastEvaluationDate;
    
    // Inner class for project performance
    public static class ProjectPerformance {
        private String projectId;
        private String projectName;
        private BigDecimal completionPercentage;
        private String status;
        private LocalDate startDate;
        private LocalDate endDate;
        private BigDecimal contractValue;
        private Boolean wasOnTime;
        private BigDecimal qualityScore;
        
        // Getters and Setters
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
        
        public BigDecimal getCompletionPercentage() {
            return completionPercentage;
        }
        
        public void setCompletionPercentage(BigDecimal completionPercentage) {
            this.completionPercentage = completionPercentage;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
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
        
        public BigDecimal getContractValue() {
            return contractValue;
        }
        
        public void setContractValue(BigDecimal contractValue) {
            this.contractValue = contractValue;
        }
        
        public Boolean getWasOnTime() {
            return wasOnTime;
        }
        
        public void setWasOnTime(Boolean wasOnTime) {
            this.wasOnTime = wasOnTime;
        }
        
        public BigDecimal getQualityScore() {
            return qualityScore;
        }
        
        public void setQualityScore(BigDecimal qualityScore) {
            this.qualityScore = qualityScore;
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
    
    public String getStakeholderType() {
        return stakeholderType;
    }
    
    public void setStakeholderType(String stakeholderType) {
        this.stakeholderType = stakeholderType;
    }
    
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public BigDecimal getRating() {
        return rating;
    }
    
    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }
    
    public Boolean getIsPreferred() {
        return isPreferred;
    }
    
    public void setIsPreferred(Boolean isPreferred) {
        this.isPreferred = isPreferred;
    }
    
    public Integer getTotalProjects() {
        return totalProjects;
    }
    
    public void setTotalProjects(Integer totalProjects) {
        this.totalProjects = totalProjects;
    }
    
    public Integer getCompletedProjects() {
        return completedProjects;
    }
    
    public void setCompletedProjects(Integer completedProjects) {
        this.completedProjects = completedProjects;
    }
    
    public Integer getActiveProjects() {
        return activeProjects;
    }
    
    public void setActiveProjects(Integer activeProjects) {
        this.activeProjects = activeProjects;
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
    
    public BigDecimal getAverageProjectValue() {
        return averageProjectValue;
    }
    
    public void setAverageProjectValue(BigDecimal averageProjectValue) {
        this.averageProjectValue = averageProjectValue;
    }
    
    public BigDecimal getTotalPaidAmount() {
        return totalPaidAmount;
    }
    
    public void setTotalPaidAmount(BigDecimal totalPaidAmount) {
        this.totalPaidAmount = totalPaidAmount;
    }
    
    public BigDecimal getOutstandingAmount() {
        return outstandingAmount;
    }
    
    public void setOutstandingAmount(BigDecimal outstandingAmount) {
        this.outstandingAmount = outstandingAmount;
    }
    
    public BigDecimal getQualityScore() {
        return qualityScore;
    }
    
    public void setQualityScore(BigDecimal qualityScore) {
        this.qualityScore = qualityScore;
    }
    
    public Integer getIssuesReported() {
        return issuesReported;
    }
    
    public void setIssuesReported(Integer issuesReported) {
        this.issuesReported = issuesReported;
    }
    
    public Integer getIssuesResolved() {
        return issuesResolved;
    }
    
    public void setIssuesResolved(Integer issuesResolved) {
        this.issuesResolved = issuesResolved;
    }
    
    public BigDecimal getDefectRate() {
        return defectRate;
    }
    
    public void setDefectRate(BigDecimal defectRate) {
        this.defectRate = defectRate;
    }
    
    public Integer getAverageProjectDuration() {
        return averageProjectDuration;
    }
    
    public void setAverageProjectDuration(Integer averageProjectDuration) {
        this.averageProjectDuration = averageProjectDuration;
    }
    
    public BigDecimal getCostEfficiency() {
        return costEfficiency;
    }
    
    public void setCostEfficiency(BigDecimal costEfficiency) {
        this.costEfficiency = costEfficiency;
    }
    
    public BigDecimal getResourceUtilization() {
        return resourceUtilization;
    }
    
    public void setResourceUtilization(BigDecimal resourceUtilization) {
        this.resourceUtilization = resourceUtilization;
    }
    
    public List<ProjectPerformance> getRecentProjects() {
        return recentProjects;
    }
    
    public void setRecentProjects(List<ProjectPerformance> recentProjects) {
        this.recentProjects = recentProjects;
    }
    
    public String getPerformanceTrend() {
        return performanceTrend;
    }
    
    public void setPerformanceTrend(String performanceTrend) {
        this.performanceTrend = performanceTrend;
    }
    
    public LocalDate getLastEvaluationDate() {
        return lastEvaluationDate;
    }
    
    public void setLastEvaluationDate(LocalDate lastEvaluationDate) {
        this.lastEvaluationDate = lastEvaluationDate;
    }
}