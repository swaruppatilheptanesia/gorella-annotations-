package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.dashboard.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.DashboardService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
    
    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);
    
    private final DashboardService dashboardService;
    private final ApiResponseBuilder responseBuilder;
    
    public DashboardController(DashboardService dashboardService, 
                             ApiResponseBuilder responseBuilder) {
        this.dashboardService = dashboardService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== Project Dashboard =====
    
    /**
     * Get project dashboard
     */
    @GetMapping("/projects/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ProjectDashboardDTO>> getProjectDashboard(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching dashboard for project: {}", projectId);
        
        try {
            ProjectDashboardDTO dashboard = dashboardService.getProjectDashboard(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Project dashboard retrieved successfully", dashboard)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Project not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching project dashboard: ", e);
            throw new ServerErrorException("Failed to fetch project dashboard");
        }
    }
    
    /**
     * Get multi-project dashboard
     */
    @PostMapping("/projects/multi")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<List<ProjectDashboardDTO>>> getMultiProjectDashboard(
            @RequestBody List<String> projectIds,
            HttpServletRequest request) {
        
        logger.info("Fetching dashboard for {} projects", projectIds.size());
        
        try {
            List<ProjectDashboardDTO> dashboards = dashboardService.getMultiProjectDashboard(projectIds);
            return ResponseEntity.ok(
                responseBuilder.success("Multi-project dashboard retrieved successfully", dashboards)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching multi-project dashboard: ", e);
            throw new ServerErrorException("Failed to fetch dashboard");
        }
    }
    
    /**
     * Get project health metrics
     */
    @GetMapping("/projects/{projectId}/health")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProjectHealthMetrics(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching health metrics for project: {}", projectId);
        
        try {
            Map<String, Object> metrics = dashboardService.getProjectHealthMetrics(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Project health metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching health metrics: ", e);
            throw new ServerErrorException("Failed to fetch metrics");
        }
    }
    
    /**
     * Get critical path
     */
    @GetMapping("/projects/{projectId}/critical-path")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<CriticalNodeDTO>>> getCriticalPath(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching critical path for project: {}", projectId);
        
        try {
            List<CriticalNodeDTO> criticalPath = dashboardService.getCriticalPath(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Critical path retrieved successfully", criticalPath)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching critical path: ", e);
            throw new ServerErrorException("Failed to fetch critical path");
        }
    }
    
    /**
     * Get project risks
     */
    @GetMapping("/projects/{projectId}/risks")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RiskIndicatorDTO>>> getProjectRisks(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching risks for project: {}", projectId);
        
        try {
            List<RiskIndicatorDTO> risks = dashboardService.getProjectRisks(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Project risks retrieved successfully", risks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project risks: ", e);
            throw new ServerErrorException("Failed to fetch risks");
        }
    }
    
    // ===== User Dashboard =====
    
    /**
     * Get current user dashboard
     */
    @GetMapping("/my-dashboard")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserDashboardDTO>> getMyDashboard(
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Fetching dashboard for user: {}", userId);
        
        try {
            UserDashboardDTO dashboard = dashboardService.getUserDashboard(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User dashboard retrieved successfully", dashboard)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user dashboard: ", e);
            throw new ServerErrorException("Failed to fetch dashboard");
        }
    }
    
    /**
     * Get user dashboard by ID
     */
    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<UserDashboardDTO>> getUserDashboard(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Fetching dashboard for user: {}", userId);
        
        try {
            UserDashboardDTO dashboard = dashboardService.getUserDashboard(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User dashboard retrieved successfully", dashboard)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user dashboard: ", e);
            throw new ServerErrorException("Failed to fetch dashboard");
        }
    }
    
    /**
     * Get user performance metrics
     */
    @GetMapping("/users/{userId}/performance")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserPerformanceMetrics(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching performance metrics for user: {} from {} to {}", userId, startDate, endDate);
        
        try {
            Map<String, Object> metrics = dashboardService.getUserPerformanceMetrics(userId, startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Performance metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching performance metrics: ", e);
            throw new ServerErrorException("Failed to fetch metrics");
        }
    }
    
    /**
     * Get user projects summary
     */
    @GetMapping("/users/{userId}/projects")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<List<ProjectSummaryDTO>>> getUserProjects(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Fetching projects for user: {}", userId);
        
        try {
            List<ProjectSummaryDTO> projects = dashboardService.getUserProjects(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User projects retrieved successfully", projects)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user projects: ", e);
            throw new ServerErrorException("Failed to fetch projects");
        }
    }
    
    /**
     * Get user workload
     */
    @GetMapping("/users/{userId}/workload")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserWorkload(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Fetching workload for user: {}", userId);
        
        try {
            Map<String, Object> workload = dashboardService.getUserWorkload(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User workload retrieved successfully", workload)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user workload: ", e);
            throw new ServerErrorException("Failed to fetch workload");
        }
    }
    
    // ===== Company Dashboard =====
    
    /**
     * Get company dashboard
     */
    @GetMapping("/company")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<CompanyDashboardDTO>> getCompanyDashboard(
            HttpServletRequest request) {
        
        logger.info("Fetching company dashboard");
        
        try {
            CompanyDashboardDTO dashboard = dashboardService.getCompanyDashboard();
            return ResponseEntity.ok(
                responseBuilder.success("Company dashboard retrieved successfully", dashboard)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching company dashboard: ", e);
            throw new ServerErrorException("Failed to fetch dashboard");
        }
    }
    
    /**
     * Get company metrics
     */
    @GetMapping("/company/metrics")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCompanyMetrics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching company metrics from {} to {}", startDate, endDate);
        
        try {
            Map<String, Object> metrics = dashboardService.getCompanyMetrics(startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Company metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching company metrics: ", e);
            throw new ServerErrorException("Failed to fetch metrics");
        }
    }
    
    /**
     * Get all active projects
     */
    @GetMapping("/company/active-projects")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<List<ProjectDashboardDTO>>> getAllActiveProjects(
            HttpServletRequest request) {
        
        logger.info("Fetching all active projects");
        
        try {
            List<ProjectDashboardDTO> projects = dashboardService.getAllActiveProjects();
            return ResponseEntity.ok(
                responseBuilder.success("Active projects retrieved successfully", projects)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching active projects: ", e);
            throw new ServerErrorException("Failed to fetch projects");
        }
    }
    
    /**
     * Get resource utilization
     */
    @GetMapping("/company/resource-utilization")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getResourceUtilization(
            HttpServletRequest request) {
        
        logger.info("Fetching resource utilization");
        
        try {
            Map<String, Object> utilization = dashboardService.getResourceUtilization();
            return ResponseEntity.ok(
                responseBuilder.success("Resource utilization retrieved successfully", utilization)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching resource utilization: ", e);
            throw new ServerErrorException("Failed to fetch utilization");
        }
    }
    
    // ===== Node Dashboard =====
    
    /**
     * Get node dashboard
     */
    @GetMapping("/nodes/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeDashboardDTO>> getNodeDashboard(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching dashboard for node: {}", nodeId);
        
        try {
            NodeDashboardDTO dashboard = dashboardService.getNodeDashboard(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node dashboard retrieved successfully", dashboard)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node dashboard: ", e);
            throw new ServerErrorException("Failed to fetch dashboard");
        }
    }
    
    /**
     * Get node metrics
     */
    @GetMapping("/nodes/{nodeId}/metrics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNodeMetrics(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching metrics for node: {}", nodeId);
        
        try {
            Map<String, Object> metrics = dashboardService.getNodeMetrics(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node metrics: ", e);
            throw new ServerErrorException("Failed to fetch metrics");
        }
    }
    
    /**
     * Get node recent activities
     */
    @GetMapping("/nodes/{nodeId}/activities")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ActivityDTO>>> getNodeRecentActivities(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching recent activities for node: {}", nodeId);
        
        try {
            List<ActivityDTO> activities = dashboardService.getNodeRecentActivities(nodeId, limit);
            return ResponseEntity.ok(
                responseBuilder.success("Node activities retrieved successfully", activities)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node activities: ", e);
            throw new ServerErrorException("Failed to fetch activities");
        }
    }
    
    /**
     * Get node completion trend
     */
    @GetMapping("/nodes/{nodeId}/completion-trend")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNodeCompletionTrend(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "30") int days,
            HttpServletRequest request) {
        
        logger.info("Fetching completion trend for node: {} for {} days", nodeId, days);
        
        try {
            Map<String, Object> trend = dashboardService.getNodeCompletionTrend(nodeId, days);
            return ResponseEntity.ok(
                responseBuilder.success("Completion trend retrieved successfully", trend)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching completion trend: ", e);
            throw new ServerErrorException("Failed to fetch trend");
        }
    }
    
    // ===== Activity Tracking =====
    
    /**
     * Get recent activities
     */
    @GetMapping("/activities/recent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ActivityDTO>>> getRecentActivities(
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching {} recent activities", limit);
        
        try {
            List<ActivityDTO> activities = dashboardService.getRecentActivities(limit);
            return ResponseEntity.ok(
                responseBuilder.success("Recent activities retrieved successfully", activities)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recent activities: ", e);
            throw new ServerErrorException("Failed to fetch activities");
        }
    }
    
    /**
     * Get project activities
     */
    @GetMapping("/activities/projects/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ActivityDTO>>> getProjectActivities(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching activities for project: {}", projectId);
        
        try {
            List<ActivityDTO> activities = dashboardService.getProjectActivities(projectId, limit);
            return ResponseEntity.ok(
                responseBuilder.success("Project activities retrieved successfully", activities)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project activities: ", e);
            throw new ServerErrorException("Failed to fetch activities");
        }
    }
    
    /**
     * Get user activities
     */
    @GetMapping("/activities/users/{userId}")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<List<ActivityDTO>>> getUserActivities(
            @PathVariable String userId,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching activities for user: {}", userId);
        
        try {
            List<ActivityDTO> activities = dashboardService.getUserActivities(userId, limit);
            return ResponseEntity.ok(
                responseBuilder.success("User activities retrieved successfully", activities)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user activities: ", e);
            throw new ServerErrorException("Failed to fetch activities");
        }
    }
    
    /**
     * Get activities by type
     */
    @GetMapping("/activities/by-type")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, List<ActivityDTO>>>> getActivitiesByType(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching activities by type from {} to {}", startDate, endDate);
        
        try {
            Map<String, List<ActivityDTO>> activities = dashboardService.getActivitiesByType(startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Activities retrieved successfully", activities)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching activities by type: ", e);
            throw new ServerErrorException("Failed to fetch activities");
        }
    }
    
    // ===== Performance Metrics =====
    
    /**
     * Get overall performance metrics
     */
    @GetMapping("/performance/overall")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOverallPerformanceMetrics(
            HttpServletRequest request) {
        
        logger.info("Fetching overall performance metrics");
        
        try {
            Map<String, Object> metrics = dashboardService.getOverallPerformanceMetrics();
            return ResponseEntity.ok(
                responseBuilder.success("Performance metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching performance metrics: ", e);
            throw new ServerErrorException("Failed to fetch metrics");
        }
    }
    
    /**
     * Get project performance metrics
     */
    @GetMapping("/performance/projects/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProjectPerformanceMetrics(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching performance metrics for project: {}", projectId);
        
        try {
            Map<String, Object> metrics = dashboardService.getProjectPerformanceMetrics(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Project performance metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project performance: ", e);
            throw new ServerErrorException("Failed to fetch metrics");
        }
    }
    
    /**
     * Get team performance metrics
     */
    @GetMapping("/performance/team")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTeamPerformanceMetrics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching team performance from {} to {}", startDate, endDate);
        
        try {
            Map<String, Object> metrics = dashboardService.getTeamPerformanceMetrics(startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Team performance metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching team performance: ", e);
            throw new ServerErrorException("Failed to fetch metrics");
        }
    }
    
    /**
     * Get resource utilization report
     */
    @GetMapping("/performance/resource-utilization")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<List<ResourceUtilizationDTO>>> getResourceUtilizationReport(
            HttpServletRequest request) {
        
        logger.info("Fetching resource utilization report");
        
        try {
            List<ResourceUtilizationDTO> report = dashboardService.getResourceUtilizationReport();
            return ResponseEntity.ok(
                responseBuilder.success("Resource utilization report retrieved successfully", report)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching resource report: ", e);
            throw new ServerErrorException("Failed to fetch report");
        }
    }
    
    // ===== Financial Dashboard =====
    
    /**
     * Get financial dashboard
     */
    @GetMapping("/financial/{projectId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<FinancialDashboardDTO>> getFinancialDashboard(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching financial dashboard for project: {}", projectId);
        
        try {
            FinancialDashboardDTO dashboard = dashboardService.getFinancialDashboard(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Financial dashboard retrieved successfully", dashboard)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching financial dashboard: ", e);
            throw new ServerErrorException("Failed to fetch dashboard");
        }
    }
    
    /**
     * Get budget analysis
     */
    @GetMapping("/financial/{projectId}/budget-analysis")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBudgetAnalysis(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching budget analysis for project: {}", projectId);
        
        try {
            Map<String, Object> analysis = dashboardService.getBudgetAnalysis(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Budget analysis retrieved successfully", analysis)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching budget analysis: ", e);
            throw new ServerErrorException("Failed to fetch analysis");
        }
    }
    
    /**
     * Get cost variance report
     */
    @GetMapping("/financial/{projectId}/cost-variance")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<List<CostVarianceDTO>>> getCostVarianceReport(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching cost variance for project: {}", projectId);
        
        try {
            List<CostVarianceDTO> variance = dashboardService.getCostVarianceReport(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Cost variance report retrieved successfully", variance)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching cost variance: ", e);
            throw new ServerErrorException("Failed to fetch report");
        }
    }
    
    /**
     * Get financial trends
     */
    @GetMapping("/financial/{projectId}/trends")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFinancialTrends(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "6") int months,
            HttpServletRequest request) {
        
        logger.info("Fetching financial trends for project: {} for {} months", projectId, months);
        
        try {
            Map<String, Object> trends = dashboardService.getFinancialTrends(projectId, months);
            return ResponseEntity.ok(
                responseBuilder.success("Financial trends retrieved successfully", trends)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching financial trends: ", e);
            throw new ServerErrorException("Failed to fetch trends");
        }
    }
    
    // ===== Milestone and Timeline =====
    
    /**
     * Get upcoming milestones
     */
    @GetMapping("/milestones/upcoming")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<MilestoneDTO>>> getUpcomingMilestones(
            @RequestParam(defaultValue = "30") int days,
            HttpServletRequest request) {
        
        logger.info("Fetching upcoming milestones for next {} days", days);
        
        try {
            List<MilestoneDTO> milestones = dashboardService.getUpcomingMilestones(days);
            return ResponseEntity.ok(
                responseBuilder.success("Upcoming milestones retrieved successfully", milestones)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching milestones: ", e);
            throw new ServerErrorException("Failed to fetch milestones");
        }
    }
    
    /**
     * Get project milestones
     */
    @GetMapping("/milestones/projects/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<MilestoneDTO>>> getProjectMilestones(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching milestones for project: {}", projectId);
        
        try {
            List<MilestoneDTO> milestones = dashboardService.getProjectMilestones(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Project milestones retrieved successfully", milestones)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project milestones: ", e);
            throw new ServerErrorException("Failed to fetch milestones");
        }
    }
    
    /**
     * Get timeline analysis
     */
    @GetMapping("/timeline/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTimelineAnalysis(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching timeline analysis for project: {}", projectId);
        
        try {
            Map<String, Object> analysis = dashboardService.getTimelineAnalysis(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Timeline analysis retrieved successfully", analysis)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching timeline analysis: ", e);
            throw new ServerErrorException("Failed to fetch analysis");
        }
    }
    
    /**
     * Get delayed nodes
     */
    @GetMapping("/timeline/{projectId}/delayed-nodes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<DelayedNodeDTO>>> getDelayedNodes(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching delayed nodes for project: {}", projectId);
        
        try {
            List<DelayedNodeDTO> nodes = dashboardService.getDelayedNodes(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Delayed nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching delayed nodes: ", e);
            throw new ServerErrorException("Failed to fetch nodes");
        }
    }
    
    // ===== Quality Metrics =====
    
    /**
     * Get quality metrics
     */
    @GetMapping("/quality/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getQualityMetrics(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching quality metrics for project: {}", projectId);
        
        try {
            Map<String, Object> metrics = dashboardService.getQualityMetrics(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Quality metrics retrieved successfully", metrics)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching quality metrics: ", e);
            throw new ServerErrorException("Failed to fetch metrics");
        }
    }
    
    /**
     * Get quality issues
     */
    @GetMapping("/quality/{projectId}/issues")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<QualityIssueDTO>>> getQualityIssues(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching quality issues for project: {}", projectId);
        
        try {
            List<QualityIssueDTO> issues = dashboardService.getQualityIssues(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Quality issues retrieved successfully", issues)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching quality issues: ", e);
            throw new ServerErrorException("Failed to fetch issues");
        }
    }
    
    /**
     * Get defect analysis
     */
    @GetMapping("/quality/{projectId}/defect-analysis")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDefectAnalysis(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching defect analysis for project: {}", projectId);
        
        try {
            Map<String, Object> analysis = dashboardService.getDefectAnalysis(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Defect analysis retrieved successfully", analysis)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching defect analysis: ", e);
            throw new ServerErrorException("Failed to fetch analysis");
        }
    }
    
    // ===== Custom Reports =====
    
    /**
     * Generate custom report
     */
    @PostMapping("/reports/custom")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateCustomReport(
            @Valid @RequestBody ReportRequestDTO request,
            HttpServletRequest httpRequest) {
        
        logger.info("Generating custom report of type: {}", request.getReportType());
        
        try {
            Map<String, Object> report = dashboardService.generateCustomReport(request);
            return ResponseEntity.ok(
                responseBuilder.success("Custom report generated successfully", report)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating custom report: ", e);
            throw new ServerErrorException("Failed to generate report");
        }
    }
    
    /**
     * Get KPI report
     */
    @GetMapping("/reports/kpi/{projectId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getKPIReport(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching KPI report for project: {}", projectId);
        
        try {
            List<Map<String, Object>> report = dashboardService.getKPIReport(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("KPI report retrieved successfully", report)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching KPI report: ", e);
            throw new ServerErrorException("Failed to fetch report");
        }
    }
    
    /**
     * Get executive summary
     */
    @GetMapping("/reports/executive-summary/{projectId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getExecutiveSummary(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching executive summary for project: {}", projectId);
        
        try {
            Map<String, Object> summary = dashboardService.getExecutiveSummary(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Executive summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching executive summary: ", e);
            throw new ServerErrorException("Failed to fetch summary");
        }
    }
}