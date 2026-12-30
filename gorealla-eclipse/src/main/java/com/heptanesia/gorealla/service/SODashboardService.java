package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.dashboard.*;
import com.heptanesia.gorealla.dto.node.NodeActivityTimelineDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service interface for Site Operations Dashboard
 * Provides comprehensive dashboard data for project management and monitoring
 */
public interface SODashboardService {
    
    // ===== MAIN DASHBOARD METHODS =====
    
    /**
     * Get complete dashboard data for a project
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @param pageable Pagination for detailed report
     * @return Complete dashboard response with all sections
     */
    SODashboardResponseDTO getProjectDashboard(String projectId, SODashboardFilterRequest filters, Pageable pageable);
    
    /**
     * Get dashboard data with default filters (last 30 days)
     * @param projectId Project identifier
     * @param pageable Pagination for detailed report
     * @return Complete dashboard response
     */
    SODashboardResponseDTO getProjectDashboardDefault(String projectId, Pageable pageable);
    
    // ===== KPI SUMMARY METHODS =====
    
    /**
     * Get KPI summary for a project
     * @param projectId Project identifier
     * @param startDate Start date for metrics calculation
     * @param endDate End date for metrics calculation
     * @return KPI summary DTO
     */
    SODashboardKPIDTO getKPISummary(String projectId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get KPI summary with date range preset
     * @param projectId Project identifier
     * @param dateRangePreset Preset (LAST_7_DAYS, LAST_30_DAYS, etc.)
     * @return KPI summary DTO
     */
    SODashboardKPIDTO getKPISummaryByPreset(String projectId, String dateRangePreset);
    
    // ===== PROGRESS DISTRIBUTION METHODS =====
    
    /**
     * Get progress distribution for a project
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @return Progress distribution DTO
     */
    SODashboardProgressDistributionDTO getProgressDistribution(String projectId, SODashboardFilterRequest filters);
    
    /**
     * Get progress trend over time
     * @param projectId Project identifier
     * @param startDate Start date
     * @param endDate End date
     * @return Progress distribution with trend data
     */
    SODashboardProgressDistributionDTO getProgressTrend(String projectId, LocalDateTime startDate, LocalDateTime endDate);
    
    // ===== BUDGET ANALYSIS METHODS =====
    
    /**
     * Get budget analysis for a project
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @return Budget analysis DTO
     */
    SODashboardBudgetAnalysisDTO getBudgetAnalysis(String projectId, SODashboardFilterRequest filters);
    
    /**
     * Get spending trend over time
     * @param projectId Project identifier
     * @param startDate Start date
     * @param endDate End date
     * @return Budget analysis with spending trend
     */
    SODashboardBudgetAnalysisDTO getSpendingTrend(String projectId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get over-budget nodes
     * @param projectId Project identifier
     * @param minVariancePercentage Minimum variance percentage to include
     * @param limit Maximum number of nodes to return
     * @return List of over-budget nodes
     */
    List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode> getOverBudgetNodes(String projectId, Double minVariancePercentage, int limit);
    
    /**
     * Get critical over-budget nodes (>20% variance)
     * @param projectId Project identifier
     * @return List of critical over-budget nodes
     */
    List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode> getCriticalOverBudgetNodes(String projectId);
    
    // ===== RISK ASSESSMENT METHODS =====
    
    /**
     * Get risk assessment for a project
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @return Risk assessment DTO
     */
    SODashboardRiskAssessmentDTO getRiskAssessment(String projectId, SODashboardFilterRequest filters);
    
    /**
     * Calculate risk level for a specific node
     * @param nodeId Node identifier
     * @return Risk level (Low, Medium, High, Critical)
     */
    String calculateNodeRiskLevel(String nodeId);
    
    /**
     * Get high-risk nodes
     * @param projectId Project identifier
     * @param limit Maximum number of nodes to return
     * @return List of high-risk nodes
     */
    List<SODashboardRiskAssessmentDTO.RiskNode> getHighRiskNodes(String projectId, int limit);
    
    /**
     * Get critical-risk nodes
     * @param projectId Project identifier
     * @return List of critical-risk nodes
     */
    List<SODashboardRiskAssessmentDTO.RiskNode> getCriticalRiskNodes(String projectId);
    
    // ===== ACTIVITY TIMELINE METHODS =====
    
    /**
     * Get recent activity timeline
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @param pageable Pagination
     * @return Paginated activity timeline
     */
    Page<NodeActivityTimelineDTO> getRecentActivityTimeline(String projectId, SODashboardFilterRequest filters, Pageable pageable);
    
    /**
     * Get activity timeline for a specific date range
     * @param projectId Project identifier
     * @param startDate Start date
     * @param endDate End date
     * @param pageable Pagination
     * @return Paginated activity timeline
     */
    Page<NodeActivityTimelineDTO> getActivityTimelineByDateRange(String projectId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    // ===== DETAILED NODE REPORT METHODS =====
    
    /**
     * Get detailed node report with filters
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @param pageable Pagination
     * @return Paginated node summary list
     */
    Page<SODashboardNodeSummaryDTO> getDetailedNodeReport(String projectId, SODashboardFilterRequest filters, Pageable pageable);
    
    /**
     * Get problem nodes (over budget OR delayed OR has open issues)
     * @param projectId Project identifier
     * @param pageable Pagination
     * @return Paginated problem nodes
     */
    Page<SODashboardNodeSummaryDTO> getProblemNodes(String projectId, Pageable pageable);
    
    /**
     * Get critical nodes (high priority + delayed + over budget)
     * @param projectId Project identifier
     * @param pageable Pagination
     * @return Paginated critical nodes
     */
    Page<SODashboardNodeSummaryDTO> getCriticalNodes(String projectId, Pageable pageable);
    
    /**
     * Get delayed nodes
     * @param projectId Project identifier
     * @param minDelayDays Minimum delay in days
     * @param pageable Pagination
     * @return Paginated delayed nodes
     */
    Page<SODashboardNodeSummaryDTO> getDelayedNodes(String projectId, Integer minDelayDays, Pageable pageable);
    
    // ===== INSIGHTS AND SUMMARY METHODS =====
    
    /**
     * Generate executive summary for the project
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @return Executive summary text
     */
    String generateExecutiveSummary(String projectId, SODashboardFilterRequest filters);
    
    /**
     * Get dashboard insights (alerts, warnings, highlights)
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @return Dashboard insights
     */
    SODashboardResponseDTO.DashboardInsights getDashboardInsights(String projectId, SODashboardFilterRequest filters);
    
    // ===== EXPORT METHODS =====
    
    /**
     * Export dashboard data to PDF
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @return PDF byte array
     */
    byte[] exportDashboardToPDF(String projectId, SODashboardFilterRequest filters);
    
    /**
     * Export dashboard data to Excel
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @return Excel byte array
     */
    byte[] exportDashboardToExcel(String projectId, SODashboardFilterRequest filters);
    
    // ===== UTILITY METHODS =====
    
    /**
     * Apply date range preset to filter request
     * @param preset Date range preset
     * @return Filter request with dates set
     */
    SODashboardFilterRequest applyDateRangePreset(String preset);
    
    /**
     * Validate filter request
     * @param filters Filter request to validate
     * @return true if valid, false otherwise
     */
    boolean validateFilterRequest(SODashboardFilterRequest filters);
    
    /**
     * Get default filter request (last 30 days, all levels, all statuses)
     * @return Default filter request
     */
    SODashboardFilterRequest getDefaultFilters();
}
