package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.dto.dashboard.*;
import com.heptanesia.gorealla.dto.node.NodeActivityTimelineDTO;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.exception.ServerErrorException;
import com.heptanesia.gorealla.exception.ValidationException;
import com.heptanesia.gorealla.service.SODashboardService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST Controller for Site Operations Dashboard
 * Provides comprehensive dashboard endpoints for project monitoring and analytics
 */
@RestController
@RequestMapping("/api/v1/so-dashboard")
public class SODashboardController {
    
    private static final Logger logger = LoggerFactory.getLogger(SODashboardController.class);
    
    private final SODashboardService soDashboardService;
    private final ApiResponseBuilder responseBuilder;
    
    public SODashboardController(SODashboardService soDashboardService,
                                ApiResponseBuilder responseBuilder) {
        this.soDashboardService = soDashboardService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== MAIN DASHBOARD ENDPOINTS =====
    
    /**
     * Get complete dashboard for a project with default filters (last 30 days)
     * 
     * @param projectId Project identifier
     * @param pageable Pagination for detailed report
     * @param request HTTP request
     * @return Complete dashboard response
     */
    @GetMapping("/projects/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardResponseDTO>> getProjectDashboard(
            @PathVariable String projectId,
            @PageableDefault(size = 20, sort = "nodeName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching dashboard for project: {} with default filters", projectId);
        
        try {
            SODashboardResponseDTO dashboard = soDashboardService.getProjectDashboardDefault(projectId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Dashboard retrieved successfully", dashboard)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Project not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching dashboard for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch dashboard");
        }
    }
    
    /**
     * Get complete dashboard with custom filters
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @param pageable Pagination for detailed report
     * @param request HTTP request
     * @return Complete dashboard response
     */
    @PostMapping("/projects/{projectId}/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardResponseDTO>> getProjectDashboardWithFilters(
            @PathVariable String projectId,
            @Valid @RequestBody SODashboardFilterRequest filters,
            @PageableDefault(size = 20, sort = "nodeName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching dashboard for project: {} with custom filters", projectId);
        
        try {
            SODashboardResponseDTO dashboard = soDashboardService.getProjectDashboard(projectId, filters, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Dashboard retrieved successfully", dashboard)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Project not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Invalid filter request: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching dashboard for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch dashboard");
        }
    }
    
    // ===== KPI ENDPOINTS =====
    
    /**
     * Get KPI summary for a project with date range
     * 
     * @param projectId Project identifier
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @param request HTTP request
     * @return KPI summary
     */
    @GetMapping("/projects/{projectId}/kpi")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardKPIDTO>> getKPISummary(
            @PathVariable String projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching KPI summary for project: {}", projectId);
        
        try {
            SODashboardKPIDTO kpi = soDashboardService.getKPISummary(projectId, startDate, endDate);
            
            return ResponseEntity.ok(
                responseBuilder.success("KPI summary retrieved successfully", kpi)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Project not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching KPI summary for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch KPI summary");
        }
    }
    
    /**
     * Get KPI summary with date range preset
     * 
     * @param projectId Project identifier
     * @param preset Date range preset (LAST_7_DAYS, LAST_30_DAYS, etc.)
     * @param request HTTP request
     * @return KPI summary
     */
    @GetMapping("/projects/{projectId}/kpi/preset/{preset}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardKPIDTO>> getKPISummaryByPreset(
            @PathVariable String projectId,
            @PathVariable String preset,
            HttpServletRequest request) {
        
        logger.info("Fetching KPI summary for project: {} with preset: {}", projectId, preset);
        
        try {
            SODashboardKPIDTO kpi = soDashboardService.getKPISummaryByPreset(projectId, preset);
            
            return ResponseEntity.ok(
                responseBuilder.success("KPI summary retrieved successfully", kpi)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching KPI summary for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch KPI summary");
        }
    }
    
    // ===== PROGRESS ENDPOINTS =====
    
    /**
     * Get progress distribution for a project
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria (optional)
     * @param request HTTP request
     * @return Progress distribution
     */
    @PostMapping("/projects/{projectId}/progress")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardProgressDistributionDTO>> getProgressDistribution(
            @PathVariable String projectId,
            @RequestBody(required = false) SODashboardFilterRequest filters,
            HttpServletRequest request) {
        
        logger.info("Fetching progress distribution for project: {}", projectId);
        
        try {
            SODashboardProgressDistributionDTO progress = soDashboardService.getProgressDistribution(projectId, filters);
            
            return ResponseEntity.ok(
                responseBuilder.success("Progress distribution retrieved successfully", progress)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching progress distribution for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch progress distribution");
        }
    }
    
    /**
     * Get progress trend over time
     * 
     * @param projectId Project identifier
     * @param startDate Start date
     * @param endDate End date
     * @param request HTTP request
     * @return Progress distribution with trend
     */
    @GetMapping("/projects/{projectId}/progress/trend")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardProgressDistributionDTO>> getProgressTrend(
            @PathVariable String projectId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching progress trend for project: {} from {} to {}", projectId, startDate, endDate);
        
        try {
            SODashboardProgressDistributionDTO progress = soDashboardService.getProgressTrend(projectId, startDate, endDate);
            
            return ResponseEntity.ok(
                responseBuilder.success("Progress trend retrieved successfully", progress)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching progress trend for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch progress trend");
        }
    }
    
    // ===== BUDGET ENDPOINTS =====
    
    /**
     * Get budget analysis for a project
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria (optional)
     * @param request HTTP request
     * @return Budget analysis
     */
    @PostMapping("/projects/{projectId}/budget")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardBudgetAnalysisDTO>> getBudgetAnalysis(
            @PathVariable String projectId,
            @RequestBody(required = false) SODashboardFilterRequest filters,
            HttpServletRequest request) {
        
        logger.info("Fetching budget analysis for project: {}", projectId);
        
        try {
            SODashboardBudgetAnalysisDTO budget = soDashboardService.getBudgetAnalysis(projectId, filters);
            
            return ResponseEntity.ok(
                responseBuilder.success("Budget analysis retrieved successfully", budget)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching budget analysis for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch budget analysis");
        }
    }
    
    /**
     * Get spending trend over time
     * 
     * @param projectId Project identifier
     * @param startDate Start date
     * @param endDate End date
     * @param request HTTP request
     * @return Budget analysis with spending trend
     */
    @GetMapping("/projects/{projectId}/budget/trend")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardBudgetAnalysisDTO>> getSpendingTrend(
            @PathVariable String projectId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching spending trend for project: {} from {} to {}", projectId, startDate, endDate);
        
        try {
            SODashboardBudgetAnalysisDTO budget = soDashboardService.getSpendingTrend(projectId, startDate, endDate);
            
            return ResponseEntity.ok(
                responseBuilder.success("Spending trend retrieved successfully", budget)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching spending trend for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch spending trend");
        }
    }
    
    /**
     * Get over-budget nodes
     * 
     * @param projectId Project identifier
     * @param minVariancePercentage Minimum variance percentage (default: 0)
     * @param limit Maximum number of nodes to return (default: 10)
     * @param request HTTP request
     * @return List of over-budget nodes
     */
    @GetMapping("/projects/{projectId}/budget/over-budget")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode>>> getOverBudgetNodes(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "0") Double minVariancePercentage,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching over-budget nodes for project: {}", projectId);
        
        try {
            List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode> nodes = 
                    soDashboardService.getOverBudgetNodes(projectId, minVariancePercentage, limit);
            
            return ResponseEntity.ok(
                responseBuilder.success("Over-budget nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching over-budget nodes for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch over-budget nodes");
        }
    }
    
    /**
     * Get critical over-budget nodes (>20% variance)
     * 
     * @param projectId Project identifier
     * @param request HTTP request
     * @return List of critical over-budget nodes
     */
    @GetMapping("/projects/{projectId}/budget/critical-over-budget")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode>>> getCriticalOverBudgetNodes(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching critical over-budget nodes for project: {}", projectId);
        
        try {
            List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode> nodes = 
                    soDashboardService.getCriticalOverBudgetNodes(projectId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Critical over-budget nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching critical over-budget nodes for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch critical over-budget nodes");
        }
    }
    
    // ===== RISK ENDPOINTS =====
    
    /**
     * Get risk assessment for a project
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria (optional)
     * @param request HTTP request
     * @return Risk assessment
     */
    @PostMapping("/projects/{projectId}/risk")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardRiskAssessmentDTO>> getRiskAssessment(
            @PathVariable String projectId,
            @RequestBody(required = false) SODashboardFilterRequest filters,
            HttpServletRequest request) {
        
        logger.info("Fetching risk assessment for project: {}", projectId);
        
        try {
            SODashboardRiskAssessmentDTO risk = soDashboardService.getRiskAssessment(projectId, filters);
            
            return ResponseEntity.ok(
                responseBuilder.success("Risk assessment retrieved successfully", risk)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching risk assessment for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch risk assessment");
        }
    }
    
    /**
     * Calculate risk level for a specific node
     * 
     * @param nodeId Node identifier
     * @param request HTTP request
     * @return Risk level
     */
    @GetMapping("/nodes/{nodeId}/risk-level")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> calculateNodeRiskLevel(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Calculating risk level for node: {}", nodeId);
        
        try {
            String riskLevel = soDashboardService.calculateNodeRiskLevel(nodeId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Risk level calculated successfully", riskLevel)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error calculating risk level for node {}: ", nodeId, e);
            throw new ServerErrorException("Failed to calculate risk level");
        }
    }
    
    /**
     * Get high-risk nodes
     * 
     * @param projectId Project identifier
     * @param limit Maximum number of nodes to return (default: 10)
     * @param request HTTP request
     * @return List of high-risk nodes
     */
    @GetMapping("/projects/{projectId}/risk/high-risk-nodes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SODashboardRiskAssessmentDTO.RiskNode>>> getHighRiskNodes(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching high-risk nodes for project: {}", projectId);
        
        try {
            List<SODashboardRiskAssessmentDTO.RiskNode> nodes = 
                    soDashboardService.getHighRiskNodes(projectId, limit);
            
            return ResponseEntity.ok(
                responseBuilder.success("High-risk nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching high-risk nodes for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch high-risk nodes");
        }
    }
    
    /**
     * Get critical-risk nodes
     * 
     * @param projectId Project identifier
     * @param request HTTP request
     * @return List of critical-risk nodes
     */
    @GetMapping("/projects/{projectId}/risk/critical-risk-nodes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SODashboardRiskAssessmentDTO.RiskNode>>> getCriticalRiskNodes(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching critical-risk nodes for project: {}", projectId);
        
        try {
            List<SODashboardRiskAssessmentDTO.RiskNode> nodes = 
                    soDashboardService.getCriticalRiskNodes(projectId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Critical-risk nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching critical-risk nodes for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch critical-risk nodes");
        }
    }
    
    // ===== ACTIVITY TIMELINE ENDPOINTS =====
    
    /**
     * Get recent activity timeline
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria (optional)
     * @param pageable Pagination
     * @param request HTTP request
     * @return Paginated activity timeline
     */
    @PostMapping("/projects/{projectId}/activity")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeActivityTimelineDTO>>> getRecentActivityTimeline(
            @PathVariable String projectId,
            @RequestBody(required = false) SODashboardFilterRequest filters,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching activity timeline for project: {}", projectId);
        
        try {
            Page<NodeActivityTimelineDTO> activities = 
                    soDashboardService.getRecentActivityTimeline(projectId, filters, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Activity timeline retrieved successfully", activities)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching activity timeline for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch activity timeline");
        }
    }
    
    /**
     * Get activity timeline by date range
     * 
     * @param projectId Project identifier
     * @param startDate Start date
     * @param endDate End date
     * @param pageable Pagination
     * @param request HTTP request
     * @return Paginated activity timeline
     */
    @GetMapping("/projects/{projectId}/activity/date-range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeActivityTimelineDTO>>> getActivityTimelineByDateRange(
            @PathVariable String projectId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching activity timeline for project: {} from {} to {}", projectId, startDate, endDate);
        
        try {
            Page<NodeActivityTimelineDTO> activities = 
                    soDashboardService.getActivityTimelineByDateRange(projectId, startDate, endDate, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Activity timeline retrieved successfully", activities)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching activity timeline for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch activity timeline");
        }
    }
    
    // ===== DETAILED NODE REPORT ENDPOINTS =====
    
    /**
     * Get detailed node report with filters
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria
     * @param pageable Pagination
     * @param request HTTP request
     * @return Paginated node summary list
     */
    @PostMapping("/projects/{projectId}/nodes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<SODashboardNodeSummaryDTO>>> getDetailedNodeReport(
            @PathVariable String projectId,
            @Valid @RequestBody SODashboardFilterRequest filters,
            @PageableDefault(size = 20, sort = "nodeName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching detailed node report for project: {}", projectId);
        
        try {
            Page<SODashboardNodeSummaryDTO> nodes = 
                    soDashboardService.getDetailedNodeReport(projectId, filters, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Detailed node report retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching detailed node report for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch detailed node report");
        }
    }
    
    /**
     * Get problem nodes (over budget OR delayed OR has open issues)
     * 
     * @param projectId Project identifier
     * @param pageable Pagination
     * @param request HTTP request
     * @return Paginated problem nodes
     */
    @GetMapping("/projects/{projectId}/nodes/problems")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<SODashboardNodeSummaryDTO>>> getProblemNodes(
            @PathVariable String projectId,
            @PageableDefault(size = 20, sort = "nodeName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching problem nodes for project: {}", projectId);
        
        try {
            Page<SODashboardNodeSummaryDTO> nodes = soDashboardService.getProblemNodes(projectId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Problem nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching problem nodes for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch problem nodes");
        }
    }
    
    /**
     * Get critical nodes (high priority + delayed + over budget)
     * 
     * @param projectId Project identifier
     * @param pageable Pagination
     * @param request HTTP request
     * @return Paginated critical nodes
     */
    @GetMapping("/projects/{projectId}/nodes/critical")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<SODashboardNodeSummaryDTO>>> getCriticalNodes(
            @PathVariable String projectId,
            @PageableDefault(size = 20, sort = "nodeName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching critical nodes for project: {}", projectId);
        
        try {
            Page<SODashboardNodeSummaryDTO> nodes = soDashboardService.getCriticalNodes(projectId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Critical nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching critical nodes for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch critical nodes");
        }
    }
    
    /**
     * Get delayed nodes
     * 
     * @param projectId Project identifier
     * @param minDelayDays Minimum delay in days (default: 0)
     * @param pageable Pagination
     * @param request HTTP request
     * @return Paginated delayed nodes
     */
    @GetMapping("/projects/{projectId}/nodes/delayed")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<SODashboardNodeSummaryDTO>>> getDelayedNodes(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "0") Integer minDelayDays,
            @PageableDefault(size = 20, sort = "nodeName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching delayed nodes for project: {} with min delay: {} days", projectId, minDelayDays);
        
        try {
            Page<SODashboardNodeSummaryDTO> nodes = 
                    soDashboardService.getDelayedNodes(projectId, minDelayDays, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Delayed nodes retrieved successfully", nodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching delayed nodes for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to fetch delayed nodes");
        }
    }
    
    // ===== INSIGHTS AND SUMMARY ENDPOINTS =====
    
    /**
     * Generate executive summary for the project
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria (optional)
     * @param request HTTP request
     * @return Executive summary text
     */
    @PostMapping("/projects/{projectId}/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> generateExecutiveSummary(
            @PathVariable String projectId,
            @RequestBody(required = false) SODashboardFilterRequest filters,
            HttpServletRequest request) {
        
        logger.info("Generating executive summary for project: {}", projectId);
        
        try {
            if (filters == null) {
                filters = soDashboardService.getDefaultFilters();
            }
            
            String summary = soDashboardService.generateExecutiveSummary(projectId, filters);
            
            return ResponseEntity.ok(
                responseBuilder.success("Executive summary generated successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating executive summary for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to generate executive summary");
        }
    }
    
    /**
     * Get dashboard insights (alerts, warnings, highlights)
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria (optional)
     * @param request HTTP request
     * @return Dashboard insights
     */
    @PostMapping("/projects/{projectId}/insights")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardResponseDTO.DashboardInsights>> getDashboardInsights(
            @PathVariable String projectId,
            @RequestBody(required = false) SODashboardFilterRequest filters,
            HttpServletRequest request) {
        
        logger.info("Generating insights for project: {}", projectId);
        
        try {
            if (filters == null) {
                filters = soDashboardService.getDefaultFilters();
            }
            
            SODashboardResponseDTO.DashboardInsights insights = 
                    soDashboardService.getDashboardInsights(projectId, filters);
            
            return ResponseEntity.ok(
                responseBuilder.success("Dashboard insights generated successfully", insights)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error generating insights for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to generate insights");
        }
    }
    
    // ===== EXPORT ENDPOINTS =====
    
    /**
     * Export dashboard to PDF
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria (optional)
     * @param request HTTP request
     * @return PDF file
     */
    @PostMapping("/projects/{projectId}/export/pdf")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> exportDashboardToPDF(
            @PathVariable String projectId,
            @RequestBody(required = false) SODashboardFilterRequest filters,
            HttpServletRequest request) {
        
        logger.info("Exporting dashboard to PDF for project: {}", projectId);
        
        try {
            if (filters == null) {
                filters = soDashboardService.getDefaultFilters();
            }
            
            byte[] pdfBytes = soDashboardService.exportDashboardToPDF(projectId, filters);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                    String.format("so-dashboard-%s.pdf", projectId));
            
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
            
        } catch (UnsupportedOperationException e) {
            logger.warn("PDF export not implemented: {}", e.getMessage());
            throw new ServerErrorException("PDF export is not yet implemented");
        } catch (Exception e) {
            logger.error("Error exporting dashboard to PDF for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to export dashboard to PDF");
        }
    }
    
    /**
     * Export dashboard to Excel
     * 
     * @param projectId Project identifier
     * @param filters Filter criteria (optional)
     * @param request HTTP request
     * @return Excel file
     */
    @PostMapping("/projects/{projectId}/export/excel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> exportDashboardToExcel(
            @PathVariable String projectId,
            @RequestBody(required = false) SODashboardFilterRequest filters,
            HttpServletRequest request) {
        
        logger.info("Exporting dashboard to Excel for project: {}", projectId);
        
        try {
            if (filters == null) {
                filters = soDashboardService.getDefaultFilters();
            }
            
            byte[] excelBytes = soDashboardService.exportDashboardToExcel(projectId, filters);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", 
                    String.format("so-dashboard-%s.xlsx", projectId));
            
            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
            
        } catch (UnsupportedOperationException e) {
            logger.warn("Excel export not implemented: {}", e.getMessage());
            throw new ServerErrorException("Excel export is not yet implemented");
        } catch (Exception e) {
            logger.error("Error exporting dashboard to Excel for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to export dashboard to Excel");
        }
    }
    
    // ===== UTILITY ENDPOINTS =====
    
    /**
     * Get default filter configuration
     * 
     * @param request HTTP request
     * @return Default filters
     */
    @GetMapping("/filters/default")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SODashboardFilterRequest>> getDefaultFilters(
            HttpServletRequest request) {
        
        logger.info("Fetching default filter configuration");
        
        try {
            SODashboardFilterRequest filters = soDashboardService.getDefaultFilters();
            
            return ResponseEntity.ok(
                responseBuilder.success("Default filters retrieved successfully", filters)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching default filters: ", e);
            throw new ServerErrorException("Failed to fetch default filters");
        }
    }
    
    /**
     * Validate filter request
     * 
     * @param filters Filter request to validate
     * @param request HTTP request
     * @return Validation result
     */
    @PostMapping("/filters/validate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Boolean>> validateFilterRequest(
            @RequestBody SODashboardFilterRequest filters,
            HttpServletRequest request) {
        
        logger.info("Validating filter request");
        
        try {
            boolean isValid = soDashboardService.validateFilterRequest(filters);
            
            return ResponseEntity.ok(
                responseBuilder.success("Filter validation completed", isValid)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error validating filters: ", e);
            throw new ServerErrorException("Failed to validate filters");
        }
    }
}
