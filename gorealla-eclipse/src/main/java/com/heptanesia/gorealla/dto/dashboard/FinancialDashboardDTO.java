package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class FinancialDashboardDTO {
    private String projectId;
    private String projectName;
    
    // Budget Overview
    private BigDecimal budgetAmount;
    private BigDecimal actualCost;
    private BigDecimal committedCost;
    private BigDecimal forecastCost;
    private BigDecimal costVariance;
    private BigDecimal costVariancePercentage;
    
    // Cost Breakdown
    private Map<String, BigDecimal> costBreakdown;
    private BigDecimal laborCost;
    private BigDecimal materialCost;
    private BigDecimal equipmentCost;
    private BigDecimal contractorCosts;
    private BigDecimal overheadCost;
    
    // Financial Health Indicators
    private String budgetStatus; // UNDER, ON_TRACK, AT_RISK, OVER
    private BigDecimal burnRate;
    private Integer daysOfBudgetRemaining;
    private BigDecimal costPerformanceIndex;
    
    // Payment Information
    private BigDecimal totalInvoiced;
    private BigDecimal totalPaid;
    private BigDecimal outstandingAmount;
    private List<PaymentDTO> recentPayments;
    
    // Forecast
    private BigDecimal estimatedAtCompletion;
    private BigDecimal varianceAtCompletion;
    private LocalDate projectedCompletionDate;
    
    // Trends
    private List<MonthlyFinancialDTO> monthlyTrends;
    private Map<String, BigDecimal> costTrendsByCategory;
    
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
    
    public BigDecimal getCommittedCost() {
        return committedCost;
    }
    
    public void setCommittedCost(BigDecimal committedCost) {
        this.committedCost = committedCost;
    }
    
    public BigDecimal getForecastCost() {
        return forecastCost;
    }
    
    public void setForecastCost(BigDecimal forecastCost) {
        this.forecastCost = forecastCost;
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
    
    public Map<String, BigDecimal> getCostBreakdown() {
        return costBreakdown;
    }
    
    public void setCostBreakdown(Map<String, BigDecimal> costBreakdown) {
        this.costBreakdown = costBreakdown;
    }
    
    public BigDecimal getLaborCost() {
        return laborCost;
    }
    
    public void setLaborCost(BigDecimal laborCost) {
        this.laborCost = laborCost;
    }
    
    public BigDecimal getMaterialCost() {
        return materialCost;
    }
    
    public void setMaterialCost(BigDecimal materialCost) {
        this.materialCost = materialCost;
    }
    
    public BigDecimal getEquipmentCost() {
        return equipmentCost;
    }
    
    public void setEquipmentCost(BigDecimal equipmentCost) {
        this.equipmentCost = equipmentCost;
    }
    
    public BigDecimal getContractorCosts() {
        return contractorCosts;
    }
    
    public void setContractorCosts(BigDecimal contractorCosts) {
        this.contractorCosts = contractorCosts;
    }
    
    public BigDecimal getOverheadCost() {
        return overheadCost;
    }
    
    public void setOverheadCost(BigDecimal overheadCost) {
        this.overheadCost = overheadCost;
    }
    
    public String getBudgetStatus() {
        return budgetStatus;
    }
    
    public void setBudgetStatus(String budgetStatus) {
        this.budgetStatus = budgetStatus;
    }
    
    public BigDecimal getBurnRate() {
        return burnRate;
    }
    
    public void setBurnRate(BigDecimal burnRate) {
        this.burnRate = burnRate;
    }
    
    public Integer getDaysOfBudgetRemaining() {
        return daysOfBudgetRemaining;
    }
    
    public void setDaysOfBudgetRemaining(Integer daysOfBudgetRemaining) {
        this.daysOfBudgetRemaining = daysOfBudgetRemaining;
    }
    
    public BigDecimal getCostPerformanceIndex() {
        return costPerformanceIndex;
    }
    
    public void setCostPerformanceIndex(BigDecimal costPerformanceIndex) {
        this.costPerformanceIndex = costPerformanceIndex;
    }
    
    public BigDecimal getTotalInvoiced() {
        return totalInvoiced;
    }
    
    public void setTotalInvoiced(BigDecimal totalInvoiced) {
        this.totalInvoiced = totalInvoiced;
    }
    
    public BigDecimal getTotalPaid() {
        return totalPaid;
    }
    
    public void setTotalPaid(BigDecimal totalPaid) {
        this.totalPaid = totalPaid;
    }
    
    public BigDecimal getOutstandingAmount() {
        return outstandingAmount;
    }
    
    public void setOutstandingAmount(BigDecimal outstandingAmount) {
        this.outstandingAmount = outstandingAmount;
    }
    
    public List<PaymentDTO> getRecentPayments() {
        return recentPayments;
    }
    
    public void setRecentPayments(List<PaymentDTO> recentPayments) {
        this.recentPayments = recentPayments;
    }
    
    public BigDecimal getEstimatedAtCompletion() {
        return estimatedAtCompletion;
    }
    
    public void setEstimatedAtCompletion(BigDecimal estimatedAtCompletion) {
        this.estimatedAtCompletion = estimatedAtCompletion;
    }
    
    public BigDecimal getVarianceAtCompletion() {
        return varianceAtCompletion;
    }
    
    public void setVarianceAtCompletion(BigDecimal varianceAtCompletion) {
        this.varianceAtCompletion = varianceAtCompletion;
    }
    
    public LocalDate getProjectedCompletionDate() {
        return projectedCompletionDate;
    }
    
    public void setProjectedCompletionDate(LocalDate projectedCompletionDate) {
        this.projectedCompletionDate = projectedCompletionDate;
    }
    
    public List<MonthlyFinancialDTO> getMonthlyTrends() {
        return monthlyTrends;
    }
    
    public void setMonthlyTrends(List<MonthlyFinancialDTO> monthlyTrends) {
        this.monthlyTrends = monthlyTrends;
    }
    
    public Map<String, BigDecimal> getCostTrendsByCategory() {
        return costTrendsByCategory;
    }
    
    public void setCostTrendsByCategory(Map<String, BigDecimal> costTrendsByCategory) {
        this.costTrendsByCategory = costTrendsByCategory;
    }
}