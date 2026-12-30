package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for Site Operations Dashboard Filter Request
 * Contains all possible filter criteria for dashboard queries
 */
public class SODashboardFilterRequest {
    
    // Date range filters
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endDate;
    
    // Quick date range presets (last 7, 30, 90 days, etc.)
    private String dateRangePreset; // LAST_7_DAYS, LAST_30_DAYS, LAST_90_DAYS, THIS_MONTH, THIS_QUARTER, THIS_YEAR, CUSTOM
    
    // Hierarchy level filters
    private List<Integer> hierarchyLevels; // [1, 2, 3, 4, 5]
    private Integer minHierarchyLevel;
    private Integer maxHierarchyLevel;
    
    // Status filters
    private List<String> statuses; // ["Not Started", "In Progress", "Completed", "On Hold"]
    
    // Priority filters
    private List<String> priorities; // ["Low", "Medium", "High", "Urgent"]
    
    // Risk level filters (calculated)
    private List<String> riskLevels; // ["Low", "Medium", "High", "Critical"]
    
    // Assignment filters
    private List<String> assignedUserIds;
    private List<String> assignedStakeholderIds;
    private Boolean unassignedOnly;
    
    // Update type filters
    private List<String> updateTypes; // ["Status", "Progress", "Assignment", "Properties", "General"]
    
    // Entity type filters
    private List<String> entityTypes; // ["TreeNode", "NodeTask", "NodeNote", "NodeGallery", "NodeAssignment"]
    
    // Budget filters
    private String budgetStatus; // "On Budget", "Over Budget", "Under Budget", "All"
    private Boolean overBudgetOnly;
    private Boolean underBudgetOnly;
    private BigDecimal minBudgetVariancePercentage;
    private BigDecimal maxBudgetVariancePercentage;
    
    // Timeline filters
    private String timelineStatus; // "On Track", "At Risk", "Delayed", "All"
    private Boolean delayedOnly;
    private Integer minDelayDays;
    
    // Progress filters
    private BigDecimal minProgressPercentage;
    private BigDecimal maxProgressPercentage;
    private String progressRange; // "0-25", "26-50", "51-75", "76-99", "100"
    
    // Node type filters
    private List<String> nodeTypes;
    
    // Activity filters
    private Boolean hasUpdatesInRange;
    private Integer minUpdatesCount;
    private Boolean hasOpenIssues;
    private Boolean hasTasks;
    
    // Search
    @Size(max = 200, message = "Search term must not exceed 200 characters")
    private String searchTerm; // Search in node name and description
    
    // Flags
    private Boolean criticalOnly; // High priority + delayed + over budget
    private Boolean activeOnly; // Has recent updates
    private Boolean problemNodesOnly; // Over budget OR delayed OR has open issues
    
    // Sorting
    private String sortBy; // nodeName, progress, budget, lastUpdate, status, priority
    private String sortDirection; // ASC, DESC
    
    // Constructors
    public SODashboardFilterRequest() {
    }

    // Getters and Setters
    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public String getDateRangePreset() {
        return dateRangePreset;
    }

    public void setDateRangePreset(String dateRangePreset) {
        this.dateRangePreset = dateRangePreset;
    }

    public List<Integer> getHierarchyLevels() {
        return hierarchyLevels;
    }

    public void setHierarchyLevels(List<Integer> hierarchyLevels) {
        this.hierarchyLevels = hierarchyLevels;
    }

    public Integer getMinHierarchyLevel() {
        return minHierarchyLevel;
    }

    public void setMinHierarchyLevel(Integer minHierarchyLevel) {
        this.minHierarchyLevel = minHierarchyLevel;
    }

    public Integer getMaxHierarchyLevel() {
        return maxHierarchyLevel;
    }

    public void setMaxHierarchyLevel(Integer maxHierarchyLevel) {
        this.maxHierarchyLevel = maxHierarchyLevel;
    }

    public List<String> getStatuses() {
        return statuses;
    }

    public void setStatuses(List<String> statuses) {
        this.statuses = statuses;
    }

    public List<String> getPriorities() {
        return priorities;
    }

    public void setPriorities(List<String> priorities) {
        this.priorities = priorities;
    }

    public List<String> getRiskLevels() {
        return riskLevels;
    }

    public void setRiskLevels(List<String> riskLevels) {
        this.riskLevels = riskLevels;
    }

    public List<String> getAssignedUserIds() {
        return assignedUserIds;
    }

    public void setAssignedUserIds(List<String> assignedUserIds) {
        this.assignedUserIds = assignedUserIds;
    }

    public List<String> getAssignedStakeholderIds() {
        return assignedStakeholderIds;
    }

