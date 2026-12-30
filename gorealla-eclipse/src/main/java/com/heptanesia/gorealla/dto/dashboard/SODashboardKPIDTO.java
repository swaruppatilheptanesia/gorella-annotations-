package com.heptanesia.gorealla.dto.dashboard;

import java.math.BigDecimal;

/**
 * DTO for Site Operations Dashboard KPI Summary
 * Contains high-level metrics for executive overview
 */
public class SODashboardKPIDTO {
    
    // Progress Metrics
    private BigDecimal overallProgressPercentage;
    private Integer totalNodes;
    private Integer completedNodes;
    private Integer inProgressNodes;
    private Integer notStartedNodes;
    private Integer onHoldNodes;
    private BigDecimal progressTrend; // Percentage change from previous period
    
    // Budget Metrics
    private BigDecimal totalBudget;
    private BigDecimal totalActualCost;
    private BigDecimal budgetRemaining;
    private BigDecimal budgetUtilizationPercentage;
    private BigDecimal budgetVariancePercentage;
    private Integer overBudgetNodes;
    private Integer underBudgetNodes;
    
    // Timeline Metrics
    private String timelineStatus; // On Track, At Risk, Delayed
    private Integer totalDelayedNodes;
    private Integer criticalDelayedNodes;
    private Integer averageDelayDays;
    private Integer nodesOnTrack;
    private Integer nodesBehindSchedule;
    private Integer nodesAheadOfSchedule;
    
    // Quality & Issues Metrics
    private Integer totalActiveIssues;
    private Integer criticalIssues;
    private Integer highPriorityIssues;
    private Integer mediumPriorityIssues;
    private Integer lowPriorityIssues;
    private BigDecimal issueResolutionRate;
    
    // Activity Metrics
    private Integer totalUpdatesToday;
    private Integer totalUpdatesThisWeek;
    private Integer totalUpdatesThisMonth;
    private Integer activeUsers;
    
    // Risk Assessment
    private String overallRiskLevel; // Low, Medium, High, Critical
    private Integer highRiskNodes;
    private Integer mediumRiskNodes;
    private Integer lowRiskNodes;
    
    // Resource Utilization
    private Integer totalAssignedUsers;
    private Integer totalAssignedStakeholders;
    private BigDecimal resourceUtilizationPercentage;
    
    // Constructors
    public SODashboardKPIDTO() {
    }

    // Getters and Setters
    public BigDecimal getOverallProgressPercentage() {
        return overallProgressPercentage;
    }

