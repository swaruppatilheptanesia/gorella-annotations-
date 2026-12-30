package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CompanyDashboardDTO {
    private String companyId;
    private String companyName;
    
    // Project Summary
    private Integer totalProjects;
    private Integer activeProjects;
    private Integer completedProjects;
    private Integer delayedProjects;
    private BigDecimal averageCompletionRate;
    
    // Financial Summary
    private BigDecimal totalBudget;
    private BigDecimal totalActualCost;
    private BigDecimal totalRevenue;
    private BigDecimal profitMargin;
    
    // Resource Summary
    private Integer totalUsers;
    private Integer activeUsers;
    private Integer totalStakeholders;
    private Integer activeStakeholders;
    
    // Performance Metrics
    private BigDecimal onTimeDeliveryRate;
    private BigDecimal budgetAdherenceRate;
    private BigDecimal customerSatisfactionScore;
    private BigDecimal resourceUtilizationRate;
    
    // Time Period
    private LocalDate periodStart;
    private LocalDate periodEnd;
    
    // Breakdowns
    private Map<String, Integer> projectsByStatus;
    private Map<String, BigDecimal> revenueByProjectType;
    private Map<String, Integer> usersByRole;
    
    // Recent Activities
    private List<ActivityDTO> recentActivities;
    
    // Top Performers
    private List<ProjectSummaryDTO> topProjects;
    private List<UserPerformanceDTO> topUsers;
    
    // Getters and Setters
    public String getCompanyId() {
        return companyId;
    }
    
    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    public Integer getTotalProjects() {
        return totalProjects;
    }
    
    public void setTotalProjects(Integer totalProjects) {
        this.totalProjects = totalProjects;
    }
    
    public Integer getActiveProjects() {
        return activeProjects;
    }
    
    public void setActiveProjects(Integer activeProjects) {
        this.activeProjects = activeProjects;
    }
    
    public Integer getCompletedProjects() {
        return completedProjects;
    }
    
    public void setCompletedProjects(Integer completedProjects) {
        this.completedProjects = completedProjects;
    }
    
    public Integer getDelayedProjects() {
        return delayedProjects;
    }
    
    public void setDelayedProjects(Integer delayedProjects) {
        this.delayedProjects = delayedProjects;
    }
    
    public BigDecimal getAverageCompletionRate() {
        return averageCompletionRate;
    }
    
    public void setAverageCompletionRate(BigDecimal averageCompletionRate) {
        this.averageCompletionRate = averageCompletionRate;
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
    
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    
    public BigDecimal getProfitMargin() {
        return profitMargin;
    }
    
    public void setProfitMargin(BigDecimal profitMargin) {
        this.profitMargin = profitMargin;
    }
    
    public Integer getTotalUsers() {
        return totalUsers;
    }
    
    public void setTotalUsers(Integer totalUsers) {
        this.totalUsers = totalUsers;
    }
    
    public Integer getActiveUsers() {
        return activeUsers;
    }
    
    public void setActiveUsers(Integer activeUsers) {
        this.activeUsers = activeUsers;
    }
    
    public Integer getTotalStakeholders() {
        return totalStakeholders;
    }
    
    public void setTotalStakeholders(Integer totalStakeholders) {
        this.totalStakeholders = totalStakeholders;
    }
    
    public Integer getActiveStakeholders() {
        return activeStakeholders;
    }
    
    public void setActiveStakeholders(Integer activeStakeholders) {
        this.activeStakeholders = activeStakeholders;
    }
    
    public BigDecimal getOnTimeDeliveryRate() {
        return onTimeDeliveryRate;
    }
    
    public void setOnTimeDeliveryRate(BigDecimal onTimeDeliveryRate) {
        this.onTimeDeliveryRate = onTimeDeliveryRate;
    }
    
    public BigDecimal getBudgetAdherenceRate() {
        return budgetAdherenceRate;
    }
    
    public void setBudgetAdherenceRate(BigDecimal budgetAdherenceRate) {
        this.budgetAdherenceRate = budgetAdherenceRate;
    }
    
    public BigDecimal getCustomerSatisfactionScore() {
        return customerSatisfactionScore;
    }
    
    public void setCustomerSatisfactionScore(BigDecimal customerSatisfactionScore) {
        this.customerSatisfactionScore = customerSatisfactionScore;
    }
    
    public BigDecimal getResourceUtilizationRate() {
        return resourceUtilizationRate;
    }
    
    public void setResourceUtilizationRate(BigDecimal resourceUtilizationRate) {
        this.resourceUtilizationRate = resourceUtilizationRate;
    }
    
    public LocalDate getPeriodStart() {
        return periodStart;
    }
    
    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }
    
    public LocalDate getPeriodEnd() {
        return periodEnd;
    }
    
    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }
    
    public Map<String, Integer> getProjectsByStatus() {
        return projectsByStatus;
    }
    
    public void setProjectsByStatus(Map<String, Integer> projectsByStatus) {
        this.projectsByStatus = projectsByStatus;
    }
    
    public Map<String, BigDecimal> getRevenueByProjectType() {
        return revenueByProjectType;
    }
    
    public void setRevenueByProjectType(Map<String, BigDecimal> revenueByProjectType) {
        this.revenueByProjectType = revenueByProjectType;
    }
    
    public Map<String, Integer> getUsersByRole() {
        return usersByRole;
    }
    
    public void setUsersByRole(Map<String, Integer> usersByRole) {
        this.usersByRole = usersByRole;
    }
    
    public List<ActivityDTO> getRecentActivities() {
        return recentActivities;
    }
    
    public void setRecentActivities(List<ActivityDTO> recentActivities) {
        this.recentActivities = recentActivities;
    }
    
    public List<ProjectSummaryDTO> getTopProjects() {
        return topProjects;
    }
    
    public void setTopProjects(List<ProjectSummaryDTO> topProjects) {
        this.topProjects = topProjects;
    }
    
    public List<UserPerformanceDTO> getTopUsers() {
        return topUsers;
    }
    
    public void setTopUsers(List<UserPerformanceDTO> topUsers) {
        this.topUsers = topUsers;
    }
}