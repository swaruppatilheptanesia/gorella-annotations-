package com.heptanesia.gorealla.dto.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for Site Operations Dashboard Node Summary
 * Represents individual node data in the detailed report table
 */
public class SODashboardNodeSummaryDTO {
    
    // Basic node information
    private String nodeId;
    private String nodeName;
    private String nodeDescription;
    private String nodePath; // Breadcrumb: Common Wealth > Civil Work > RCC
    private Integer hierarchyLevel;
    private String nodeType;
    
    // Status and Progress
    private String status;
    private BigDecimal progressPercentage;
    private String priority;
    private String riskLevel; // Calculated: Low, Medium, High, Critical
    
    // Budget information
    private BigDecimal budgetAmount;
    private BigDecimal actualCost;
    private BigDecimal budgetVariance;
    private BigDecimal budgetVariancePercentage;
    private String budgetStatus; // On Budget, Over Budget, Under Budget
    
    // Timeline information
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private Integer delayDays;
    private String timelineStatus; // On Track, At Risk, Delayed
    
    // Assignment information
    private String assignedUserId;
    private String assignedUserName;
    private String assignedStakeholderId;
    private String assignedStakeholderName;
    
    // Activity metrics
    private LocalDateTime lastUpdateDate;
    private String lastUpdateBy;
    private String lastUpdateType;
    private Integer totalUpdates;
    private Integer updatesThisWeek;
    
    // Task and issue counts
    private Integer totalTasks;
    private Integer completedTasks;
    private Integer pendingTasks;
    private Integer totalIssues;
    private Integer openIssues;
    
    // Flags
    private Boolean hasDelays;
    private Boolean isOverBudget;
    private Boolean hasOpenIssues;
    private Boolean isCritical;
    
    // Constructors
    public SODashboardNodeSummaryDTO() {
    }

    // Getters and Setters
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

    public String getNodeDescription() {
        return nodeDescription;
    }

    public void setNodeDescription(String nodeDescription) {
        this.nodeDescription = nodeDescription;
    }

    public String getNodePath() {
        return nodePath;
    }

    public void setNodePath(String nodePath) {
        this.nodePath = nodePath;
    }

    public Integer getHierarchyLevel() {
        return hierarchyLevel;
    }

    public void setHierarchyLevel(Integer hierarchyLevel) {
        this.hierarchyLevel = hierarchyLevel;
    }

    public String getNodeType() {
        return nodeType;
    }

    public void setNodeType(String nodeType) {
        this.nodeType = nodeType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(BigDecimal progressPercentage) {
        this.progressPercentage = progressPercentage;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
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

    public BigDecimal getBudgetVariance() {
        return budgetVariance;
    }

    public void setBudgetVariance(BigDecimal budgetVariance) {
        this.budgetVariance = budgetVariance;
    }

    public BigDecimal getBudgetVariancePercentage() {
        return budgetVariancePercentage;
    }

    public void setBudgetVariancePercentage(BigDecimal budgetVariancePercentage) {
        this.budgetVariancePercentage = budgetVariancePercentage;
    }

    public String getBudgetStatus() {
        return budgetStatus;
    }

    public void setBudgetStatus(String budgetStatus) {
        this.budgetStatus = budgetStatus;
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

    public LocalDate getActualStartDate() {
        return actualStartDate;
    }

    public void setActualStartDate(LocalDate actualStartDate) {
        this.actualStartDate = actualStartDate;
    }

    public LocalDate getActualEndDate() {
        return actualEndDate;
    }

    public void setActualEndDate(LocalDate actualEndDate) {
        this.actualEndDate = actualEndDate;
    }

    public Integer getDelayDays() {
        return delayDays;
    }

    public void setDelayDays(Integer delayDays) {
        this.delayDays = delayDays;
    }

    public String getTimelineStatus() {
        return timelineStatus;
    }

    public void setTimelineStatus(String timelineStatus) {
        this.timelineStatus = timelineStatus;
    }

    public String getAssignedUserId() {
        return assignedUserId;
    }

    public void setAssignedUserId(String assignedUserId) {
        this.assignedUserId = assignedUserId;
    }

    public String getAssignedUserName() {
        return assignedUserName;
    }

    public void setAssignedUserName(String assignedUserName) {
        this.assignedUserName = assignedUserName;
    }

    public String getAssignedStakeholderId() {
        return assignedStakeholderId;
    }

    public void setAssignedStakeholderId(String assignedStakeholderId) {
        this.assignedStakeholderId = assignedStakeholderId;
    }

    public String getAssignedStakeholderName() {
        return assignedStakeholderName;
    }

    public void setAssignedStakeholderName(String assignedStakeholderName) {
        this.assignedStakeholderName = assignedStakeholderName;
    }

    public LocalDateTime getLastUpdateDate() {
        return lastUpdateDate;
    }

    public void setLastUpdateDate(LocalDateTime lastUpdateDate) {
        this.lastUpdateDate = lastUpdateDate;
    }

    public String getLastUpdateBy() {
        return lastUpdateBy;
    }

    public void setLastUpdateBy(String lastUpdateBy) {
        this.lastUpdateBy = lastUpdateBy;
    }

    public String getLastUpdateType() {
        return lastUpdateType;
    }

    public void setLastUpdateType(String lastUpdateType) {
        this.lastUpdateType = lastUpdateType;
    }

    public Integer getTotalUpdates() {
        return totalUpdates;
    }

    public void setTotalUpdates(Integer totalUpdates) {
        this.totalUpdates = totalUpdates;
    }

    public Integer getUpdatesThisWeek() {
        return updatesThisWeek;
    }

    public void setUpdatesThisWeek(Integer updatesThisWeek) {
        this.updatesThisWeek = updatesThisWeek;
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

    public Integer getPendingTasks() {
        return pendingTasks;
    }

    public void setPendingTasks(Integer pendingTasks) {
        this.pendingTasks = pendingTasks;
    }

    public Integer getTotalIssues() {
        return totalIssues;
    }

    public void setTotalIssues(Integer totalIssues) {
        this.totalIssues = totalIssues;
    }

    public Integer getOpenIssues() {
        return openIssues;
    }

    public void setOpenIssues(Integer openIssues) {
        this.openIssues = openIssues;
    }

    public Boolean getHasDelays() {
        return hasDelays;
    }

    public void setHasDelays(Boolean hasDelays) {
        this.hasDelays = hasDelays;
    }

    public Boolean getIsOverBudget() {
        return isOverBudget;
    }

    public void setIsOverBudget(Boolean isOverBudget) {
        this.isOverBudget = isOverBudget;
    }

    public Boolean getHasOpenIssues() {
        return hasOpenIssues;
    }

    public void setHasOpenIssues(Boolean hasOpenIssues) {
        this.hasOpenIssues = hasOpenIssues;
    }

    public Boolean getIsCritical() {
        return isCritical;
    }

    public void setIsCritical(Boolean isCritical) {
        this.isCritical = isCritical;
    }
}