    public void setOverallProgressPercentage(BigDecimal overallProgressPercentage) {
        this.overallProgressPercentage = overallProgressPercentage;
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

    public Integer getOnHoldNodes() {
        return onHoldNodes;
    }

    public void setOnHoldNodes(Integer onHoldNodes) {
        this.onHoldNodes = onHoldNodes;
    }

    public BigDecimal getProgressTrend() {
        return progressTrend;
    }

    public void setProgressTrend(BigDecimal progressTrend) {
        this.progressTrend = progressTrend;
    }

    public BigDecimal getTotalBudget() {
        return totalBudget;
    }

    public void setTotalBudget(BigDecimal totalBudget) {
        this.totalBudget = totalBudget;
    }

    public BigDecimal getTotalActualCost() {
        return totalActualCost;
    }

    public void setTotalActualCost(BigDecimal totalActualCost) {
        this.totalActualCost = totalActualCost;
    }

    public BigDecimal getBudgetRemaining() {
        return budgetRemaining;
    }

    public void setBudgetRemaining(BigDecimal budgetRemaining) {
        this.budgetRemaining = budgetRemaining;
    }

    public BigDecimal getBudgetUtilizationPercentage() {
        return budgetUtilizationPercentage;
    }

    public void setBudgetUtilizationPercentage(BigDecimal budgetUtilizationPercentage) {
        this.budgetUtilizationPercentage = budgetUtilizationPercentage;
    }

    public BigDecimal getBudgetVariancePercentage() {
        return budgetVariancePercentage;
    }

    public void setBudgetVariancePercentage(BigDecimal budgetVariancePercentage) {
        this.budgetVariancePercentage = budgetVariancePercentage;
    }

    public Integer getOverBudgetNodes() {
        return overBudgetNodes;
    }

    public void setOverBudgetNodes(Integer overBudgetNodes) {
        this.overBudgetNodes = overBudgetNodes;
    }

    public Integer getUnderBudgetNodes() {
        return underBudgetNodes;
    }

    public void setUnderBudgetNodes(Integer underBudgetNodes) {
        this.underBudgetNodes = underBudgetNodes;
    }

    public String getTimelineStatus() {
        return timelineStatus;
    }

    public void setTimelineStatus(String timelineStatus) {
        this.timelineStatus = timelineStatus;
    }

    public Integer getTotalDelayedNodes() {
        return totalDelayedNodes;
    }

    public void setTotalDelayedNodes(Integer totalDelayedNodes) {
        this.totalDelayedNodes = totalDelayedNodes;
    }

    public Integer getCriticalDelayedNodes() {
        return criticalDelayedNodes;
    }

    public void setCriticalDelayedNodes(Integer criticalDelayedNodes) {
        this.criticalDelayedNodes = criticalDelayedNodes;
    }

    public Integer getAverageDelayDays() {
        return averageDelayDays;
    }

    public void setAverageDelayDays(Integer averageDelayDays) {
        this.averageDelayDays = averageDelayDays;
    }

    public Integer getNodesOnTrack() {
        return nodesOnTrack;
    }

    public void setNodesOnTrack(Integer nodesOnTrack) {
        this.nodesOnTrack = nodesOnTrack;
    }

    public Integer getNodesBehindSchedule() {
        return nodesBehindSchedule;
    }

    public void setNodesBehindSchedule(Integer nodesBehindSchedule) {
        this.nodesBehindSchedule = nodesBehindSchedule;
    }

    public Integer getNodesAheadOfSchedule() {
        return nodesAheadOfSchedule;
    }

    public void setNodesAheadOfSchedule(Integer nodesAheadOfSchedule) {
        this.nodesAheadOfSchedule = nodesAheadOfSchedule;
    }

    public Integer getTotalActiveIssues() {
        return totalActiveIssues;
    }

    public void setTotalActiveIssues(Integer totalActiveIssues) {
        this.totalActiveIssues = totalActiveIssues;
    }

    public Integer getCriticalIssues() {
        return criticalIssues;
    }

    public void setCriticalIssues(Integer criticalIssues) {
        this.criticalIssues = criticalIssues;
    }

    public Integer getHighPriorityIssues() {
        return highPriorityIssues;
    }

    public void setHighPriorityIssues(Integer highPriorityIssues) {
        this.highPriorityIssues = highPriorityIssues;
    }

    public Integer getMediumPriorityIssues() {
        return mediumPriorityIssues;
    }

    public void setMediumPriorityIssues(Integer mediumPriorityIssues) {
        this.mediumPriorityIssues = mediumPriorityIssues;
    }

    public Integer getLowPriorityIssues() {
        return lowPriorityIssues;
    }

    public void setLowPriorityIssues(Integer lowPriorityIssues) {
        this.lowPriorityIssues = lowPriorityIssues;
    }

    public BigDecimal getIssueResolutionRate() {
        return issueResolutionRate;
    }

    public void setIssueResolutionRate(BigDecimal issueResolutionRate) {
        this.issueResolutionRate = issueResolutionRate;
    }

    public Integer getTotalUpdatesToday() {
        return totalUpdatesToday;
    }

    public void setTotalUpdatesToday(Integer totalUpdatesToday) {
        this.totalUpdatesToday = totalUpdatesToday;
    }

    public Integer getTotalUpdatesThisWeek() {
        return totalUpdatesThisWeek;
    }

    public void setTotalUpdatesThisWeek(Integer totalUpdatesThisWeek) {
        this.totalUpdatesThisWeek = totalUpdatesThisWeek;
    }

    public Integer getTotalUpdatesThisMonth() {
        return totalUpdatesThisMonth;
    }

    public void setTotalUpdatesThisMonth(Integer totalUpdatesThisMonth) {
        this.totalUpdatesThisMonth = totalUpdatesThisMonth;
    }

    public Integer getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(Integer activeUsers) {
        this.activeUsers = activeUsers;
    }

    public String getOverallRiskLevel() {
        return overallRiskLevel;
    }

    public void setOverallRiskLevel(String overallRiskLevel) {
        this.overallRiskLevel = overallRiskLevel;
    }

    public Integer getHighRiskNodes() {
        return highRiskNodes;
    }

    public void setHighRiskNodes(Integer highRiskNodes) {
        this.highRiskNodes = highRiskNodes;
    }

    public Integer getMediumRiskNodes() {
        return mediumRiskNodes;
    }

    public void setMediumRiskNodes(Integer mediumRiskNodes) {
        this.mediumRiskNodes = mediumRiskNodes;
    }

    public Integer getLowRiskNodes() {
        return lowRiskNodes;
    }

    public void setLowRiskNodes(Integer lowRiskNodes) {
        this.lowRiskNodes = lowRiskNodes;
    }

    public Integer getTotalAssignedUsers() {
        return totalAssignedUsers;
    }

    public void setTotalAssignedUsers(Integer totalAssignedUsers) {
        this.totalAssignedUsers = totalAssignedUsers;
    }

    public Integer getTotalAssignedStakeholders() {
        return totalAssignedStakeholders;
    }

    public void setTotalAssignedStakeholders(Integer totalAssignedStakeholders) {
        this.totalAssignedStakeholders = totalAssignedStakeholders;
    }

    public BigDecimal getResourceUtilizationPercentage() {
        return resourceUtilizationPercentage;
    }

    public void setResourceUtilizationPercentage(BigDecimal resourceUtilizationPercentage) {
        this.resourceUtilizationPercentage = resourceUtilizationPercentage;
    }
}
