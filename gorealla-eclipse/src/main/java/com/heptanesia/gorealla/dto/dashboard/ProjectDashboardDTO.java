package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProjectDashboardDTO {
    private String projectId;
    private String projectName;
    private String projectType;
    private String projectManagerName;
    
    // Overall Progress
    private BigDecimal overallCompletionPercentage;
    private String overallStatus;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer daysRemaining;
    private Boolean isDelayed;
    
    // Financial Summary
    private BigDecimal budgetAmount;
    private BigDecimal actualCost;
    private BigDecimal costVariance;
    private BigDecimal costVariancePercentage;
    
    // Node Statistics
    private Integer totalNodes;
    private Integer completedNodes;
    private Integer inProgressNodes;
    private Integer notStartedNodes;
    private Integer delayedNodes;
    
    // Task Statistics
    private Integer totalTasks;
    private Integer completedTasks;
    private Integer overdueTasks;
    private Integer upcomingTasks;
    
    // Recent Activities
    private List<ActivityDTO> recentActivities;
    
    // Critical Path
    private List<CriticalNodeDTO> criticalPath;
    
    // Risk Indicators
    private List<RiskIndicatorDTO> riskIndicators;
    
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
    
    public String getProjectType() {
        return projectType;
    }
    
    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }
    
    public String getProjectManagerName() {
        return projectManagerName;
    }
    
    public void setProjectManagerName(String projectManagerName) {
        this.projectManagerName = projectManagerName;
    }
    
    public BigDecimal getOverallCompletionPercentage() {
        return overallCompletionPercentage;
    }
    
    public void setOverallCompletionPercentage(BigDecimal overallCompletionPercentage) {
        this.overallCompletionPercentage = overallCompletionPercentage;
    }
    
    public String getOverallStatus() {
        return overallStatus;
    }
    
    public void setOverallStatus(String overallStatus) {
        this.overallStatus = overallStatus;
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
    
    public Integer getDaysRemaining() {
        return daysRemaining;
    }
    
    public void setDaysRemaining(Integer daysRemaining) {
        this.daysRemaining = daysRemaining;
    }
    
    public Boolean getIsDelayed() {
        return isDelayed;
    }
    
    public void setIsDelayed(Boolean isDelayed) {
        this.isDelayed = isDelayed;
    }
    
    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }
    
    public void setBudgetAmount(BigDecimal budgetAmount) {
        this.budgetAmount = budgetAmount;
    }
    
    public BigDecimal getActualCost() {
        return actualCost;
    }
    
    public void setActualCost(BigDecimal actualCost) {
        this.actualCost = actualCost;
    }
    
    public BigDecimal getCostVariance() {
        return costVariance;
    }
    
    public void setCostVariance(BigDecimal costVariance) {
        this.costVariance = costVariance;
    }
    
    public BigDecimal getCostVariancePercentage() {
        return costVariancePercentage;
    }
    
    public void setCostVariancePercentage(BigDecimal costVariancePercentage) {
        this.costVariancePercentage = costVariancePercentage;
    }
    
    public Integer getTotalNodes() {
        return totalNodes;
    }
    
    public void setTotalNodes(Integer totalNodes) {
        this.totalNodes = totalNodes;
    }
    
    public Integer getCompletedNodes() {
        return completedNodes;
    }
    
    public void setCompletedNodes(Integer completedNodes) {
        this.completedNodes = completedNodes;
    }
    
    public Integer getInProgressNodes() {
        return inProgressNodes;
    }
    
    public void setInProgressNodes(Integer inProgressNodes) {
        this.inProgressNodes = inProgressNodes;
    }
    
    public Integer getNotStartedNodes() {
        return notStartedNodes;
    }
    
    public void setNotStartedNodes(Integer notStartedNodes) {
        this.notStartedNodes = notStartedNodes;
    }
    
    public Integer getDelayedNodes() {
        return delayedNodes;
    }
    
    public void setDelayedNodes(Integer delayedNodes) {
        this.delayedNodes = delayedNodes;
    }
    
    public Integer getTotalTasks() {
        return totalTasks;
    }
    
    public void setTotalTasks(Integer totalTasks) {
        this.totalTasks = totalTasks;
    }
    
    public Integer getCompletedTasks() {
        return completedTasks;
    }
    
    public void setCompletedTasks(Integer completedTasks) {
        this.completedTasks = completedTasks;
    }
    
    public Integer getOverdueTasks() {
        return overdueTasks;
    }
    
    public void setOverdueTasks(Integer overdueTasks) {
        this.overdueTasks = overdueTasks;
    }
    
    public Integer getUpcomingTasks() {
        return upcomingTasks;
    }
    
    public void setUpcomingTasks(Integer upcomingTasks) {
        this.upcomingTasks = upcomingTasks;
    }
    
    public List<ActivityDTO> getRecentActivities() {
        return recentActivities;
    }
    
    public void setRecentActivities(List<ActivityDTO> recentActivities) {
        this.recentActivities = recentActivities;
    }
    
    public List<CriticalNodeDTO> getCriticalPath() {
        return criticalPath;
    }
    
    public void setCriticalPath(List<CriticalNodeDTO> criticalPath) {
        this.criticalPath = criticalPath;
    }
    
    public List<RiskIndicatorDTO> getRiskIndicators() {
        return riskIndicators;
    }
    
    public void setRiskIndicators(List<RiskIndicatorDTO> riskIndicators) {
        this.riskIndicators = riskIndicators;
    }
}