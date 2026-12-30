package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.dashboard.*;
import com.heptanesia.gorealla.dto.node.NodeActivityTimelineDTO;
import com.heptanesia.gorealla.dto.node.NodeUpdateLogDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.SODashboardService;
import com.heptanesia.gorealla.service.NodeUpdateLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of Site Operations Dashboard Service
 * Provides comprehensive dashboard data for project management and monitoring
 */
@Service
@Transactional(readOnly = true)
public class SODashboardServiceImpl implements SODashboardService {
    
    private static final Logger logger = LoggerFactory.getLogger(SODashboardServiceImpl.class);
    
    // Repositories
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private NodeUpdateLogRepository nodeUpdateLogRepository;
    
    @SuppressWarnings("unused")
	@Autowired
    private UserRepository userRepository;
    
    @SuppressWarnings("unused")
    // Services
    @Autowired
    private NodeUpdateLogService nodeUpdateLogService;
    
    // Constants
    private static final int DEFAULT_LIMIT = 10;
    private static final double CRITICAL_BUDGET_VARIANCE = 20.0;
    private static final double HIGH_RISK_THRESHOLD = 70.0;
    private static final double MEDIUM_RISK_THRESHOLD = 40.0;
    
    /**
     * Get current user ID from security context
     */
    @SuppressWarnings("unused")
	private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    // ===== MAIN DASHBOARD METHODS =====
    