    public void setAssignedStakeholderIds(List<String> assignedStakeholderIds) {
        this.assignedStakeholderIds = assignedStakeholderIds;
    }

    public Boolean getUnassignedOnly() {
        return unassignedOnly;
    }

    public void setUnassignedOnly(Boolean unassignedOnly) {
        this.unassignedOnly = unassignedOnly;
    }

    public List<String> getUpdateTypes() {
        return updateTypes;
    }

    public void setUpdateTypes(List<String> updateTypes) {
        this.updateTypes = updateTypes;
    }

    public List<String> getEntityTypes() {
        return entityTypes;
    }

    public void setEntityTypes(List<String> entityTypes) {
        this.entityTypes = entityTypes;
    }

    public String getBudgetStatus() {
        return budgetStatus;
    }

    public void setBudgetStatus(String budgetStatus) {
        this.budgetStatus = budgetStatus;
    }

    public Boolean getOverBudgetOnly() {
        return overBudgetOnly;
    }

    public void setOverBudgetOnly(Boolean overBudgetOnly) {
        this.overBudgetOnly = overBudgetOnly;
    }

    public Boolean getUnderBudgetOnly() {
        return underBudgetOnly;
    }

    public void setUnderBudgetOnly(Boolean underBudgetOnly) {
        this.underBudgetOnly = underBudgetOnly;
    }

    public BigDecimal getMinBudgetVariancePercentage() {
        return minBudgetVariancePercentage;
    }

    public void setMinBudgetVariancePercentage(BigDecimal minBudgetVariancePercentage) {
        this.minBudgetVariancePercentage = minBudgetVariancePercentage;
    }

    public BigDecimal getMaxBudgetVariancePercentage() {
        return maxBudgetVariancePercentage;
    }

    public void setMaxBudgetVariancePercentage(BigDecimal maxBudgetVariancePercentage) {
        this.maxBudgetVariancePercentage = maxBudgetVariancePercentage;
    }

    public String getTimelineStatus() {
        return timelineStatus;
    }

    public void setTimelineStatus(String timelineStatus) {
        this.timelineStatus = timelineStatus;
    }

    public Boolean getDelayedOnly() {
        return delayedOnly;
    }

    public void setDelayedOnly(Boolean delayedOnly) {
        this.delayedOnly = delayedOnly;
    }

    public Integer getMinDelayDays() {
        return minDelayDays;
    }

    public void setMinDelayDays(Integer minDelayDays) {
        this.minDelayDays = minDelayDays;
    }

    public BigDecimal getMinProgressPercentage() {
        return minProgressPercentage;
    }

    public void setMinProgressPercentage(BigDecimal minProgressPercentage) {
        this.minProgressPercentage = minProgressPercentage;
    }

    public BigDecimal getMaxProgressPercentage() {
        return maxProgressPercentage;
    }

    public void setMaxProgressPercentage(BigDecimal maxProgressPercentage) {
        this.maxProgressPercentage = maxProgressPercentage;
    }

    public String getProgressRange() {
        return progressRange;
    }

    public void setProgressRange(String progressRange) {
        this.progressRange = progressRange;
    }

    public List<String> getNodeTypes() {
        return nodeTypes;
    }

    public void setNodeTypes(List<String> nodeTypes) {
        this.nodeTypes = nodeTypes;
    }

    public Boolean getHasUpdatesInRange() {
        return hasUpdatesInRange;
    }

    public void setHasUpdatesInRange(Boolean hasUpdatesInRange) {
        this.hasUpdatesInRange = hasUpdatesInRange;
    }

    public Integer getMinUpdatesCount() {
        return minUpdatesCount;
    }

    public void setMinUpdatesCount(Integer minUpdatesCount) {
        this.minUpdatesCount = minUpdatesCount;
    }

    public Boolean getHasOpenIssues() {
        return hasOpenIssues;
    }

    public void setHasOpenIssues(Boolean hasOpenIssues) {
        this.hasOpenIssues = hasOpenIssues;
    }

    public Boolean getHasTasks() {
        return hasTasks;
    }

    public void setHasTasks(Boolean hasTasks) {
        this.hasTasks = hasTasks;
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public Boolean getCriticalOnly() {
        return criticalOnly;
    }

    public void setCriticalOnly(Boolean criticalOnly) {
        this.criticalOnly = criticalOnly;
    }

    public Boolean getActiveOnly() {
        return activeOnly;
    }

    public void setActiveOnly(Boolean activeOnly) {
        this.activeOnly = activeOnly;
    }

    public Boolean getProblemNodesOnly() {
        return problemNodesOnly;
    }

    public void setProblemNodesOnly(Boolean problemNodesOnly) {
        this.problemNodesOnly = problemNodesOnly;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }
}
