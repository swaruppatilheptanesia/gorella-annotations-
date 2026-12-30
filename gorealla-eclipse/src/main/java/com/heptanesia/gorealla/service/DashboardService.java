package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.dashboard.*;
import com.heptanesia.gorealla.dto.notification.NotificationDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface DashboardService {
    
    // Project Dashboard
    ProjectDashboardDTO getProjectDashboard(String projectId);
    List<ProjectDashboardDTO> getMultiProjectDashboard(List<String> projectIds);
    Map<String, Object> getProjectHealthMetrics(String projectId);
    List<CriticalNodeDTO> getCriticalPath(String projectId);
    List<RiskIndicatorDTO> getProjectRisks(String projectId);
    
    // User Dashboard
    UserDashboardDTO getUserDashboard(String userId);
    Map<String, Object> getUserPerformanceMetrics(String userId, LocalDate startDate, LocalDate endDate);
    List<ProjectSummaryDTO> getUserProjects(String userId);
    Map<String, Object> getUserWorkload(String userId);
    
    // Company Dashboard
    CompanyDashboardDTO getCompanyDashboard();
    Map<String, Object> getCompanyMetrics(LocalDate startDate, LocalDate endDate);
    List<ProjectDashboardDTO> getAllActiveProjects();
    Map<String, Object> getResourceUtilization();
    
    // Node Dashboard
    NodeDashboardDTO getNodeDashboard(String nodeId);
    Map<String, Object> getNodeMetrics(String nodeId);
    List<ActivityDTO> getNodeRecentActivities(String nodeId, int limit);
    Map<String, Object> getNodeCompletionTrend(String nodeId, int days);
    
    // Activity Tracking
    List<ActivityDTO> getRecentActivities(int limit);
    List<ActivityDTO> getProjectActivities(String projectId, int limit);
    List<ActivityDTO> getUserActivities(String userId, int limit);
    Map<String, List<ActivityDTO>> getActivitiesByType(LocalDate startDate, LocalDate endDate);
    
    // Performance Metrics
    Map<String, Object> getOverallPerformanceMetrics();
    Map<String, Object> getProjectPerformanceMetrics(String projectId);
    Map<String, Object> getTeamPerformanceMetrics(LocalDate startDate, LocalDate endDate);
    List<ResourceUtilizationDTO> getResourceUtilizationReport();
    
    // Financial Dashboard
    FinancialDashboardDTO getFinancialDashboard(String projectId);
    Map<String, Object> getBudgetAnalysis(String projectId);
    List<CostVarianceDTO> getCostVarianceReport(String projectId);
    Map<String, Object> getFinancialTrends(String projectId, int months);
    
    // Milestone and Timeline
    List<MilestoneDTO> getUpcomingMilestones(int days);
    List<MilestoneDTO> getProjectMilestones(String projectId);
    Map<String, Object> getTimelineAnalysis(String projectId);
    List<DelayedNodeDTO> getDelayedNodes(String projectId);
    
    // Quality Metrics
    Map<String, Object> getQualityMetrics(String projectId);
    List<QualityIssueDTO> getQualityIssues(String projectId);
    Map<String, Object> getDefectAnalysis(String projectId);
    
    // Stakeholder Dashboard
    List<StakeholderPerformanceDTO> getStakeholderPerformance();
    Map<String, Object> getContractorMetrics();
    List<Map<String, Object>> getVendorRatings();
    
    // Notifications and Alerts
    List<AlertDTO> getActiveAlerts(String userId);
    List<NotificationDTO> getPendingNotifications(String userId);
    Map<String, Integer> getNotificationSummary(String userId);
    
    // Custom Reports
    Map<String, Object> generateCustomReport(ReportRequestDTO request);
    List<Map<String, Object>> getKPIReport(String projectId);
    Map<String, Object> getExecutiveSummary(String projectId);
    
    // Trends and Analytics
    Map<String, Object> getProgressTrends(String projectId, int days);
    Map<String, Object> getProductivityTrends(int days);
    Map<String, Object> getCostTrends(String projectId, int months);
    List<TrendAnalysisDTO> getComprehensiveTrends(String projectId);
    
    // Comparison and Benchmarking
    Map<String, Object> compareProjects(List<String> projectIds);
    Map<String, Object> benchmarkProject(String projectId);
    List<BenchmarkDTO> getIndustryBenchmarks(String projectType);
    
    // Forecasting
    ForecastDTO getProjectForecast(String projectId);
    Map<String, Object> getCompletionForecast(String projectId);
    List<ResourceForecastDTO> getResourceForecast(int months);
    
    // Health Check
    HealthCheckDTO getSystemHealthCheck();
    Map<String, Object> getDataQualityMetrics();
    List<AnomalyDTO> detectAnomalies(String projectId);
}