    @Override
    public SODashboardResponseDTO getProjectDashboard(String projectId, SODashboardFilterRequest filters, Pageable pageable) {
        logger.info("Generating dashboard for project: {} with filters", projectId);
        
        try {
            // Validate project exists
            TreeNodes project = projectNodesRepository.findById(projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + projectId, ""));
            
            // Apply default filters if null
            if (filters == null) {
                filters = getDefaultFilters();
            }
            
            // Validate filters
            if (!validateFilterRequest(filters)) {
                throw new ValidationException("Invalid filter request");
            }
            
            // Apply date range preset if specified
            if (filters.getDateRangePreset() != null && !filters.getDateRangePreset().isEmpty()) {
                SODashboardFilterRequest presetFilters = applyDateRangePreset(filters.getDateRangePreset());
                if (filters.getStartDate() == null) {
                    filters.setStartDate(presetFilters.getStartDate());
                }
                if (filters.getEndDate() == null) {
                    filters.setEndDate(presetFilters.getEndDate());
                }
            }
            
            // Build response
            SODashboardResponseDTO response = new SODashboardResponseDTO();
            response.setProjectId(projectId);
            response.setProjectName(project.getNodeName());
            response.setGeneratedAt(LocalDateTime.now());
            response.setDataAsOf(LocalDateTime.now());
            response.setAppliedFilters(filters);
            
            // Get all dashboard sections
            response.setKpiSummary(getKPISummary(projectId, filters.getStartDate(), filters.getEndDate()));
            response.setProgressDistribution(getProgressDistribution(projectId, filters));
            response.setBudgetAnalysis(getBudgetAnalysis(projectId, filters));
            response.setRiskAssessment(getRiskAssessment(projectId, filters));
            
            // Get activity timeline (last 50 updates)
            Pageable timelinePageable = PageRequest.of(0, 50);
            response.setRecentActivityTimeline(getRecentActivityTimeline(projectId, filters, timelinePageable));
            
            // Get detailed node report
            response.setDetailedNodeReport(getDetailedNodeReport(projectId, filters, pageable));
            
            // Generate insights and summary
            response.setInsights(getDashboardInsights(projectId, filters));
            response.setExecutiveSummary(generateExecutiveSummary(projectId, filters));
            
            logger.info("Dashboard generated successfully for project: {}", projectId);
            return response;
            
        } catch (ResourceNotFoundException e) {
            logger.error("Project not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error generating dashboard for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to generate dashboard");
        }
    }
    
    @Override
    public SODashboardResponseDTO getProjectDashboardDefault(String projectId, Pageable pageable) {
        logger.info("Generating dashboard with default filters for project: {}", projectId);
        SODashboardFilterRequest defaultFilters = getDefaultFilters();
        return getProjectDashboard(projectId, defaultFilters, pageable);
    }
    
    // ===== KPI SUMMARY METHODS =====
    
    @Override
    public SODashboardKPIDTO getKPISummary(String projectId, LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Calculating KPI summary for project: {}", projectId);
        
        try {
            SODashboardKPIDTO kpi = new SODashboardKPIDTO();
            
            // Get all nodes in the project hierarchy
            List<TreeNodes> allNodes = projectNodesRepository.findByProjectIdRecursive(projectId);
            
            // Progress Metrics
            kpi.setTotalNodes(allNodes.size());
            
            Map<String, Long> statusCounts = allNodes.stream()
                    .collect(Collectors.groupingBy(
                            node -> node.getStatus() != null ? node.getStatus() : "Not Started",
                            Collectors.counting()
                    ));
            
            kpi.setCompletedNodes(statusCounts.getOrDefault("Completed", 0L).intValue());
            kpi.setInProgressNodes(statusCounts.getOrDefault("In Progress", 0L).intValue());
            kpi.setNotStartedNodes(statusCounts.getOrDefault("Not Started", 0L).intValue());
            kpi.setOnHoldNodes(statusCounts.getOrDefault("On Hold", 0L).intValue());
            
            // Calculate overall progress percentage
            BigDecimal totalProgress = allNodes.stream()
                    .map(node -> node.getCompletionPercentage() != null ? node.getCompletionPercentage() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            if (!allNodes.isEmpty()) {
                kpi.setOverallProgressPercentage(
                        totalProgress.divide(BigDecimal.valueOf(allNodes.size()), 2, RoundingMode.HALF_UP)
                );
            } else {
                kpi.setOverallProgressPercentage(BigDecimal.ZERO);
            }
            
            // Calculate progress trend (compare with previous period)
            kpi.setProgressTrend(calculateProgressTrend(projectId, startDate, endDate));
            
            // Budget Metrics
            BigDecimal totalBudget = allNodes.stream()
                    .map(node -> node.getBudgetAmount() != null ? node.getBudgetAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalActualCost = allNodes.stream()
                    .map(node -> node.getActualCost() != null ? node.getActualCost() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            kpi.setTotalBudget(totalBudget);
            kpi.setTotalActualCost(totalActualCost);
            kpi.setBudgetRemaining(totalBudget.subtract(totalActualCost));
            
            if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal utilizationPercentage = totalActualCost
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalBudget, 2, RoundingMode.HALF_UP);
                kpi.setBudgetUtilizationPercentage(utilizationPercentage);
                
                BigDecimal variance = totalActualCost.subtract(totalBudget);
                BigDecimal variancePercentage = variance
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalBudget, 2, RoundingMode.HALF_UP);
                kpi.setBudgetVariancePercentage(variancePercentage);
            }
            
            // Count over/under budget nodes
            long overBudgetCount = allNodes.stream()
                    .filter(node -> {
                        if (node.getBudgetAmount() == null || node.getActualCost() == null) return false;
                        return node.getActualCost().compareTo(node.getBudgetAmount()) > 0;
                    })
                    .count();
            
            long underBudgetCount = allNodes.stream()
                    .filter(node -> {
                        if (node.getBudgetAmount() == null || node.getActualCost() == null) return false;
                        return node.getActualCost().compareTo(node.getBudgetAmount()) < 0;
                    })
                    .count();
            
            kpi.setOverBudgetNodes((int) overBudgetCount);
            kpi.setUnderBudgetNodes((int) underBudgetCount);
            
            // Timeline Metrics
            calculateTimelineMetrics(kpi, allNodes);
            
            // Quality & Issues Metrics (placeholder - will be updated when task system is integrated)
            kpi.setTotalActiveIssues(0);
            kpi.setCriticalIssues(0);
            kpi.setHighPriorityIssues(0);
            kpi.setMediumPriorityIssues(0);
            kpi.setLowPriorityIssues(0);
            kpi.setIssueResolutionRate(BigDecimal.ZERO);
            
            // Activity Metrics
            if (startDate != null && endDate != null) {
                calculateActivityMetrics(kpi, projectId, startDate, endDate);
            }
            
            // Risk Assessment
            calculateRiskMetrics(kpi, allNodes);
            
            // Resource Utilization (placeholder - will be updated when assignment system is integrated)
            kpi.setTotalAssignedUsers(0);
            kpi.setTotalAssignedStakeholders(0);
            kpi.setResourceUtilizationPercentage(BigDecimal.ZERO);
            
            logger.info("KPI summary calculated for project: {}", projectId);
            return kpi;
            
        } catch (Exception e) {
            logger.error("Error calculating KPI summary for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to calculate KPI summary");
        }
    }
    
    @Override
    public SODashboardKPIDTO getKPISummaryByPreset(String projectId, String dateRangePreset) {
        SODashboardFilterRequest filters = applyDateRangePreset(dateRangePreset);
        return getKPISummary(projectId, filters.getStartDate(), filters.getEndDate());
    }
    
    // ===== HELPER METHODS FOR KPI CALCULATION =====
    
    private BigDecimal calculateProgressTrend(String projectId, LocalDateTime startDate, LocalDateTime endDate) {
        // Calculate progress change compared to previous period
        // For now, return 0 - will implement proper trend calculation
        return BigDecimal.ZERO;
    }
    
    private void calculateTimelineMetrics(SODashboardKPIDTO kpi, List<TreeNodes> nodes) {
        LocalDateTime now = LocalDateTime.now();
        
        int delayedNodes = 0;
        int criticalDelayedNodes = 0;
        int totalDelayDays = 0;
        int nodesOnTrack = 0;
        int nodesBehindSchedule = 0;
        int nodesAheadOfSchedule = 0;
        
        for (TreeNodes node : nodes) {
            if (node.getEndDate() != null) {
                LocalDate endDate = node.getEndDate();
                long daysDiff = ChronoUnit.DAYS.between(endDate, now);
                
                if (!"Completed".equals(node.getStatus())) {
                    if (daysDiff > 0) {
                        delayedNodes++;
                        totalDelayDays += daysDiff;
                        nodesBehindSchedule++;
                        
                        // Critical if more than 30 days delayed
                        if (daysDiff > 30) {
                            criticalDelayedNodes++;
                        }
                    } else if (daysDiff >= -7) {
                        // Within 7 days of deadline
                        nodesOnTrack++;
                    } else {
                        nodesAheadOfSchedule++;
                    }
                }
            }
        }
        
        kpi.setTotalDelayedNodes(delayedNodes);
        kpi.setCriticalDelayedNodes(criticalDelayedNodes);
        kpi.setAverageDelayDays(delayedNodes > 0 ? totalDelayDays / delayedNodes : 0);
        kpi.setNodesOnTrack(nodesOnTrack);
        kpi.setNodesBehindSchedule(nodesBehindSchedule);
        kpi.setNodesAheadOfSchedule(nodesAheadOfSchedule);
        
        // Determine overall timeline status
        if (criticalDelayedNodes > 0) {
            kpi.setTimelineStatus("Delayed");
        } else if (delayedNodes > nodes.size() * 0.1) {
            kpi.setTimelineStatus("At Risk");
        } else {
            kpi.setTimelineStatus("On Track");
        }
    }
    
    private void calculateActivityMetrics(SODashboardKPIDTO kpi, String projectId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            LocalDateTime now = LocalDateTime.now();
            
            // Today's updates
            int todayUpdates = nodeUpdateLogRepository.countByProjectIdAndDateRange(
                    projectId, now.truncatedTo(ChronoUnit.DAYS), now
            );
            kpi.setTotalUpdatesToday(todayUpdates);
            
            // This week's updates
            LocalDateTime weekStart = now.minusDays(7);
            int weekUpdates = nodeUpdateLogRepository.countByProjectIdAndDateRange(
                    projectId, weekStart, now
            );
            kpi.setTotalUpdatesThisWeek(weekUpdates);
            
            // This month's updates
            LocalDateTime monthStart = now.minusDays(30);
            int monthUpdates = nodeUpdateLogRepository.countByProjectIdAndDateRange(
                    projectId, monthStart, now
            );
            kpi.setTotalUpdatesThisMonth(monthUpdates);
            
            // Active users
            int activeUsers = nodeUpdateLogRepository.countDistinctUsersByProjectAndDateRange(
                    projectId, startDate, endDate
            );
            kpi.setActiveUsers(activeUsers);
            
        } catch (Exception e) {
            logger.warn("Error calculating activity metrics: {}", e.getMessage());
            kpi.setTotalUpdatesToday(0);
            kpi.setTotalUpdatesThisWeek(0);
            kpi.setTotalUpdatesThisMonth(0);
            kpi.setActiveUsers(0);
        }
    }
    
    private void calculateRiskMetrics(SODashboardKPIDTO kpi, List<TreeNodes> nodes) {
        int highRisk = 0;
        int mediumRisk = 0;
        int lowRisk = 0;
        
        for (TreeNodes node : nodes) {
            String riskLevel = calculateNodeRiskLevelInternal(node);
            
            switch (riskLevel) {
                case "Critical":
                case "High":
                    highRisk++;
                    break;
                case "Medium":
                    mediumRisk++;
                    break;
                case "Low":
                default:
                    lowRisk++;
                    break;
            }
        }
        
        kpi.setHighRiskNodes(highRisk);
        kpi.setMediumRiskNodes(mediumRisk);
        kpi.setLowRiskNodes(lowRisk);
        
        // Determine overall risk level
        double highRiskPercentage = nodes.isEmpty() ? 0 : (highRisk * 100.0 / nodes.size());
        
        if (highRiskPercentage > 25) {
            kpi.setOverallRiskLevel("Critical");
        } else if (highRiskPercentage > 10) {
            kpi.setOverallRiskLevel("High");
        } else if (highRiskPercentage > 5) {
            kpi.setOverallRiskLevel("Medium");
        } else {
            kpi.setOverallRiskLevel("Low");
        }
    }
        
    @Override
    public SODashboardProgressDistributionDTO getProgressDistribution(String projectId, SODashboardFilterRequest filters) {
        logger.info("Calculating progress distribution for project: {}", projectId);
        
        try {
            SODashboardProgressDistributionDTO distribution = new SODashboardProgressDistributionDTO();
            
            // Get all nodes in the project
            List<TreeNodes> allNodes = projectNodesRepository.findByProjectIdRecursive(projectId);
            
            // Apply filters if provided
            List<TreeNodes> filteredNodes = applyNodeFilters(allNodes, filters);
            
            // Status Distribution
            Map<String, Integer> statusDist = filteredNodes.stream()
                    .collect(Collectors.groupingBy(
                            node -> node.getStatus() != null ? node.getStatus() : "Not Started",
                            Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                    ));
            distribution.setStatusDistribution(statusDist);
            
            // Status Progress Percentage (average progress per status)
            Map<String, BigDecimal> statusProgress = filteredNodes.stream()
                    .collect(Collectors.groupingBy(
                            node -> node.getStatus() != null ? node.getStatus() : "Not Started",
                            Collectors.collectingAndThen(
                                    Collectors.averagingDouble(node -> 
                                            node.getCompletionPercentage() != null ? 
                                            node.getCompletionPercentage().doubleValue() : 0.0),
                                    avg -> BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP)
                            )
                    ));
            distribution.setStatusProgressPercentage(statusProgress);
            
            // Hierarchy Level Progress
            List<SODashboardProgressDistributionDTO.HierarchyLevelProgress> hierarchyProgress = new ArrayList<>();
            Map<Integer, List<TreeNodes>> nodesByLevel = filteredNodes.stream()
                    .collect(Collectors.groupingBy(node -> node.getTreeLevel() != null ? node.getTreeLevel() : 0));
            
            for (Map.Entry<Integer, List<TreeNodes>> entry : nodesByLevel.entrySet()) {
                SODashboardProgressDistributionDTO.HierarchyLevelProgress levelProgress = 
                        new SODashboardProgressDistributionDTO.HierarchyLevelProgress();
                
                levelProgress.setLevel(entry.getKey());
                levelProgress.setLevelName("L" + entry.getKey());
                levelProgress.setTotalNodes(entry.getValue().size());
                
                Map<String, Long> levelStatusCounts = entry.getValue().stream()
                        .collect(Collectors.groupingBy(
                                node -> node.getStatus() != null ? node.getStatus() : "Not Started",
                                Collectors.counting()
                        ));
                
                levelProgress.setCompletedNodes(levelStatusCounts.getOrDefault("Completed", 0L).intValue());
                levelProgress.setInProgressNodes(levelStatusCounts.getOrDefault("In Progress", 0L).intValue());
                levelProgress.setNotStartedNodes(levelStatusCounts.getOrDefault("Not Started", 0L).intValue());
                levelProgress.setOnHoldNodes(levelStatusCounts.getOrDefault("On Hold", 0L).intValue());
                
                double avgProgress = entry.getValue().stream()
                        .mapToDouble(node -> node.getCompletionPercentage() != null ? 
                                node.getCompletionPercentage().doubleValue() : 0.0)
                        .average()
                        .orElse(0.0);
                levelProgress.setAverageProgress(BigDecimal.valueOf(avgProgress).setScale(2, RoundingMode.HALF_UP));
                
                hierarchyProgress.add(levelProgress);
            }
            distribution.setHierarchyLevelProgress(hierarchyProgress);
            
            // Node Type Distribution
            Map<Object, Integer> nodeTypeDist = filteredNodes.stream()
                    .collect(Collectors.groupingBy(
                            node -> node.getNodeType() != null ? node.getNodeType().getTypeName() : "Unknown",
                            Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                    ));
            distribution.setNodeTypeDistribution(nodeTypeDist);
            
            // Progress Ranges
            SODashboardProgressDistributionDTO.ProgressRangeBreakdown ranges = 
                    new SODashboardProgressDistributionDTO.ProgressRangeBreakdown();
            
            ranges.setRange0to25((int) filteredNodes.stream()
                    .filter(node -> {
                        BigDecimal progress = node.getCompletionPercentage() != null ? node.getCompletionPercentage() : BigDecimal.ZERO;
                        return progress.compareTo(BigDecimal.valueOf(25)) <= 0;
                    }).count());
            
            ranges.setRange26to50((int) filteredNodes.stream()
                    .filter(node -> {
                        BigDecimal progress = node.getCompletionPercentage() != null ? node.getCompletionPercentage() : BigDecimal.ZERO;
                        return progress.compareTo(BigDecimal.valueOf(26)) >= 0 && 
                               progress.compareTo(BigDecimal.valueOf(50)) <= 0;
                    }).count());
            
            ranges.setRange51to75((int) filteredNodes.stream()
                    .filter(node -> {
                        BigDecimal progress = node.getCompletionPercentage() != null ? node.getCompletionPercentage() : BigDecimal.ZERO;
                        return progress.compareTo(BigDecimal.valueOf(51)) >= 0 && 
                               progress.compareTo(BigDecimal.valueOf(75)) <= 0;
                    }).count());
            
            ranges.setRange76to99((int) filteredNodes.stream()
                    .filter(node -> {
                        BigDecimal progress = node.getCompletionPercentage() != null ? node.getCompletionPercentage() : BigDecimal.ZERO;
                        return progress.compareTo(BigDecimal.valueOf(76)) >= 0 && 
                               progress.compareTo(BigDecimal.valueOf(100)) < 0;
                    }).count());
            
            ranges.setRange100((int) filteredNodes.stream()
                    .filter(node -> {
                        BigDecimal progress = node.getCompletionPercentage() != null ? node.getCompletionPercentage() : BigDecimal.ZERO;
                        return progress.compareTo(BigDecimal.valueOf(100)) == 0;
                    }).count());
            
            distribution.setProgressRanges(ranges);
            
            // Progress Trend Over Time (placeholder - will implement with historical data)
            distribution.setProgressTrendOverTime(new ArrayList<>());
            
            logger.info("Progress distribution calculated for project: {}", projectId);
            return distribution;
            
        } catch (Exception e) {
            logger.error("Error calculating progress distribution for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to calculate progress distribution");
        }
    }
    
    @Override
    public SODashboardProgressDistributionDTO getProgressTrend(String projectId, LocalDateTime startDate, LocalDateTime endDate) {
        // Get base distribution
        SODashboardFilterRequest filters = new SODashboardFilterRequest();
        filters.setStartDate(startDate);
        filters.setEndDate(endDate);
        return getProgressDistribution(projectId, filters);
    }
    
    // ===== BUDGET ANALYSIS METHODS =====
    
    @Override
    public SODashboardBudgetAnalysisDTO getBudgetAnalysis(String projectId, SODashboardFilterRequest filters) {
        logger.info("Calculating budget analysis for project: {}", projectId);
        
        try {
            SODashboardBudgetAnalysisDTO budgetAnalysis = new SODashboardBudgetAnalysisDTO();
            
            // Get all nodes in the project
            List<TreeNodes> allNodes = projectNodesRepository.findByProjectIdRecursive(projectId);
            
            // Apply filters if provided
            List<TreeNodes> filteredNodes = applyNodeFilters(allNodes, filters);
            
            // Overall budget summary
            BigDecimal totalBudget = filteredNodes.stream()
                    .map(node -> node.getBudgetAmount() != null ? node.getBudgetAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalActualCost = filteredNodes.stream()
                    .map(node -> node.getActualCost() != null ? node.getActualCost() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalVariance = totalActualCost.subtract(totalBudget);
            
            budgetAnalysis.setTotalBudget(totalBudget);
            budgetAnalysis.setTotalActualCost(totalActualCost);
            budgetAnalysis.setTotalVariance(totalVariance);
            budgetAnalysis.setRemainingBudget(totalBudget.subtract(totalActualCost));
            
            if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal variancePercentage = totalVariance
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalBudget, 2, RoundingMode.HALF_UP);
                budgetAnalysis.setVariancePercentage(variancePercentage);
                
                // Determine budget status
                if (variancePercentage.abs().compareTo(BigDecimal.valueOf(5)) <= 0) {
                    budgetAnalysis.setBudgetStatus("On Budget");
                } else if (variancePercentage.compareTo(BigDecimal.ZERO) > 0) {
                    budgetAnalysis.setBudgetStatus("Over Budget");
                } else {
                    budgetAnalysis.setBudgetStatus("Under Budget");
                }
            } else {
                budgetAnalysis.setVariancePercentage(BigDecimal.ZERO);
                budgetAnalysis.setBudgetStatus("On Budget");
            }
            
            // Budget by hierarchy level
            List<SODashboardBudgetAnalysisDTO.HierarchyBudgetBreakdown> hierarchyBudget = new ArrayList<>();
            Map<Integer, List<TreeNodes>> nodesByLevel = filteredNodes.stream()
                    .collect(Collectors.groupingBy(node -> node.getTreeLevel() != null ? node.getTreeLevel() : 0));
            
            for (Map.Entry<Integer, List<TreeNodes>> entry : nodesByLevel.entrySet()) {
                SODashboardBudgetAnalysisDTO.HierarchyBudgetBreakdown breakdown = 
                        new SODashboardBudgetAnalysisDTO.HierarchyBudgetBreakdown();
                
                breakdown.setLevel(entry.getKey());
                breakdown.setLevelName("L" + entry.getKey());
                breakdown.setNodeCount(entry.getValue().size());
                
                BigDecimal levelBudget = entry.getValue().stream()
                        .map(node -> node.getBudgetAmount() != null ? node.getBudgetAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                BigDecimal levelActual = entry.getValue().stream()
                        .map(node -> node.getActualCost() != null ? node.getActualCost() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                BigDecimal levelVariance = levelActual.subtract(levelBudget);
                
                breakdown.setBudgeted(levelBudget);
                breakdown.setActual(levelActual);
                breakdown.setVariance(levelVariance);
                
                if (levelBudget.compareTo(BigDecimal.ZERO) > 0) {
                    breakdown.setVariancePercentage(
                            levelVariance.multiply(BigDecimal.valueOf(100))
                                    .divide(levelBudget, 2, RoundingMode.HALF_UP)
                    );
                } else {
                    breakdown.setVariancePercentage(BigDecimal.ZERO);
                }
                
                hierarchyBudget.add(breakdown);
            }
            budgetAnalysis.setHierarchyBudgetBreakdown(hierarchyBudget);
            
            // Budget by node type
            List<SODashboardBudgetAnalysisDTO.NodeTypeBudgetBreakdown> nodeTypeBudget = new ArrayList<>();
            Map<String, List<TreeNodes>> nodesByType = filteredNodes.stream()
                    .collect(Collectors.groupingBy(node -> 
                            node.getNodeType() != null ? node.getNodeType().getTypeName() : "Unknown"));
            
            for (Map.Entry<String, List<TreeNodes>> entry : nodesByType.entrySet()) {
                SODashboardBudgetAnalysisDTO.NodeTypeBudgetBreakdown breakdown = 
                        new SODashboardBudgetAnalysisDTO.NodeTypeBudgetBreakdown();
                
                breakdown.setNodeType(entry.getKey());
                breakdown.setNodeCount(entry.getValue().size());
                
                BigDecimal typeBudget = entry.getValue().stream()
                        .map(node -> node.getBudgetAmount() != null ? node.getBudgetAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                BigDecimal typeActual = entry.getValue().stream()
                        .map(node -> node.getActualCost() != null ? node.getActualCost() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                BigDecimal typeVariance = typeActual.subtract(typeBudget);
                
                breakdown.setBudgeted(typeBudget);
                breakdown.setActual(typeActual);
                breakdown.setVariance(typeVariance);
                
                if (typeBudget.compareTo(BigDecimal.ZERO) > 0) {
                    breakdown.setVariancePercentage(
                            typeVariance.multiply(BigDecimal.valueOf(100))
                                    .divide(typeBudget, 2, RoundingMode.HALF_UP)
                    );
                } else {
                    breakdown.setVariancePercentage(BigDecimal.ZERO);
                }
                
                nodeTypeBudget.add(breakdown);
            }
            budgetAnalysis.setNodeTypeBudgetBreakdown(nodeTypeBudget);
            
            // Over/Under budget nodes
            budgetAnalysis.setOverBudgetNodes(getOverBudgetNodesList(filteredNodes, 0.0));
            budgetAnalysis.setUnderBudgetNodes(getUnderBudgetNodesList(filteredNodes));
            budgetAnalysis.setCriticalOverBudgetNodes(getOverBudgetNodesList(filteredNodes, CRITICAL_BUDGET_VARIANCE));
            
            // Budget by status
            SODashboardBudgetAnalysisDTO.BudgetByStatus budgetByStatus = 
                    new SODashboardBudgetAnalysisDTO.BudgetByStatus();
            
            budgetByStatus.setCompleted(calculateBudgetByStatus(filteredNodes, "Completed"));
            budgetByStatus.setInProgress(calculateBudgetByStatus(filteredNodes, "In Progress"));
            budgetByStatus.setNotStarted(calculateBudgetByStatus(filteredNodes, "Not Started"));
            budgetByStatus.setOnHold(calculateBudgetByStatus(filteredNodes, "On Hold"));
            
            budgetAnalysis.setBudgetByStatus(budgetByStatus);
            
            // Spending trend (placeholder)
            budgetAnalysis.setSpendingTrend(new ArrayList<>());
            
            // Forecast (placeholder)
            budgetAnalysis.setForecast(new SODashboardBudgetAnalysisDTO.BudgetForecast());
            
            logger.info("Budget analysis calculated for project: {}", projectId);
            return budgetAnalysis;
            
        } catch (Exception e) {
            logger.error("Error calculating budget analysis for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to calculate budget analysis");
        }
    }
    
    @Override
    public SODashboardBudgetAnalysisDTO getSpendingTrend(String projectId, LocalDateTime startDate, LocalDateTime endDate) {
        SODashboardFilterRequest filters = new SODashboardFilterRequest();
        filters.setStartDate(startDate);
        filters.setEndDate(endDate);
        return getBudgetAnalysis(projectId, filters);
    }
    
    @Override
    public List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode> getOverBudgetNodes(String projectId, Double minVariancePercentage, int limit) {
        List<TreeNodes> allNodes = projectNodesRepository.findByProjectIdRecursive(projectId);
        List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode> overBudgetNodes = getOverBudgetNodesList(allNodes, minVariancePercentage);
        return overBudgetNodes.stream().limit(limit).collect(Collectors.toList());
    }
    
    @Override
    public List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode> getCriticalOverBudgetNodes(String projectId) {
        return getOverBudgetNodes(projectId, CRITICAL_BUDGET_VARIANCE, DEFAULT_LIMIT);
    }
    
    // Helper methods for budget analysis
    private List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode> getOverBudgetNodesList(List<TreeNodes> nodes, Double minVariancePercentage) {
        return nodes.stream()
                .filter(node -> {
                    if (node.getBudgetAmount() == null || node.getActualCost() == null) return false;
                    if (node.getBudgetAmount().compareTo(BigDecimal.ZERO) == 0) return false;
                    
                    BigDecimal variance = node.getActualCost().subtract(node.getBudgetAmount());
                    BigDecimal variancePercentage = variance
                            .multiply(BigDecimal.valueOf(100))
                            .divide(node.getBudgetAmount(), 2, RoundingMode.HALF_UP);
                    
                    return variancePercentage.compareTo(BigDecimal.valueOf(minVariancePercentage)) > 0;
                })
                .map(this::convertToBudgetVarianceNode)
                .sorted((n1, n2) -> n2.getVariancePercentage().compareTo(n1.getVariancePercentage()))
                .collect(Collectors.toList());
    }
    
    private List<SODashboardBudgetAnalysisDTO.BudgetVarianceNode> getUnderBudgetNodesList(List<TreeNodes> nodes) {
        return nodes.stream()
                .filter(node -> {
                    if (node.getBudgetAmount() == null || node.getActualCost() == null) return false;
                    return node.getActualCost().compareTo(node.getBudgetAmount()) < 0;
                })
                .map(this::convertToBudgetVarianceNode)
                .sorted((n1, n2) -> n1.getVariancePercentage().compareTo(n2.getVariancePercentage()))
                .collect(Collectors.toList());
    }
    
    private SODashboardBudgetAnalysisDTO.BudgetVarianceNode convertToBudgetVarianceNode(TreeNodes node) {
        SODashboardBudgetAnalysisDTO.BudgetVarianceNode varianceNode = 
                new SODashboardBudgetAnalysisDTO.BudgetVarianceNode();
        
        varianceNode.setNodeId(node.getRecCode());
        varianceNode.setNodeName(node.getNodeName());
        varianceNode.setNodePath(buildNodePath(node));
        varianceNode.setBudgeted(node.getBudgetAmount());
        varianceNode.setActual(node.getActualCost());
        varianceNode.setStatus(node.getStatus());
        varianceNode.setProgress(node.getCompletionPercentage());
        
        if (node.getBudgetAmount() != null && node.getActualCost() != null && 
            node.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal variance = node.getActualCost().subtract(node.getBudgetAmount());
            varianceNode.setVariance(variance);
            varianceNode.setVariancePercentage(
                    variance.multiply(BigDecimal.valueOf(100))
                            .divide(node.getBudgetAmount(), 2, RoundingMode.HALF_UP)
            );
        }
        
        return varianceNode;
    }
    
    private BigDecimal calculateBudgetByStatus(List<TreeNodes> nodes, String status) {
        return nodes.stream()
                .filter(node -> status.equals(node.getStatus()))
                .map(node -> node.getActualCost() != null ? node.getActualCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // ===== RISK ASSESSMENT METHODS =====
    
    @Override
    public SODashboardRiskAssessmentDTO getRiskAssessment(String projectId, SODashboardFilterRequest filters) {
        logger.info("Calculating risk assessment for project: {}", projectId);
        
        try {
            SODashboardRiskAssessmentDTO riskAssessment = new SODashboardRiskAssessmentDTO();
            
            // Get all nodes in the project
            List<TreeNodes> allNodes = projectNodesRepository.findByProjectIdRecursive(projectId);
            
            // Apply filters if provided
            List<TreeNodes> filteredNodes = applyNodeFilters(allNodes, filters);
            
            // Calculate risk for each node
            Map<String, Integer> riskDistribution = new HashMap<>();
            riskDistribution.put("Critical", 0);
            riskDistribution.put("High", 0);
            riskDistribution.put("Medium", 0);
            riskDistribution.put("Low", 0);
            riskDistribution.put("None", 0);
            
            List<SODashboardRiskAssessmentDTO.RiskNode> allRiskNodes = new ArrayList<>();
            
            for (TreeNodes node : filteredNodes) {
                String riskLevel = calculateNodeRiskLevelInternal(node);
                riskDistribution.merge(riskLevel, 1, Integer::sum);
                
                if ("Critical".equals(riskLevel) || "High".equals(riskLevel)) {
                    SODashboardRiskAssessmentDTO.RiskNode riskNode = convertToRiskNode(node, riskLevel);
                    allRiskNodes.add(riskNode);
                }
            }
            
            // Risk Distribution
            SODashboardRiskAssessmentDTO.RiskDistribution distribution = 
                    new SODashboardRiskAssessmentDTO.RiskDistribution();
            distribution.setCriticalRiskNodes(riskDistribution.get("Critical"));
            distribution.setHighRiskNodes(riskDistribution.get("High"));
            distribution.setMediumRiskNodes(riskDistribution.get("Medium"));
            distribution.setLowRiskNodes(riskDistribution.get("Low"));
            distribution.setNoRiskNodes(riskDistribution.get("None"));
            
            riskAssessment.setRiskDistribution(distribution);
            
            // Overall risk level and score
            double totalRiskScore = calculateOverallRiskScore(riskDistribution, filteredNodes.size());
            riskAssessment.setOverallRiskScore(BigDecimal.valueOf(totalRiskScore).setScale(2, RoundingMode.HALF_UP));
            
            if (totalRiskScore >= HIGH_RISK_THRESHOLD) {
                riskAssessment.setOverallRiskLevel("Critical");
            } else if (totalRiskScore >= MEDIUM_RISK_THRESHOLD) {
                riskAssessment.setOverallRiskLevel("High");
            } else if (totalRiskScore >= 20.0) {
                riskAssessment.setOverallRiskLevel("Medium");
            } else {
                riskAssessment.setOverallRiskLevel("Low");
            }
            
            // Risk by category
            riskAssessment.setScheduleRisk(calculateScheduleRisk(filteredNodes));
            riskAssessment.setBudgetRisk(calculateBudgetRisk(filteredNodes));
            riskAssessment.setQualityRisk(calculateQualityRisk(filteredNodes));
            riskAssessment.setResourceRisk(calculateResourceRisk(filteredNodes));
            
            // Top risk nodes
            allRiskNodes.sort((n1, n2) -> n2.getRiskScore().compareTo(n1.getRiskScore()));
            
            riskAssessment.setCriticalRiskNodes(
                    allRiskNodes.stream()
                            .filter(node -> "Critical".equals(node.getRiskLevel()))
                            .limit(DEFAULT_LIMIT)
                            .collect(Collectors.toList())
            );
            
            riskAssessment.setHighRiskNodes(
                    allRiskNodes.stream()
                            .filter(node -> "High".equals(node.getRiskLevel()))
                            .limit(DEFAULT_LIMIT)
                            .collect(Collectors.toList())
            );
            
            // Risk trend (placeholder)
            riskAssessment.setRiskTrendOverTime(new ArrayList<>());
            
            // Recommendations
            riskAssessment.setRecommendations(generateRiskRecommendations(riskAssessment));
            
            logger.info("Risk assessment calculated for project: {}", projectId);
            return riskAssessment;
            
        } catch (Exception e) {
            logger.error("Error calculating risk assessment for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to calculate risk assessment");
        }
    }
    
    @Override
    public String calculateNodeRiskLevel(String nodeId) {
        TreeNodes node = projectNodesRepository.findById(nodeId)
                .orElseThrow(() -> new ResourceNotFoundException("Node not found with ID: " + nodeId, ""));
        return calculateNodeRiskLevelInternal(node);
    }
    
    private String calculateNodeRiskLevelInternal(TreeNodes node) {
        double riskScore = 0.0;
        
        // Schedule risk (40% weight)
        if (node.getEndDate() != null && !"Completed".equals(node.getStatus())) {
            long daysUntilDeadline = ChronoUnit.DAYS.between(LocalDate.now(), node.getEndDate());
            if (daysUntilDeadline < 0) {
                riskScore += 40.0; // Overdue
            } else if (daysUntilDeadline <= 7) {
                riskScore += 30.0; // Due within a week
            } else if (daysUntilDeadline <= 14) {
                riskScore += 20.0; // Due within two weeks
            }
        }
        
        // Budget risk (30% weight)
        if (node.getBudgetAmount() != null && node.getActualCost() != null && 
            node.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal variancePercentage = node.getActualCost()
                    .subtract(node.getBudgetAmount())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(node.getBudgetAmount(), 2, RoundingMode.HALF_UP);
            
            if (variancePercentage.compareTo(BigDecimal.valueOf(20)) > 0) {
                riskScore += 30.0;
            } else if (variancePercentage.compareTo(BigDecimal.valueOf(10)) > 0) {
                riskScore += 20.0;
            } else if (variancePercentage.compareTo(BigDecimal.valueOf(5)) > 0) {
                riskScore += 10.0;
            }
        }
        
        // Priority risk (20% weight)
        if ("Urgent".equals(node.getPriority()) || "High".equals(node.getPriority())) {
            riskScore += 20.0;
        } else if ("Medium".equals(node.getPriority())) {
            riskScore += 10.0;
        }
        
        // Progress risk (10% weight) - low progress near deadline
        if (node.getCompletionPercentage() != null && node.getEndDate() != null) {
            long daysUntilDeadline = ChronoUnit.DAYS.between(LocalDate.now(), node.getEndDate());
            if (daysUntilDeadline > 0 && daysUntilDeadline <= 30) {
                double expectedProgress = 100.0 - (daysUntilDeadline / 30.0 * 100.0);
                if (node.getCompletionPercentage().doubleValue() < expectedProgress) {
                    riskScore += 10.0;
                }
            }
        }
        
        // Determine risk level
        if (riskScore >= HIGH_RISK_THRESHOLD) {
            return "Critical";
        } else if (riskScore >= MEDIUM_RISK_THRESHOLD) {
            return "High";
        } else if (riskScore >= 20.0) {
            return "Medium";
        } else if (riskScore > 0) {
            return "Low";
        } else {
            return "None";
        }
    }
    
    @Override
    public List<SODashboardRiskAssessmentDTO.RiskNode> getHighRiskNodes(String projectId, int limit) {
        List<TreeNodes> allNodes = projectNodesRepository.findByProjectIdRecursive(projectId);
        
        return allNodes.stream()
                .map(node -> {
                    String riskLevel = calculateNodeRiskLevelInternal(node);
                    if ("High".equals(riskLevel) || "Critical".equals(riskLevel)) {
                        return convertToRiskNode(node, riskLevel);
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .sorted((n1, n2) -> n2.getRiskScore().compareTo(n1.getRiskScore()))
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<SODashboardRiskAssessmentDTO.RiskNode> getCriticalRiskNodes(String projectId) {
        List<TreeNodes> allNodes = projectNodesRepository.findByProjectIdRecursive(projectId);
        
        return allNodes.stream()
                .map(node -> {
                    String riskLevel = calculateNodeRiskLevelInternal(node);
                    if ("Critical".equals(riskLevel)) {
                        return convertToRiskNode(node, riskLevel);
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .sorted((n1, n2) -> n2.getRiskScore().compareTo(n1.getRiskScore()))
                .collect(Collectors.toList());
    }
    
    // Risk helper methods
    private SODashboardRiskAssessmentDTO.RiskNode convertToRiskNode(TreeNodes node, String riskLevel) {
        SODashboardRiskAssessmentDTO.RiskNode riskNode = new SODashboardRiskAssessmentDTO.RiskNode();
        
        riskNode.setNodeId(node.getRecCode());
        riskNode.setNodeName(node.getNodeName());
        riskNode.setNodePath(buildNodePath(node));
        riskNode.setRiskLevel(riskLevel);
        
        // Calculate risk score (0-100)
        double riskScore = 0.0;
        List<String> riskFactors = new ArrayList<>();
        
        // Check schedule
        if (node.getEndDate() != null && !"Completed".equals(node.getStatus())) {
            long daysOverdue = ChronoUnit.DAYS.between(node.getEndDate(), LocalDate.now());
            if (daysOverdue > 0) {
                riskFactors.add(String.format("Overdue by %d days", daysOverdue));
                riskScore += 40.0;
            }
        }
        
        // Check budget
        if (node.getBudgetAmount() != null && node.getActualCost() != null && 
            node.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal variancePercentage = node.getActualCost()
                    .subtract(node.getBudgetAmount())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(node.getBudgetAmount(), 2, RoundingMode.HALF_UP);
            
            if (variancePercentage.compareTo(BigDecimal.ZERO) > 0) {
                riskFactors.add(String.format("Over budget by %.1f%%", variancePercentage.doubleValue()));
                riskScore += Math.min(30.0, variancePercentage.doubleValue() / 2);
            }
        }
        
        // Check priority
        if ("Urgent".equals(node.getPriority()) || "High".equals(node.getPriority())) {
            riskFactors.add("High priority");
            riskScore += 20.0;
        }
        
        // Check progress
        if (node.getCompletionPercentage() != null && node.getCompletionPercentage().compareTo(BigDecimal.valueOf(50)) < 0) {
            riskFactors.add("Low progress");
            riskScore += 10.0;
        }
        
        riskNode.setRiskScore(BigDecimal.valueOf(Math.min(100.0, riskScore)).setScale(2, RoundingMode.HALF_UP));
        riskNode.setRiskFactors(riskFactors);
        
        // Determine primary risk category
        if (riskFactors.stream().anyMatch(f -> f.contains("Overdue"))) {
            riskNode.setPrimaryRiskCategory("Schedule");
        } else if (riskFactors.stream().anyMatch(f -> f.contains("budget"))) {
            riskNode.setPrimaryRiskCategory("Budget");
        } else {
            riskNode.setPrimaryRiskCategory("General");
        }
        
        // Recommended action
        if ("Critical".equals(riskLevel)) {
            riskNode.setRecommendedAction("Immediate intervention required");
        } else if ("High".equals(riskLevel)) {
            riskNode.setRecommendedAction("Review and create mitigation plan");
        } else {
            riskNode.setRecommendedAction("Monitor closely");
        }
        
        return riskNode;
    }
    private double calculateOverallRiskScore(Map<String, Integer> riskDistribution, int totalNodes) {
        if (totalNodes == 0) return 0.0;
        
        double score = 0.0;
        score += riskDistribution.get("Critical") * 100.0;
        score += riskDistribution.get("High") * 70.0;
        score += riskDistribution.get("Medium") * 40.0;
        score += riskDistribution.get("Low") * 20.0;
        
        return score / totalNodes;
    }
    
    private SODashboardRiskAssessmentDTO.RiskCategoryBreakdown calculateScheduleRisk(List<TreeNodes> nodes) {
        SODashboardRiskAssessmentDTO.RiskCategoryBreakdown scheduleRisk = 
                new SODashboardRiskAssessmentDTO.RiskCategoryBreakdown();
        
        scheduleRisk.setCategory("Schedule");
        
        int delayedNodes = (int) nodes.stream()
                .filter(node -> node.getEndDate() != null && 
                        node.getEndDate().isBefore(LocalDate.now()) && 
                        !"Completed".equals(node.getStatus()))
                .count();
        
        scheduleRisk.setAffectedNodes(delayedNodes);
        
        double riskPercentage = nodes.isEmpty() ? 0 : (delayedNodes * 100.0 / nodes.size());
        scheduleRisk.setRiskScore(BigDecimal.valueOf(riskPercentage).setScale(2, RoundingMode.HALF_UP));
        
        if (riskPercentage > 25) {
            scheduleRisk.setRiskLevel("Critical");
        } else if (riskPercentage > 10) {
            scheduleRisk.setRiskLevel("High");
        } else if (riskPercentage > 5) {
            scheduleRisk.setRiskLevel("Medium");
        } else {
            scheduleRisk.setRiskLevel("Low");
        }
        
        scheduleRisk.setPrimaryConcern(delayedNodes > 0 ? 
                String.format("%d nodes behind schedule", delayedNodes) : "On track");
        
        List<String> indicators = new ArrayList<>();
        if (delayedNodes > 0) indicators.add(String.format("%d delayed nodes", delayedNodes));
        scheduleRisk.setRiskIndicators(indicators);
        
        return scheduleRisk;
    }
    
    private SODashboardRiskAssessmentDTO.RiskCategoryBreakdown calculateBudgetRisk(List<TreeNodes> nodes) {
        SODashboardRiskAssessmentDTO.RiskCategoryBreakdown budgetRisk = 
                new SODashboardRiskAssessmentDTO.RiskCategoryBreakdown();
        
        budgetRisk.setCategory("Budget");
        
        int overBudgetNodes = (int) nodes.stream()
                .filter(node -> node.getBudgetAmount() != null && 
                        node.getActualCost() != null && 
                        node.getActualCost().compareTo(node.getBudgetAmount()) > 0)
                .count();
        
        budgetRisk.setAffectedNodes(overBudgetNodes);
        
        double riskPercentage = nodes.isEmpty() ? 0 : (overBudgetNodes * 100.0 / nodes.size());
        budgetRisk.setRiskScore(BigDecimal.valueOf(riskPercentage).setScale(2, RoundingMode.HALF_UP));
        
        if (riskPercentage > 20) {
            budgetRisk.setRiskLevel("Critical");
        } else if (riskPercentage > 10) {
            budgetRisk.setRiskLevel("High");
        } else if (riskPercentage > 5) {
            budgetRisk.setRiskLevel("Medium");
        } else {
            budgetRisk.setRiskLevel("Low");
        }
        
        budgetRisk.setPrimaryConcern(overBudgetNodes > 0 ? 
                String.format("%d nodes over budget", overBudgetNodes) : "Within budget");
        
        List<String> indicators = new ArrayList<>();
        if (overBudgetNodes > 0) indicators.add(String.format("%d over budget nodes", overBudgetNodes));
        budgetRisk.setRiskIndicators(indicators);
        
        return budgetRisk;
    }
    
    private SODashboardRiskAssessmentDTO.RiskCategoryBreakdown calculateQualityRisk(List<TreeNodes> nodes) {
        SODashboardRiskAssessmentDTO.RiskCategoryBreakdown qualityRisk = 
                new SODashboardRiskAssessmentDTO.RiskCategoryBreakdown();
        
        qualityRisk.setCategory("Quality");
        qualityRisk.setRiskLevel("Low");
        qualityRisk.setRiskScore(BigDecimal.ZERO);
        qualityRisk.setAffectedNodes(0);
        qualityRisk.setPrimaryConcern("No quality issues detected");
        qualityRisk.setRiskIndicators(new ArrayList<>());
        
        return qualityRisk;
    }
    
    private SODashboardRiskAssessmentDTO.RiskCategoryBreakdown calculateResourceRisk(List<TreeNodes> nodes) {
        SODashboardRiskAssessmentDTO.RiskCategoryBreakdown resourceRisk = 
                new SODashboardRiskAssessmentDTO.RiskCategoryBreakdown();
        
        resourceRisk.setCategory("Resource");
        resourceRisk.setRiskLevel("Low");
        resourceRisk.setRiskScore(BigDecimal.ZERO);
        resourceRisk.setAffectedNodes(0);
        resourceRisk.setPrimaryConcern("Resources adequately allocated");
        resourceRisk.setRiskIndicators(new ArrayList<>());
        
        return resourceRisk;
    }
    
    private List<String> generateRiskRecommendations(SODashboardRiskAssessmentDTO assessment) {
        List<String> recommendations = new ArrayList<>();
        
        if ("Critical".equals(assessment.getOverallRiskLevel()) || 
            "High".equals(assessment.getOverallRiskLevel())) {
            recommendations.add("Schedule immediate review meeting with project stakeholders");
            recommendations.add("Prioritize resources for high-risk nodes");
        }
        
        if (assessment.getScheduleRisk() != null && 
            ("High".equals(assessment.getScheduleRisk().getRiskLevel()) || 
             "Critical".equals(assessment.getScheduleRisk().getRiskLevel()))) {
            recommendations.add("Review and update project timeline");
            recommendations.add("Consider adding resources to delayed tasks");
        }
        
        if (assessment.getBudgetRisk() != null && 
            ("High".equals(assessment.getBudgetRisk().getRiskLevel()) || 
             "Critical".equals(assessment.getBudgetRisk().getRiskLevel()))) {
            recommendations.add("Conduct budget variance analysis");
            recommendations.add("Implement cost control measures");
        }
        
        if (recommendations.isEmpty()) {
            recommendations.add("Continue monitoring project metrics");
            recommendations.add("Maintain current project management practices");
        }
        
        return recommendations;
    }
    
    // ===== ACTIVITY TIMELINE METHODS =====
    
    @Override
    public Page<NodeActivityTimelineDTO> getRecentActivityTimeline(String projectId, SODashboardFilterRequest filters, Pageable pageable) {
        logger.info("Getting recent activity timeline for project: {}", projectId);
        
        try {
            LocalDateTime startDate = filters != null ? filters.getStartDate() : null;
            LocalDateTime endDate = filters != null ? filters.getEndDate() : null;
            
            Page<NodeUpdateLog> updateLogs = nodeUpdateLogRepository.findByProjectIdAndDateRange(
                    projectId, startDate, endDate, pageable);
            
            List<NodeActivityTimelineDTO> activities = updateLogs.getContent().stream()
                    .map(this::convertToActivityTimelineDTO)
                    .collect(Collectors.toList());
            
            return new PageImpl<>(activities, pageable, updateLogs.getTotalElements());
            
        } catch (Exception e) {
            logger.error("Error getting activity timeline for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to get activity timeline");
        }
    }
    
    @Override
    public Page<NodeActivityTimelineDTO> getActivityTimelineByDateRange(String projectId, LocalDateTime startDate, 
                                                                        LocalDateTime endDate, Pageable pageable) {
        SODashboardFilterRequest filters = new SODashboardFilterRequest();
        filters.setStartDate(startDate);
        filters.setEndDate(endDate);
        return getRecentActivityTimeline(projectId, filters, pageable);
    }
    
    private NodeActivityTimelineDTO convertToActivityTimelineDTO(NodeUpdateLog log) {
        NodeActivityTimelineDTO dto = new NodeActivityTimelineDTO();
        
        dto.setNodeId(log.getRelatedNodeId());
        dto.setNodeName(log.getRelatedNode() != null ? log.getRelatedNode().getNodeName() : "Unknown");
        
        // Set timeline date and group
        dto.setTimelineDate(log.getInsertDate());
        dto.setTimelineGroup(calculateTimelineGroup(log.getInsertDate()));
        
        // Create and populate NodeUpdateLogDTO
        NodeUpdateLogDTO logDTO = new NodeUpdateLogDTO();
        
        // Map from NodeUpdateLog to NodeUpdateLogDTO
        logDTO.setRecCode(log.getRecCode());
        logDTO.setNodeId(log.getRelatedNodeId());
        logDTO.setNodeName(log.getRelatedNode() != null ? log.getRelatedNode().getNodeName() : "Unknown");
        logDTO.setEntityType(log.getEntityType());
        logDTO.setEntityId(log.getEntityId());
        logDTO.setRelatedNodeId(log.getRelatedNodeId());
        logDTO.setRelatedNodeName(log.getRelatedNode() != null ? log.getRelatedNode().getNodeName() : null);
        
        // Update classification
        logDTO.setUpdateType(log.getUpdateType());
        logDTO.setUpdateCategory(log.getUpdateCategory());
        
        // Change tracking
        logDTO.setOldValue(log.getOldValue());
        logDTO.setNewValue(log.getNewValue());
        logDTO.setFieldsChanged(log.getFieldsChanged());
        logDTO.setChangeDescription(log.getChangeDescription());
        
        // Context information
        logDTO.setUpdateReason(log.getUpdateReason());
        logDTO.setUpdateSource(log.getUpdateSource());
        logDTO.setBatchId(log.getBatchId());
        
        // Progress tracking
        logDTO.setPreviousCompletionPercentage(log.getPreviousCompletionPercentage());
        logDTO.setNewCompletionPercentage(log.getNewCompletionPercentage());
        logDTO.setPreviousStatus(log.getPreviousStatus());
        logDTO.setNewStatus(log.getNewStatus());
        
        // Assignment tracking
        logDTO.setPreviousAssignee(log.getPreviousAssignee());
        logDTO.setPreviousAssigneeName(log.getPreviousAssignee());
        logDTO.setNewAssignee(log.getNewAssignee());
        logDTO.setNewAssigneeName(log.getNewAssignee());
        logDTO.setAssignmentType(log.getAssignmentType());
        
        // Metadata
        logDTO.setUpdateMetadata(log.getUpdateMetadata());
        logDTO.setIsSystemGenerated(log.getIsSystemGenerated());
        logDTO.setIsMajorUpdate(log.getIsMajorUpdate());
        
        // Base DTO fields (from BaseDTO)
        logDTO.setInsertUser(log.getInsertUser());
        logDTO.setInsertDate(log.getInsertDate());
        logDTO.setUpdateUser(log.getUpdateUser());
        logDTO.setUpdateDate(log.getUpdateDate());
        logDTO.setActiveFlag(log.getActiveFlag());
        
        // User information (you may want to fetch the actual user name)
        logDTO.setInsertUserName(log.getInsertUser()); // Replace with actual name lookup if available
        
        // Generate update summary
        logDTO.setUpdateSummary(generateUpdateSummary(log));
        
        // Calculate time since update
        logDTO.setTimeSinceUpdate(calculateTimeSinceUpdate(log.getInsertDate()));
        
        dto.setActivities(List.of(logDTO));
        dto.setActivityCount(1);
        
        // Set counts based on update type
        if (Boolean.TRUE.equals(log.getIsMajorUpdate())) {
            dto.setMajorUpdateCount(1);
            dto.setMinorUpdateCount(0);
        } else {
            dto.setMajorUpdateCount(0);
            dto.setMinorUpdateCount(1);
        }
        
        // Set update type counts
        dto.setStatusChanges(0);
        dto.setProgressUpdates(0);
        dto.setAssignmentChanges(0);
        dto.setNoteUpdates(0);
        dto.setTaskUpdates(0);
        dto.setGalleryUpdates(0);
        
        if ("Status".equals(log.getUpdateType())) {
            dto.setStatusChanges(1);
        } else if ("Progress".equals(log.getUpdateType())) {
            dto.setProgressUpdates(1);
        } else if ("Assignment".equals(log.getUpdateType())) {
            dto.setAssignmentChanges(1);
        } else if ("NodeNote".equals(log.getEntityType())) {
            dto.setNoteUpdates(1);
        } else if ("NodeTask".equals(log.getEntityType())) {
            dto.setTaskUpdates(1);
        } else if ("NodeGallery".equals(log.getEntityType())) {
            dto.setGalleryUpdates(1);
        }
        
        // Set active users
        dto.setActiveUsers(List.of(log.getInsertUser()));
        dto.setActiveUserNames(List.of(log.getInsertUser())); // Replace with actual names if available
        
        // Set group date range
        dto.setGroupStartDate(log.getInsertDate());
        dto.setGroupEndDate(log.getInsertDate());
        
        return dto;
    }

    private String generateUpdateSummary(NodeUpdateLog log) {
        StringBuilder summary = new StringBuilder();
        
        if (log.getUpdateType() != null) {
            summary.append(log.getUpdateType()).append(": ");
        }
        
        if (log.getChangeDescription() != null && !log.getChangeDescription().isEmpty()) {
            summary.append(log.getChangeDescription());
        } else if (log.getOldValue() != null && log.getNewValue() != null) {
            summary.append("Changed from '").append(log.getOldValue())
                   .append("' to '").append(log.getNewValue()).append("'");
        } else {
            summary.append("Updated");
        }
        
        return summary.toString();
    }

    private String calculateTimeSinceUpdate(LocalDateTime updateDate) {
        if (updateDate == null) return "Unknown";
        
        LocalDateTime now = LocalDateTime.now();
        long minutes = ChronoUnit.MINUTES.between(updateDate, now);
        
        if (minutes < 1) {
            return "Just now";
        } else if (minutes < 60) {
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        } else if (minutes < 1440) { // Less than 24 hours
            long hours = minutes / 60;
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (minutes < 10080) { // Less than 7 days
            long days = minutes / 1440;
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        } else if (minutes < 43200) { // Less than 30 days
            long weeks = minutes / 10080;
            return weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
        } else {
            long months = minutes / 43200;
            return months + " month" + (months > 1 ? "s" : "") + " ago";
        }
    }

    private String calculateTimelineGroup(LocalDateTime date) {
        if (date == null) return "OLDER";
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime today = now.toLocalDate().atStartOfDay();
        LocalDateTime yesterday = today.minusDays(1);
        LocalDateTime weekStart = today.minusDays(7);
        LocalDateTime monthStart = today.minusMonths(1);
        
        if (date.isAfter(today) || date.isEqual(today)) {
            return "TODAY";
        } else if (date.isAfter(yesterday)) {
            return "YESTERDAY";
        } else if (date.isAfter(weekStart)) {
            return "THIS_WEEK";
        } else if (date.isAfter(monthStart)) {
            return "THIS_MONTH";
        } else {
            return "OLDER";
        }
    }
    
    // ===== DETAILED NODE REPORT METHODS =====
    
    @Override
    public Page<SODashboardNodeSummaryDTO> getDetailedNodeReport(String projectId, SODashboardFilterRequest filters, Pageable pageable) {
        logger.info("Getting detailed node report for project: {}", projectId);
        
        try {
            // Get all nodes in the project
            List<TreeNodes> allNodes = projectNodesRepository.findByProjectIdRecursive(projectId);
            
            // Apply filters
            List<TreeNodes> filteredNodes = applyNodeFilters(allNodes, filters);
            
            // Convert to DTO
            List<SODashboardNodeSummaryDTO> nodeSummaries = filteredNodes.stream()
                    .map(this::convertToNodeSummaryDTO)
                    .collect(Collectors.toList());
            
            // Apply sorting
            if (filters != null && filters.getSortBy() != null) {
                nodeSummaries = applySorting(nodeSummaries, filters.getSortBy(), filters.getSortDirection());
            }
            
            // Paginate
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), nodeSummaries.size());
            
            List<SODashboardNodeSummaryDTO> pageContent = nodeSummaries.subList(start, end);
            
            return new PageImpl<>(pageContent, pageable, nodeSummaries.size());
            
        } catch (Exception e) {
            logger.error("Error getting detailed node report for project {}: ", projectId, e);
            throw new ServerErrorException("Failed to get detailed node report");
        }
    }
    
    @Override
    public Page<SODashboardNodeSummaryDTO> getProblemNodes(String projectId, Pageable pageable) {
        SODashboardFilterRequest filters = new SODashboardFilterRequest();
        filters.setProblemNodesOnly(true);
        return getDetailedNodeReport(projectId, filters, pageable);
    }
    
    @Override
    public Page<SODashboardNodeSummaryDTO> getCriticalNodes(String projectId, Pageable pageable) {
        SODashboardFilterRequest filters = new SODashboardFilterRequest();
        filters.setCriticalOnly(true);
        return getDetailedNodeReport(projectId, filters, pageable);
    }
    
    @Override
    public Page<SODashboardNodeSummaryDTO> getDelayedNodes(String projectId, Integer minDelayDays, Pageable pageable) {
        SODashboardFilterRequest filters = new SODashboardFilterRequest();
        filters.setDelayedOnly(true);
        filters.setMinDelayDays(minDelayDays);
        return getDetailedNodeReport(projectId, filters, pageable);
    }
    
    private SODashboardNodeSummaryDTO convertToNodeSummaryDTO(TreeNodes node) {
        SODashboardNodeSummaryDTO dto = new SODashboardNodeSummaryDTO();
        
        // Basic info
        dto.setNodeId(node.getRecCode());
        dto.setNodeName(node.getNodeName());
        dto.setNodeDescription(node.getNodeDescription());
        dto.setNodePath(buildNodePath(node));
        dto.setHierarchyLevel(node.getTreeLevel());
        dto.setNodeType(node.getNodeType() != null ? node.getNodeType().getTypeName() : null);
        
        // Status and Progress
        dto.setStatus(node.getStatus());
        dto.setProgressPercentage(node.getCompletionPercentage());
        dto.setPriority(node.getPriority());
        dto.setRiskLevel(calculateNodeRiskLevelInternal(node));
        
        // Budget
        dto.setBudgetAmount(node.getBudgetAmount());
        dto.setActualCost(node.getActualCost());
        
        if (node.getBudgetAmount() != null && node.getActualCost() != null && 
            node.getBudgetAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal variance = node.getActualCost().subtract(node.getBudgetAmount());
            dto.setBudgetVariance(variance);
            dto.setBudgetVariancePercentage(
                    variance.multiply(BigDecimal.valueOf(100))
                            .divide(node.getBudgetAmount(), 2, RoundingMode.HALF_UP)
            );
            
            if (variance.abs().compareTo(node.getBudgetAmount().multiply(BigDecimal.valueOf(0.05))) <= 0) {
                dto.setBudgetStatus("On Budget");
            } else if (variance.compareTo(BigDecimal.ZERO) > 0) {
                dto.setBudgetStatus("Over Budget");
            } else {
                dto.setBudgetStatus("Under Budget");
            }
        }
        
        // Timeline
        dto.setStartDate(node.getStartDate());
        dto.setEndDate(node.getEndDate());
        dto.setActualStartDate(node.getActualStartDate());
        dto.setActualEndDate(node.getActualEndDate());
        
        if (node.getEndDate() != null && !"Completed".equals(node.getStatus())) {
            long daysDiff = ChronoUnit.DAYS.between(node.getEndDate(), LocalDate.now());
            if (daysDiff > 0) {
                dto.setDelayDays((int) daysDiff);
                dto.setTimelineStatus("Delayed");
            } else if (daysDiff >= -7) {
                dto.setDelayDays(0);
                dto.setTimelineStatus("At Risk");
            } else {
                dto.setDelayDays(0);
                dto.setTimelineStatus("On Track");
            }
        } else if ("Completed".equals(node.getStatus())) {
            dto.setTimelineStatus("Completed");
        } else {
            dto.setTimelineStatus("On Track");
        }
        
        // Assignment (placeholder - will integrate with assignment system)
        dto.setAssignedUserId(null);
        dto.setAssignedUserName(null);
        dto.setAssignedStakeholderId(null);
        dto.setAssignedStakeholderName(null);
        
        // Activity metrics
        dto.setLastUpdateDate(node.getUpdateDate() != null ? node.getUpdateDate() : node.getInsertDate());
        dto.setLastUpdateBy(node.getUpdateUser() != null ? node.getUpdateUser() : node.getInsertUser());
        dto.setLastUpdateType("General");
        dto.setTotalUpdates(0);
        dto.setUpdatesThisWeek(0);
        
        // Task and issue counts (placeholder)
        dto.setTotalTasks(0);
        dto.setCompletedTasks(0);
        dto.setPendingTasks(0);
        dto.setTotalIssues(0);
        dto.setOpenIssues(0);
        
        // Flags
        dto.setHasDelays(dto.getDelayDays() != null && dto.getDelayDays() > 0);
        dto.setIsOverBudget("Over Budget".equals(dto.getBudgetStatus()));
        dto.setHasOpenIssues(false);
        dto.setIsCritical("Critical".equals(dto.getRiskLevel()));
        
        return dto;
    }
    
    private String buildNodePath(TreeNodes node) {
        if (node == null) return "";
        
        List<String> pathParts = new ArrayList<>();
        TreeNodes current = node;
        
        while (current != null) {
            pathParts.add(0, current.getNodeName());
            current = current.getParentNode();
        }
        
        return String.join(" > ", pathParts);
    }
    
    // ===== INSIGHTS AND SUMMARY METHODS =====
    
    @Override
    public String generateExecutiveSummary(String projectId, SODashboardFilterRequest filters) {
        logger.info("Generating executive summary for project: {}", projectId);
        
        try {
            TreeNodes project = projectNodesRepository.findById(projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found", ""));
            
            SODashboardKPIDTO kpi = getKPISummary(projectId, filters.getStartDate(), filters.getEndDate());
            
            StringBuilder summary = new StringBuilder();
            
            summary.append("PROJECT EXECUTIVE SUMMARY\n\n");
            summary.append(String.format("Project: %s\n", project.getNodeName()));
            summary.append(String.format("Overall Progress: %.1f%%\n\n", kpi.getOverallProgressPercentage()));
            
            summary.append("KEY METRICS:\n");
            summary.append(String.format("- Total Nodes: %d (Completed: %d, In Progress: %d, Not Started: %d)\n",
                    kpi.getTotalNodes(), kpi.getCompletedNodes(), kpi.getInProgressNodes(), kpi.getNotStartedNodes()));
            
            if (kpi.getTotalBudget() != null) {
                summary.append(String.format("- Budget: ₹%.2f / ₹%.2f (%.1f%% utilized)\n",
                        kpi.getTotalActualCost(), kpi.getTotalBudget(), kpi.getBudgetUtilizationPercentage()));
            }
            
            summary.append(String.format("- Timeline Status: %s\n", kpi.getTimelineStatus()));
            summary.append(String.format("- Risk Level: %s\n\n", kpi.getOverallRiskLevel()));
            
            summary.append("ATTENTION REQUIRED:\n");
            if (kpi.getTotalDelayedNodes() > 0) {
                summary.append(String.format("- %d nodes are behind schedule\n", kpi.getTotalDelayedNodes()));
            }
            if (kpi.getOverBudgetNodes() > 0) {
                summary.append(String.format("- %d nodes are over budget\n", kpi.getOverBudgetNodes()));
            }
            if (kpi.getHighRiskNodes() > 0) {
                summary.append(String.format("- %d high-risk nodes require immediate attention\n", kpi.getHighRiskNodes()));
            }
            
            if (kpi.getTotalDelayedNodes() == 0 && kpi.getOverBudgetNodes() == 0 && kpi.getHighRiskNodes() == 0) {
                summary.append("- No critical issues detected. Project is on track.\n");
            }
            
            return summary.toString();
            
        } catch (Exception e) {
            logger.error("Error generating executive summary for project {}: ", projectId, e);
            return "Unable to generate executive summary at this time.";
        }
    }
    
    @Override
    public SODashboardResponseDTO.DashboardInsights getDashboardInsights(String projectId, SODashboardFilterRequest filters) {
        logger.info("Generating dashboard insights for project: {}", projectId);
        
        try {
            SODashboardResponseDTO.DashboardInsights insights = new SODashboardResponseDTO.DashboardInsights();
            
            List<String> criticalAlerts = new ArrayList<>();
            List<String> warnings = new ArrayList<>();
            List<String> positiveHighlights = new ArrayList<>();
            List<String> actionItems = new ArrayList<>();
            
            SODashboardKPIDTO kpi = getKPISummary(projectId, filters.getStartDate(), filters.getEndDate());
            
            // Critical Alerts
            if (kpi.getCriticalDelayedNodes() > 0) {
                criticalAlerts.add(String.format("%d nodes are critically delayed (>30 days)", kpi.getCriticalDelayedNodes()));
                actionItems.add("Schedule emergency review for critically delayed nodes");
            }
            
            if (kpi.getOverBudgetNodes() > 5 || 
                (kpi.getTotalNodes() > 0 && (kpi.getOverBudgetNodes() * 100.0 / kpi.getTotalNodes()) > 20)) {
                criticalAlerts.add(String.format("%d nodes are over budget", kpi.getOverBudgetNodes()));
                actionItems.add("Conduct immediate budget variance analysis");
            }
            
            // Warnings
            if (kpi.getTotalDelayedNodes() > 0 && kpi.getTotalDelayedNodes() <= kpi.getCriticalDelayedNodes()) {
                warnings.add(String.format("%d nodes are behind schedule", kpi.getTotalDelayedNodes()));
                actionItems.add("Review timeline and resource allocation");
            }
            
            if ("At Risk".equals(kpi.getTimelineStatus())) {
                warnings.add("Project timeline is at risk");
                actionItems.add("Consider adjusting project schedule or adding resources");
            }
            
            // Positive Highlights
            if (kpi.getOverallProgressPercentage().compareTo(BigDecimal.valueOf(75)) >= 0) {
                positiveHighlights.add("Project is more than 75% complete");
            }
            
            if (kpi.getCompletedNodes() > 0) {
                positiveHighlights.add(String.format("%d nodes have been completed", kpi.getCompletedNodes()));
            }
            
            if ("On Track".equals(kpi.getTimelineStatus())) {
                positiveHighlights.add("Project timeline is on track");
            }
            
            if (kpi.getUnderBudgetNodes() > kpi.getOverBudgetNodes()) {
                positiveHighlights.add("Majority of nodes are within or under budget");
            }
            
            // Default messages if empty
            if (criticalAlerts.isEmpty()) {
                criticalAlerts.add("No critical issues detected");
            }
            
            if (warnings.isEmpty()) {
                warnings.add("No warnings at this time");
            }
            
            if (positiveHighlights.isEmpty()) {
                positiveHighlights.add("Project is progressing");
            }
            
            if (actionItems.isEmpty()) {
                actionItems.add("Continue monitoring project progress");
            }
            
            insights.setCriticalAlerts(criticalAlerts);
            insights.setWarnings(warnings);
            insights.setPositiveHighlights(positiveHighlights);
            insights.setActionItems(actionItems);
            
            return insights;
            
        } catch (Exception e) {
            logger.error("Error generating insights for project {}: ", projectId, e);
            return new SODashboardResponseDTO.DashboardInsights();
        }
    }
    // ===== EXPORT METHODS =====
    
    @Override
    public byte[] exportDashboardToPDF(String projectId, SODashboardFilterRequest filters) {
        logger.info("Exporting dashboard to PDF for project: {}", projectId);
        
        // TODO: Implement PDF export using a PDF library like iText or Apache PDFBox
        // This is a placeholder that should be implemented based on your PDF generation strategy
        
        throw new UnsupportedOperationException("PDF export is not yet implemented. " +
                "Please implement this method using a PDF library like iText or Apache PDFBox.");
    }
    
    @Override
    public byte[] exportDashboardToExcel(String projectId, SODashboardFilterRequest filters) {
        logger.info("Exporting dashboard to Excel for project: {}", projectId);
        
        // TODO: Implement Excel export using Apache POI
        // This is a placeholder that should be implemented based on your Excel generation strategy
        
        throw new UnsupportedOperationException("Excel export is not yet implemented. " +
                "Please implement this method using Apache POI library.");
    }
    
    // ===== UTILITY METHODS =====
    
    @Override
    public SODashboardFilterRequest applyDateRangePreset(String preset) {
        SODashboardFilterRequest filters = new SODashboardFilterRequest();
        LocalDateTime now = LocalDateTime.now();
        
        switch (preset) {
            case "LAST_7_DAYS":
                filters.setStartDate(now.minusDays(7));
                filters.setEndDate(now);
                break;
                
            case "LAST_30_DAYS":
                filters.setStartDate(now.minusDays(30));
                filters.setEndDate(now);
                break;
                
            case "LAST_90_DAYS":
                filters.setStartDate(now.minusDays(90));
                filters.setEndDate(now);
                break;
                
            case "THIS_MONTH":
                filters.setStartDate(now.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS));
                filters.setEndDate(now);
                break;
                
            case "THIS_QUARTER":
                int currentMonth = now.getMonthValue();
                int quarterStartMonth = ((currentMonth - 1) / 3) * 3 + 1;
                filters.setStartDate(now.withMonth(quarterStartMonth).withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS));
                filters.setEndDate(now);
                break;
                
            case "THIS_YEAR":
                filters.setStartDate(now.withDayOfYear(1).truncatedTo(ChronoUnit.DAYS));
                filters.setEndDate(now);
                break;
                
            case "ALL_TIME":
            case "CUSTOM":
            default:
                // No date restriction for ALL_TIME or CUSTOM
                filters.setStartDate(null);
                filters.setEndDate(null);
                break;
        }
        
        filters.setDateRangePreset(preset);
        return filters;
    }
    
    @Override
    public boolean validateFilterRequest(SODashboardFilterRequest filters) {
        if (filters == null) {
            return true; // Null filters are valid (will use defaults)
        }
        
        // Validate date range
        if (filters.getStartDate() != null && filters.getEndDate() != null) {
            if (filters.getStartDate().isAfter(filters.getEndDate())) {
                logger.warn("Invalid date range: start date is after end date");
                return false;
            }
        }
        
        // Validate hierarchy levels
        if (filters.getMinHierarchyLevel() != null && filters.getMaxHierarchyLevel() != null) {
            if (filters.getMinHierarchyLevel() > filters.getMaxHierarchyLevel()) {
                logger.warn("Invalid hierarchy level range: min is greater than max");
                return false;
            }
        }
        
        // Validate progress range
        if (filters.getMinProgressPercentage() != null && filters.getMaxProgressPercentage() != null) {
            if (filters.getMinProgressPercentage().compareTo(filters.getMaxProgressPercentage()) > 0) {
                logger.warn("Invalid progress range: min is greater than max");
                return false;
            }
        }
        
        // Validate budget variance range
        if (filters.getMinBudgetVariancePercentage() != null && filters.getMaxBudgetVariancePercentage() != null) {
            if (filters.getMinBudgetVariancePercentage().compareTo(filters.getMaxBudgetVariancePercentage()) > 0) {
                logger.warn("Invalid budget variance range: min is greater than max");
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    public SODashboardFilterRequest getDefaultFilters() {
        SODashboardFilterRequest filters = new SODashboardFilterRequest();
        
        // Default to last 30 days
        LocalDateTime now = LocalDateTime.now();
        filters.setStartDate(now.minusDays(30));
        filters.setEndDate(now);
        filters.setDateRangePreset("LAST_30_DAYS");
        
        // No other filters by default (show all)
        filters.setStatuses(null);
        filters.setPriorities(null);
        filters.setHierarchyLevels(null);
        filters.setNodeTypes(null);
        
        return filters;
    }
    
    // ===== FILTER APPLICATION HELPER METHODS =====
    
    private List<TreeNodes> applyNodeFilters(List<TreeNodes> nodes, SODashboardFilterRequest filters) {
        if (filters == null) {
            return nodes;
        }
        
        return nodes.stream()
                .filter(node -> applyHierarchyFilter(node, filters))
                .filter(node -> applyStatusFilter(node, filters))
                .filter(node -> applyPriorityFilter(node, filters))
                .filter(node -> applyProgressFilter(node, filters))
                .filter(node -> applyBudgetFilter(node, filters))
                .filter(node -> applyTimelineFilter(node, filters))
                .filter(node -> applyNodeTypeFilter(node, filters))
                .filter(node -> applySearchFilter(node, filters))
                .filter(node -> applyFlagFilters(node, filters))
                .collect(Collectors.toList());
    }
    
    private boolean applyHierarchyFilter(TreeNodes node, SODashboardFilterRequest filters) {
        if (filters.getHierarchyLevels() != null && !filters.getHierarchyLevels().isEmpty()) {
            return filters.getHierarchyLevels().contains(node.getTreeLevel());
        }
        
        if (filters.getMinHierarchyLevel() != null && node.getTreeLevel() < filters.getMinHierarchyLevel()) {
            return false;
        }
        
        if (filters.getMaxHierarchyLevel() != null && node.getTreeLevel() > filters.getMaxHierarchyLevel()) {
            return false;
        }
        
        return true;
    }
    
    private boolean applyStatusFilter(TreeNodes node, SODashboardFilterRequest filters) {
        if (filters.getStatuses() != null && !filters.getStatuses().isEmpty()) {
            String nodeStatus = node.getStatus() != null ? node.getStatus() : "Not Started";
            return filters.getStatuses().contains(nodeStatus);
        }
        return true;
    }
    
    private boolean applyPriorityFilter(TreeNodes node, SODashboardFilterRequest filters) {
        if (filters.getPriorities() != null && !filters.getPriorities().isEmpty()) {
            String nodePriority = node.getPriority() != null ? node.getPriority() : "Medium";
            return filters.getPriorities().contains(nodePriority);
        }
        return true;
    }
    
    private boolean applyProgressFilter(TreeNodes node, SODashboardFilterRequest filters) {
        BigDecimal progress = node.getCompletionPercentage() != null ? node.getCompletionPercentage() : BigDecimal.ZERO;
        
        if (filters.getMinProgressPercentage() != null && progress.compareTo(filters.getMinProgressPercentage()) < 0) {
            return false;
        }
        
        if (filters.getMaxProgressPercentage() != null && progress.compareTo(filters.getMaxProgressPercentage()) > 0) {
            return false;
        }
        
        if (filters.getProgressRange() != null) {
            switch (filters.getProgressRange()) {
                case "0-25":
                    return progress.compareTo(BigDecimal.valueOf(25)) <= 0;
                case "26-50":
                    return progress.compareTo(BigDecimal.valueOf(26)) >= 0 && 
                           progress.compareTo(BigDecimal.valueOf(50)) <= 0;
                case "51-75":
                    return progress.compareTo(BigDecimal.valueOf(51)) >= 0 && 
                           progress.compareTo(BigDecimal.valueOf(75)) <= 0;
                case "76-99":
                    return progress.compareTo(BigDecimal.valueOf(76)) >= 0 && 
                           progress.compareTo(BigDecimal.valueOf(100)) < 0;
                case "100":
                    return progress.compareTo(BigDecimal.valueOf(100)) == 0;
            }
        }
        
        return true;
    }
    
    private boolean applyBudgetFilter(TreeNodes node, SODashboardFilterRequest filters) {
        if (filters.getOverBudgetOnly() != null && filters.getOverBudgetOnly()) {
            if (node.getBudgetAmount() == null || node.getActualCost() == null) return false;
            return node.getActualCost().compareTo(node.getBudgetAmount()) > 0;
        }
        
        if (filters.getUnderBudgetOnly() != null && filters.getUnderBudgetOnly()) {
            if (node.getBudgetAmount() == null || node.getActualCost() == null) return false;
            return node.getActualCost().compareTo(node.getBudgetAmount()) < 0;
        }
        
        if (filters.getBudgetStatus() != null && !filters.getBudgetStatus().equals("All")) {
            if (node.getBudgetAmount() == null || node.getActualCost() == null) return false;
            
            BigDecimal variance = node.getActualCost().subtract(node.getBudgetAmount());
            BigDecimal variancePercentage = variance
                    .multiply(BigDecimal.valueOf(100))
                    .divide(node.getBudgetAmount(), 2, RoundingMode.HALF_UP);
            
            switch (filters.getBudgetStatus()) {
                case "On Budget":
                    return variancePercentage.abs().compareTo(BigDecimal.valueOf(5)) <= 0;
                case "Over Budget":
                    return variancePercentage.compareTo(BigDecimal.valueOf(5)) > 0;
                case "Under Budget":
                    return variancePercentage.compareTo(BigDecimal.valueOf(-5)) < 0;
            }
        }
        
        return true;
    }
    
    private boolean applyTimelineFilter(TreeNodes node, SODashboardFilterRequest filters) {
        if (filters.getDelayedOnly() != null && filters.getDelayedOnly()) {
            if (node.getEndDate() == null || "Completed".equals(node.getStatus())) return false;
            return node.getEndDate().isBefore(LocalDate.now());
        }
        
        if (filters.getMinDelayDays() != null) {
            if (node.getEndDate() == null || "Completed".equals(node.getStatus())) return false;
            long delayDays = ChronoUnit.DAYS.between(node.getEndDate(), LocalDate.now());
            return delayDays >= filters.getMinDelayDays();
        }
        
        if (filters.getTimelineStatus() != null && !filters.getTimelineStatus().equals("All")) {
            if (node.getEndDate() == null) return false;
            
            long daysDiff = ChronoUnit.DAYS.between(node.getEndDate(), LocalDate.now());
            
            switch (filters.getTimelineStatus()) {
                case "On Track":
                    return daysDiff < -7 && !"Completed".equals(node.getStatus());
                case "At Risk":
                    return daysDiff >= -7 && daysDiff <= 0 && !"Completed".equals(node.getStatus());
                case "Delayed":
                    return daysDiff > 0 && !"Completed".equals(node.getStatus());
            }
        }
        
        return true;
    }
    
    private boolean applyNodeTypeFilter(TreeNodes node, SODashboardFilterRequest filters) {
        if (filters.getNodeTypes() != null && !filters.getNodeTypes().isEmpty()) {
            String nodeType = node.getNodeType() != null ? node.getNodeType().getTypeName() : "Unknown";
            return filters.getNodeTypes().contains(nodeType);
        }
        return true;
    }
    
    private boolean applySearchFilter(TreeNodes node, SODashboardFilterRequest filters) {
        if (filters.getSearchTerm() != null && !filters.getSearchTerm().trim().isEmpty()) {
            String searchTerm = filters.getSearchTerm().toLowerCase();
            String nodeName = node.getNodeName() != null ? node.getNodeName().toLowerCase() : "";
            String nodeDesc = node.getNodeDescription() != null ? node.getNodeDescription().toLowerCase() : "";
            
            return nodeName.contains(searchTerm) || nodeDesc.contains(searchTerm);
        }
        return true;
    }
    
    private boolean applyFlagFilters(TreeNodes node, SODashboardFilterRequest filters) {
        if (filters.getCriticalOnly() != null && filters.getCriticalOnly()) {
            // Critical = High priority + (delayed OR over budget)
            boolean isHighPriority = "High".equals(node.getPriority()) || "Urgent".equals(node.getPriority());
            
            boolean isDelayed = false;
            if (node.getEndDate() != null && !"Completed".equals(node.getStatus())) {
                isDelayed = node.getEndDate().isBefore(LocalDate.now());
            }
            
            boolean isOverBudget = false;
            if (node.getBudgetAmount() != null && node.getActualCost() != null) {
                isOverBudget = node.getActualCost().compareTo(node.getBudgetAmount()) > 0;
            }
            
            return isHighPriority && (isDelayed || isOverBudget);
        }
        
        if (filters.getProblemNodesOnly() != null && filters.getProblemNodesOnly()) {
            // Problem = over budget OR delayed OR has open issues
            boolean isDelayed = false;
            if (node.getEndDate() != null && !"Completed".equals(node.getStatus())) {
                isDelayed = node.getEndDate().isBefore(LocalDate.now());
            }
            
            boolean isOverBudget = false;
            if (node.getBudgetAmount() != null && node.getActualCost() != null) {
                isOverBudget = node.getActualCost().compareTo(node.getBudgetAmount()) > 0;
            }
            
            // TODO: Add hasOpenIssues check when issue system is integrated
            boolean hasOpenIssues = false;
            
            return isOverBudget || isDelayed || hasOpenIssues;
        }
        
        return true;
    }
    
    private List<SODashboardNodeSummaryDTO> applySorting(List<SODashboardNodeSummaryDTO> nodes, 
                                                         String sortBy, String sortDirection) {
        if (sortBy == null || sortBy.isEmpty()) {
            return nodes;
        }
        
        Comparator<SODashboardNodeSummaryDTO> comparator = null;
        
        switch (sortBy) {
            case "nodeName":
                comparator = Comparator.comparing(SODashboardNodeSummaryDTO::getNodeName, 
                        Comparator.nullsLast(String::compareTo));
                break;
                
            case "progress":
                comparator = Comparator.comparing(SODashboardNodeSummaryDTO::getProgressPercentage, 
                        Comparator.nullsLast(BigDecimal::compareTo));
                break;
                
            case "budget":
                comparator = Comparator.comparing(SODashboardNodeSummaryDTO::getBudgetVariancePercentage, 
                        Comparator.nullsLast(BigDecimal::compareTo));
                break;
                
            case "lastUpdate":
                comparator = Comparator.comparing(SODashboardNodeSummaryDTO::getLastUpdateDate, 
                        Comparator.nullsLast(LocalDateTime::compareTo));
                break;
                
            case "status":
                comparator = Comparator.comparing(SODashboardNodeSummaryDTO::getStatus, 
                        Comparator.nullsLast(String::compareTo));
                break;
                
            case "priority":
                comparator = Comparator.comparing(node -> {
                    String priority = node.getPriority();
                    if (priority == null) return 4;
                    switch (priority) {
                        case "Urgent": return 0;
                        case "High": return 1;
                        case "Medium": return 2;
                        case "Low": return 3;
                        default: return 4;
                    }
                });
                break;
                
            default:
                return nodes; // Unknown sort field, return as is
        }
        
        // Apply sort direction
        if ("DESC".equalsIgnoreCase(sortDirection)) {
            comparator = comparator.reversed();
        }
        
        nodes.sort(comparator);
        return nodes;
    }
}
