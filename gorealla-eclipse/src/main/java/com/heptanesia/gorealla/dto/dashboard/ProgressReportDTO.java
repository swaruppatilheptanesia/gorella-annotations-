package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProgressReportDTO {
    private String reportPeriod; // DAILY, WEEKLY, MONTHLY
    private LocalDate startDate;
    private LocalDate endDate;
    
    // Progress Metrics
    private BigDecimal periodStartCompletion;
    private BigDecimal periodEndCompletion;
    private BigDecimal progressDelta;
    
    // Work Completed
    private List<CompletedWorkDTO> completedWork;
    
    // Upcoming Work
    private List<UpcomingWorkDTO> upcomingWork;
    
    // Issues and Risks
    private List<IssueDTO> activeIssues;
    private List<RiskDTO> identifiedRisks;
    
    // Resource Utilization
    private List<ResourceUtilizationDTO> resourceMetrics;
    
    // Financial Summary
    private BigDecimal periodExpenditure;
    private BigDecimal cumulativeExpenditure;
    private BigDecimal budgetUtilization;
    
    // Getters and Setters
    public String getReportPeriod() {
        return reportPeriod;
    }
    
    public void setReportPeriod(String reportPeriod) {
        this.reportPeriod = reportPeriod;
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
    
    public BigDecimal getPeriodStartCompletion() {
        return periodStartCompletion;
    }
    
    public void setPeriodStartCompletion(BigDecimal periodStartCompletion) {
        this.periodStartCompletion = periodStartCompletion;
    }
    
    public BigDecimal getPeriodEndCompletion() {
        return periodEndCompletion;
    }
    
    public void setPeriodEndCompletion(BigDecimal periodEndCompletion) {
        this.periodEndCompletion = periodEndCompletion;
    }
    
    public BigDecimal getProgressDelta() {
        return progressDelta;
    }
    
    public void setProgressDelta(BigDecimal progressDelta) {
        this.progressDelta = progressDelta;
    }
    
    public List<CompletedWorkDTO> getCompletedWork() {
        return completedWork;
    }
    
    public void setCompletedWork(List<CompletedWorkDTO> completedWork) {
        this.completedWork = completedWork;
    }
    
    public List<UpcomingWorkDTO> getUpcomingWork() {
        return upcomingWork;
    }
    
    public void setUpcomingWork(List<UpcomingWorkDTO> upcomingWork) {
        this.upcomingWork = upcomingWork;
    }
    
    public List<IssueDTO> getActiveIssues() {
        return activeIssues;
    }
    
    public void setActiveIssues(List<IssueDTO> activeIssues) {
        this.activeIssues = activeIssues;
    }
    
    public List<RiskDTO> getIdentifiedRisks() {
        return identifiedRisks;
    }
    
    public void setIdentifiedRisks(List<RiskDTO> identifiedRisks) {
        this.identifiedRisks = identifiedRisks;
    }
    
    public List<ResourceUtilizationDTO> getResourceMetrics() {
        return resourceMetrics;
    }
    
    public void setResourceMetrics(List<ResourceUtilizationDTO> resourceMetrics) {
        this.resourceMetrics = resourceMetrics;
    }
    
    public BigDecimal getPeriodExpenditure() {
        return periodExpenditure;
    }
    
    public void setPeriodExpenditure(BigDecimal periodExpenditure) {
        this.periodExpenditure = periodExpenditure;
    }
    
    public BigDecimal getCumulativeExpenditure() {
        return cumulativeExpenditure;
    }
    
    public void setCumulativeExpenditure(BigDecimal cumulativeExpenditure) {
        this.cumulativeExpenditure = cumulativeExpenditure;
    }
    
    public BigDecimal getBudgetUtilization() {
        return budgetUtilization;
    }
    
    public void setBudgetUtilization(BigDecimal budgetUtilization) {
        this.budgetUtilization = budgetUtilization;
    }
}