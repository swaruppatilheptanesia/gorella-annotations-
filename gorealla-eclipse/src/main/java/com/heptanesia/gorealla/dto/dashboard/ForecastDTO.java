package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ForecastDTO {
    private String forecastId;
    private String projectId;
    private String projectName;
    private LocalDate forecastDate;
    
    // Schedule Forecast
    private LocalDate originalEndDate;
    private LocalDate forecastedEndDate;
    private Integer delayDays;
    private BigDecimal scheduleConfidence;
    
    // Cost Forecast
    private BigDecimal originalBudget;
    private BigDecimal forecastedCost;
    private BigDecimal costVariance;
    private BigDecimal costConfidence;
    
    // Completion Forecast
    private BigDecimal currentCompletion;
    private BigDecimal forecastedCompletion;
    private Map<LocalDate, BigDecimal> completionMilestones;
    
    // Risk Factors
    private List<RiskFactorDTO> riskFactors;
    private String overallRisk; // LOW, MEDIUM, HIGH
    
    // Recommendations
    private List<String> recommendations;
    private List<String> criticalActions;
    
    // Scenarios
    private ForecastScenarioDTO bestCase;
    private ForecastScenarioDTO likelyCase;
    private ForecastScenarioDTO worstCase;
    
    // Getters and Setters
    public String getForecastId() {
        return forecastId;
    }
    
    public void setForecastId(String forecastId) {
        this.forecastId = forecastId;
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
    
    public LocalDate getForecastDate() {
        return forecastDate;
    }
    
    public void setForecastDate(LocalDate forecastDate) {
        this.forecastDate = forecastDate;
    }
    
    public LocalDate getOriginalEndDate() {
        return originalEndDate;
    }
    
    public void setOriginalEndDate(LocalDate originalEndDate) {
        this.originalEndDate = originalEndDate;
    }
    
    public LocalDate getForecastedEndDate() {
        return forecastedEndDate;
    }
    
    public void setForecastedEndDate(LocalDate forecastedEndDate) {
        this.forecastedEndDate = forecastedEndDate;
    }
    
    public Integer getDelayDays() {
        return delayDays;
    }
    
    public void setDelayDays(Integer delayDays) {
        this.delayDays = delayDays;
    }
    
    public BigDecimal getScheduleConfidence() {
        return scheduleConfidence;
    }
    
    public void setScheduleConfidence(BigDecimal scheduleConfidence) {
        this.scheduleConfidence = scheduleConfidence;
    }
    
    public BigDecimal getOriginalBudget() {
        return originalBudget;
    }
    
    public void setOriginalBudget(BigDecimal originalBudget) {
        this.originalBudget = originalBudget;
    }
    
    public BigDecimal getForecastedCost() {
        return forecastedCost;
    }
    
    public void setForecastedCost(BigDecimal forecastedCost) {
        this.forecastedCost = forecastedCost;
    }
    
    public BigDecimal getCostVariance() {
        return costVariance;
    }
    
    public void setCostVariance(BigDecimal costVariance) {
        this.costVariance = costVariance;
    }
    
    public BigDecimal getCostConfidence() {
        return costConfidence;
    }
    
    public void setCostConfidence(BigDecimal costConfidence) {
        this.costConfidence = costConfidence;
    }
    
    public BigDecimal getCurrentCompletion() {
        return currentCompletion;
    }
    
    public void setCurrentCompletion(BigDecimal currentCompletion) {
        this.currentCompletion = currentCompletion;
    }
    
    public BigDecimal getForecastedCompletion() {
        return forecastedCompletion;
    }
    
    public void setForecastedCompletion(BigDecimal forecastedCompletion) {
        this.forecastedCompletion = forecastedCompletion;
    }
    
    public Map<LocalDate, BigDecimal> getCompletionMilestones() {
        return completionMilestones;
    }
    
    public void setCompletionMilestones(Map<LocalDate, BigDecimal> completionMilestones) {
        this.completionMilestones = completionMilestones;
    }
    
    public List<RiskFactorDTO> getRiskFactors() {
        return riskFactors;
    }
    
    public void setRiskFactors(List<RiskFactorDTO> riskFactors) {
        this.riskFactors = riskFactors;
    }
    
    public String getOverallRisk() {
        return overallRisk;
    }
    
    public void setOverallRisk(String overallRisk) {
        this.overallRisk = overallRisk;
    }
    
    public List<String> getRecommendations() {
        return recommendations;
    }
    
    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }
    
    public List<String> getCriticalActions() {
        return criticalActions;
    }
    
    public void setCriticalActions(List<String> criticalActions) {
        this.criticalActions = criticalActions;
    }
    
    public ForecastScenarioDTO getBestCase() {
        return bestCase;
    }
    
    public void setBestCase(ForecastScenarioDTO bestCase) {
        this.bestCase = bestCase;
    }
    
    public ForecastScenarioDTO getLikelyCase() {
        return likelyCase;
    }
    
    public void setLikelyCase(ForecastScenarioDTO likelyCase) {
        this.likelyCase = likelyCase;
    }
    
    public ForecastScenarioDTO getWorstCase() {
        return worstCase;
    }
    
    public void setWorstCase(ForecastScenarioDTO worstCase) {
        this.worstCase = worstCase;
    }
}