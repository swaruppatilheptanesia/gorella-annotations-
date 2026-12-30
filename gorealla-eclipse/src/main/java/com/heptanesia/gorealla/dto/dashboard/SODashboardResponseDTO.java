package com.heptanesia.gorealla.dto.dashboard;

import com.heptanesia.gorealla.dto.node.NodeActivityTimelineDTO;
import org.springframework.data.domain.Page;
import java.time.LocalDateTime;

/**
 * Main DTO for Site Operations Dashboard Response
 * Contains all dashboard data sections in a single consolidated response
 */
public class SODashboardResponseDTO {
    
    // Metadata
    private String projectId;
    private String projectName;
    private LocalDateTime generatedAt;
    private LocalDateTime dataAsOf;
    private SODashboardFilterRequest appliedFilters;
    
    // Dashboard sections
    private SODashboardKPIDTO kpiSummary;
    private SODashboardProgressDistributionDTO progressDistribution;
    private SODashboardBudgetAnalysisDTO budgetAnalysis;
    private SODashboardRiskAssessmentDTO riskAssessment;
    
    // Activity timeline (recent updates)
    private Page<NodeActivityTimelineDTO> recentActivityTimeline;
    
    // Detailed node report (paginated)
    private Page<SODashboardNodeSummaryDTO> detailedNodeReport;
    
    // Executive summary text
    private String executiveSummary;
    
    // Key insights and alerts
    private DashboardInsights insights;
    
    // Constructors
    public SODashboardResponseDTO() {
    }

    // Inner class for insights
    public static class DashboardInsights {
        private java.util.List<String> criticalAlerts;
        private java.util.List<String> warnings;
        private java.util.List<String> positiveHighlights;
        private java.util.List<String> actionItems;
        
        public DashboardInsights() {
        }

        public java.util.List<String> getCriticalAlerts() {
            return criticalAlerts;
        }

        public void setCriticalAlerts(java.util.List<String> criticalAlerts) {
            this.criticalAlerts = criticalAlerts;
        }

        public java.util.List<String> getWarnings() {
            return warnings;
        }

        public void setWarnings(java.util.List<String> warnings) {
            this.warnings = warnings;
        }

        public java.util.List<String> getPositiveHighlights() {
            return positiveHighlights;
        }

        public void setPositiveHighlights(java.util.List<String> positiveHighlights) {
            this.positiveHighlights = positiveHighlights;
        }

        public java.util.List<String> getActionItems() {
            return actionItems;
        }

        public void setActionItems(java.util.List<String> actionItems) {
            this.actionItems = actionItems;
        }
    }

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

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public LocalDateTime getDataAsOf() {
        return dataAsOf;
    }

    public void setDataAsOf(LocalDateTime dataAsOf) {
        this.dataAsOf = dataAsOf;
    }

    public SODashboardFilterRequest getAppliedFilters() {
        return appliedFilters;
    }

    public void setAppliedFilters(SODashboardFilterRequest appliedFilters) {
        this.appliedFilters = appliedFilters;
    }

    public SODashboardKPIDTO getKpiSummary() {
        return kpiSummary;
    }

    public void setKpiSummary(SODashboardKPIDTO kpiSummary) {
        this.kpiSummary = kpiSummary;
    }

    public SODashboardProgressDistributionDTO getProgressDistribution() {
        return progressDistribution;
    }

    public void setProgressDistribution(SODashboardProgressDistributionDTO progressDistribution) {
        this.progressDistribution = progressDistribution;
    }

    public SODashboardBudgetAnalysisDTO getBudgetAnalysis() {
        return budgetAnalysis;
    }

    public void setBudgetAnalysis(SODashboardBudgetAnalysisDTO budgetAnalysis) {
        this.budgetAnalysis = budgetAnalysis;
    }

    public SODashboardRiskAssessmentDTO getRiskAssessment() {
        return riskAssessment;
    }

    public void setRiskAssessment(SODashboardRiskAssessmentDTO riskAssessment) {
        this.riskAssessment = riskAssessment;
    }

    public Page<NodeActivityTimelineDTO> getRecentActivityTimeline() {
        return recentActivityTimeline;
    }

    public void setRecentActivityTimeline(Page<NodeActivityTimelineDTO> recentActivityTimeline) {
        this.recentActivityTimeline = recentActivityTimeline;
    }

    public Page<SODashboardNodeSummaryDTO> getDetailedNodeReport() {
        return detailedNodeReport;
    }

    public void setDetailedNodeReport(Page<SODashboardNodeSummaryDTO> detailedNodeReport) {
        this.detailedNodeReport = detailedNodeReport;
    }

    public String getExecutiveSummary() {
        return executiveSummary;
    }

    public void setExecutiveSummary(String executiveSummary) {
        this.executiveSummary = executiveSummary;
    }

    public DashboardInsights getInsights() {
        return insights;
    }

    public void setInsights(DashboardInsights insights) {
        this.insights = insights;
    }
}
