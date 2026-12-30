package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeDashboardDTO {
    private String nodeId;
    private String nodeName;
    private String nodeType;
    private String parentNodeId;
    private String parentNodeName;
    
    // Progress Information
    private BigDecimal completionPercentage;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer daysRemaining;
    private Boolean isDelayed;
    
    // Task Summary
    private Integer totalTasks;
    private Integer completedTasks;
    private Integer inProgressTasks;
    private Integer overdueTasks;
    private BigDecimal taskCompletionRate;
    
    // Resource Summary
    private Integer activeAssignments;
    private List<String> assignedResources;
    private BigDecimal resourceUtilization;
    
    // Financial Summary
    private BigDecimal budgetAmount;
    private BigDecimal actualCost;
    private BigDecimal costVariance;
    
    // Child Nodes
    private Integer childNodeCount;
    private Integer completedChildNodes;
    private List<NodeSummaryDTO> childNodeSummaries;
    
    // Dependencies
    private Integer dependencyCount;
    private Integer unmetDependencies;
    private List<String> blockingDependencies;
    
    // Quality Metrics
    private Integer totalNotes;
    private Integer issueCount;
    private Integer unresolvedIssues;
    
    // Media Summary
    private Integer totalMedia;
    private Map<String, Integer> mediaByType;
    
    // Recent Activities
    private List<ActivityDTO> recentActivities;
    
    // Health Indicators
    private String healthStatus;
    private List<String> healthIssues;
    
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
    
    public String getNodeType() {
        return nodeType;
    }
    
    public void setNodeType(String nodeType) {
        this.nodeType = nodeType;
    }
    
    public String getParentNodeId() {
        return parentNodeId;
    }
    
    public void setParentNodeId(String parentNodeId) {
        this.parentNodeId = parentNodeId;
    }
    
    public String getParentNodeName() {
        return parentNodeName;
    }
    
    public void setParentNodeName(String parentNodeName) {
        this.parentNodeName = parentNodeName;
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
    
    public Integer getInProgressTasks() {
        return inProgressTasks;
    }
    
    public void setInProgressTasks(Integer inProgressTasks) {
        this.inProgressTasks = inProgressTasks;
    }
    
    public Integer getOverdueTasks() {
        return overdueTasks;
    }
    
    public void setOverdueTasks(Integer overdueTasks) {
        this.overdueTasks = overdueTasks;
    }
    
    public BigDecimal getTaskCompletionRate() {
        return taskCompletionRate;
    }
    
    public void setTaskCompletionRate(BigDecimal taskCompletionRate) {
        this.taskCompletionRate = taskCompletionRate;
    }
    
    public Integer getActiveAssignments() {
        return activeAssignments;
    }
    
    public void setActiveAssignments(Integer activeAssignments) {
        this.activeAssignments = activeAssignments;
    }
    
    public List<String> getAssignedResources() {
        return assignedResources;
    }
    
    public void setAssignedResources(List<String> assignedResources) {
        this.assignedResources = assignedResources;
    }
    
    public BigDecimal getResourceUtilization() {
        return resourceUtilization;
    }
    
    public void setResourceUtilization(BigDecimal resourceUtilization) {
        this.resourceUtilization = resourceUtilization;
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
    
    public Integer getChildNodeCount() {
        return childNodeCount;
    }
    
    public void setChildNodeCount(Integer childNodeCount) {
        this.childNodeCount = childNodeCount;
    }
    
    public Integer getCompletedChildNodes() {
        return completedChildNodes;
    }
    
    public void setCompletedChildNodes(Integer completedChildNodes) {
        this.completedChildNodes = completedChildNodes;
    }
    
    public List<NodeSummaryDTO> getChildNodeSummaries() {
        return childNodeSummaries;
    }
    
    public void setChildNodeSummaries(List<NodeSummaryDTO> childNodeSummaries) {
        this.childNodeSummaries = childNodeSummaries;
    }
    
    public Integer getDependencyCount() {
        return dependencyCount;
    }
    
    public void setDependencyCount(Integer dependencyCount) {
        this.dependencyCount = dependencyCount;
    }
    
    public Integer getUnmetDependencies() {
        return unmetDependencies;
    }
    
    public void setUnmetDependencies(Integer unmetDependencies) {
        this.unmetDependencies = unmetDependencies;
    }
    
    public List<String> getBlockingDependencies() {
        return blockingDependencies;
    }
    
    public void setBlockingDependencies(List<String> blockingDependencies) {
        this.blockingDependencies = blockingDependencies;
    }
    
    public Integer getTotalNotes() {
        return totalNotes;
    }
    
    public void setTotalNotes(Integer totalNotes) {
        this.totalNotes = totalNotes;
    }
    
    public Integer getIssueCount() {
        return issueCount;
    }
    
    public void setIssueCount(Integer issueCount) {
        this.issueCount = issueCount;
    }
    
    public Integer getUnresolvedIssues() {
        return unresolvedIssues;
    }
    
    public void setUnresolvedIssues(Integer unresolvedIssues) {
        this.unresolvedIssues = unresolvedIssues;
    }
    
    public Integer getTotalMedia() {
        return totalMedia;
    }
    
    public void setTotalMedia(Integer totalMedia) {
        this.totalMedia = totalMedia;
    }
    
    public Map<String, Integer> getMediaByType() {
        return mediaByType;
    }
    
    public void setMediaByType(Map<String, Integer> mediaByType) {
        this.mediaByType = mediaByType;
    }
    
    public List<ActivityDTO> getRecentActivities() {
        return recentActivities;
    }
    
    public void setRecentActivities(List<ActivityDTO> recentActivities) {
        this.recentActivities = recentActivities;
    }
    
    public String getHealthStatus() {
        return healthStatus;
    }
    
    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }
    
    public List<String> getHealthIssues() {
        return healthIssues;
    }
    
    public void setHealthIssues(List<String> healthIssues) {
        this.healthIssues = healthIssues;
    }
}
    