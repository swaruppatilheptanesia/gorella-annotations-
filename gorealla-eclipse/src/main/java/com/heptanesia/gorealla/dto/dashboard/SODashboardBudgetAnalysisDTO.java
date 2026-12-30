package com.heptanesia.gorealla.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for Site Operations Dashboard Budget Analysis
 * Contains budget metrics, variance analysis, and spending trends
 */
public class SODashboardBudgetAnalysisDTO {
    
    // Overall budget summary
    private BigDecimal totalBudget;
    private BigDecimal totalActualCost;
    private BigDecimal totalVariance;
    private BigDecimal variancePercentage;
    private BigDecimal remainingBudget;
    private String budgetStatus; // On Budget, Over Budget, Under Budget
    
    // Budget by hierarchy level
    private List<HierarchyBudgetBreakdown> hierarchyBudgetBreakdown;
    
    // Budget by node type
    private List<NodeTypeBudgetBreakdown> nodeTypeBudgetBreakdown;
    
    // Over/Under budget nodes
    private List<BudgetVarianceNode> overBudgetNodes;
    private List<BudgetVarianceNode> underBudgetNodes;
    private List<BudgetVarianceNode> criticalOverBudgetNodes; // >20% over
    
    // Spending trend over time
    private List<SpendingTrendData> spendingTrend;
    
    // Budget utilization by status
    private BudgetByStatus budgetByStatus;
    
    // Forecast
    private BudgetForecast forecast;
    
    // Constructors
    public SODashboardBudgetAnalysisDTO() {
    }

    // Inner classes
    public static class HierarchyBudgetBreakdown {
        private Integer level;
        private String levelName;
        private BigDecimal budgeted;
        private BigDecimal actual;
        private BigDecimal variance;
        private BigDecimal variancePercentage;
        private Integer nodeCount;
        
        public HierarchyBudgetBreakdown() {
        }

        public Integer getLevel() {
            return level;
        }

        public void setLevel(Integer level) {
            this.level = level;
        }

        public String getLevelName() {
            return levelName;
        }

        public void setLevelName(String levelName) {
            this.levelName = levelName;
        }

        public BigDecimal getBudgeted() {
            return budgeted;
        }

        public void setBudgeted(BigDecimal budgeted) {
            this.budgeted = budgeted;
        }

        public BigDecimal getActual() {
            return actual;
        }

        public void setActual(BigDecimal actual) {
            this.actual = actual;
        }

        public BigDecimal getVariance() {
            return variance;
        }

        public void setVariance(BigDecimal variance) {
            this.variance = variance;
        }

        public BigDecimal getVariancePercentage() {
            return variancePercentage;
        }

        public void setVariancePercentage(BigDecimal variancePercentage) {
            this.variancePercentage = variancePercentage;
        }

        public Integer getNodeCount() {
            return nodeCount;
        }

        public void setNodeCount(Integer nodeCount) {
            this.nodeCount = nodeCount;
        }
    }
    
    public static class NodeTypeBudgetBreakdown {
        private String nodeType;
        private BigDecimal budgeted;
        private BigDecimal actual;
        private BigDecimal variance;
        private BigDecimal variancePercentage;
        private Integer nodeCount;
        
        public NodeTypeBudgetBreakdown() {
        }

        public String getNodeType() {
            return nodeType;
        }

        public void setNodeType(String nodeType) {
            this.nodeType = nodeType;
        }

        public BigDecimal getBudgeted() {
            return budgeted;
        }

        public void setBudgeted(BigDecimal budgeted) {
            this.budgeted = budgeted;
        }

        public BigDecimal getActual() {
            return actual;
        }

        public void setActual(BigDecimal actual) {
            this.actual = actual;
        }

        public BigDecimal getVariance() {
            return variance;
        }

        public void setVariance(BigDecimal variance) {
            this.variance = variance;
        }

        public BigDecimal getVariancePercentage() {
            return variancePercentage;
        }

        public void setVariancePercentage(BigDecimal variancePercentage) {
            this.variancePercentage = variancePercentage;
        }

        public Integer getNodeCount() {
            return nodeCount;
        }

        public void setNodeCount(Integer nodeCount) {
            this.nodeCount = nodeCount;
        }
    }
    
    public static class BudgetVarianceNode {
        private String nodeId;
        private String nodeName;
        private String nodePath; // Breadcrumb
        private BigDecimal budgeted;
        private BigDecimal actual;
        private BigDecimal variance;
        private BigDecimal variancePercentage;
        private String status;
        private BigDecimal progress;
        
        public BudgetVarianceNode() {
        }

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(String nodeId) {
            this.nodeId = nodeId;
        }

        public String getNodeName() {
            return nodeName;
        }

        public void setNodeName(String nodeName) {
            this.nodeName = nodeName;
        }

        public String getNodePath() {
            return nodePath;
        }

        public void setNodePath(String nodePath) {
            this.nodePath = nodePath;
        }

        public BigDecimal getBudgeted() {
            return budgeted;
        }

        public void setBudgeted(BigDecimal budgeted) {
            this.budgeted = budgeted;
        }

        public BigDecimal getActual() {
            return actual;
        }

        public void setActual(BigDecimal actual) {
            this.actual = actual;
        }

        public BigDecimal getVariance() {
            return variance;
        }

        public void setVariance(BigDecimal variance) {
            this.variance = variance;
        }

        public BigDecimal getVariancePercentage() {
            return variancePercentage;
        }

        public void setVariancePercentage(BigDecimal variancePercentage) {
            this.variancePercentage = variancePercentage;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public BigDecimal getProgress() {
            return progress;
        }

        public void setProgress(BigDecimal progress) {
            this.progress = progress;
        }
    }
    
    public static class SpendingTrendData {
        private String date; // yyyy-MM-dd
        private BigDecimal plannedSpend;
        private BigDecimal actualSpend;
        private BigDecimal cumulativePlanned;
        private BigDecimal cumulativeActual;
        
        public SpendingTrendData() {
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public BigDecimal getPlannedSpend() {
            return plannedSpend;
        }

        public void setPlannedSpend(BigDecimal plannedSpend) {
            this.plannedSpend = plannedSpend;
        }

        public BigDecimal getActualSpend() {
            return actualSpend;
        }

        public void setActualSpend(BigDecimal actualSpend) {
            this.actualSpend = actualSpend;
        }

        public BigDecimal getCumulativePlanned() {
            return cumulativePlanned;
        }

        public void setCumulativePlanned(BigDecimal cumulativePlanned) {
            this.cumulativePlanned = cumulativePlanned;
        }

        public BigDecimal getCumulativeActual() {
            return cumulativeActual;
        }

        public void setCumulativeActual(BigDecimal cumulativeActual) {
            this.cumulativeActual = cumulativeActual;
        }
    }
    
    public static class BudgetByStatus {
        private BigDecimal completed;
        private BigDecimal inProgress;
        private BigDecimal notStarted;
        private BigDecimal onHold;
        
        public BudgetByStatus() {
        }

        public BigDecimal getCompleted() {
            return completed;
        }

        public void setCompleted(BigDecimal completed) {
            this.completed = completed;
        }

        public BigDecimal getInProgress() {
            return inProgress;
        }

        public void setInProgress(BigDecimal inProgress) {
            this.inProgress = inProgress;
        }

        public BigDecimal getNotStarted() {
            return notStarted;
        }

        public void setNotStarted(BigDecimal notStarted) {
            this.notStarted = notStarted;
        }

        public BigDecimal getOnHold() {
            return onHold;
        }

        public void setOnHold(BigDecimal onHold) {
            this.onHold = onHold;
        }
    }
    
    public static class BudgetForecast {
        private BigDecimal projectedFinalCost;
        private BigDecimal projectedVariance;
        private BigDecimal projectedVariancePercentage;
        private String forecastConfidence; // High, Medium, Low
        private String recommendedAction;
        
        public BudgetForecast() {
        }

        public BigDecimal getProjectedFinalCost() {
            return projectedFinalCost;
        }

        public void setProjectedFinalCost(BigDecimal projectedFinalCost) {
            this.projectedFinalCost = projectedFinalCost;
        }

        public BigDecimal getProjectedVariance() {
            return projectedVariance;
        }

        public void setProjectedVariance(BigDecimal projectedVariance) {
            this.projectedVariance = projectedVariance;
        }

        public BigDecimal getProjectedVariancePercentage() {
            return projectedVariancePercentage;
        }

        public void setProjectedVariancePercentage(BigDecimal projectedVariancePercentage) {
            this.projectedVariancePercentage = projectedVariancePercentage;
        }

        public String getForecastConfidence() {
            return forecastConfidence;
        }

        public void setForecastConfidence(String forecastConfidence) {
            this.forecastConfidence = forecastConfidence;
        }

        public String getRecommendedAction() {
            return recommendedAction;
        }

        public void setRecommendedAction(String recommendedAction) {
            this.recommendedAction = recommendedAction;
        }
    }

    // Getters and Setters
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

    public BigDecimal getTotalVariance() {
        return totalVariance;
    }

    public void setTotalVariance(BigDecimal totalVariance) {
        this.totalVariance = totalVariance;
    }

    public BigDecimal getVariancePercentage() {
        return variancePercentage;
    }

    public void setVariancePercentage(BigDecimal variancePercentage) {
        this.variancePercentage = variancePercentage;
    }

    public BigDecimal getRemainingBudget() {
        return remainingBudget;
    }

    public void setRemainingBudget(BigDecimal remainingBudget) {
        this.remainingBudget = remainingBudget;
    }

    public String getBudgetStatus() {
        return budgetStatus;
    }

    public void setBudgetStatus(String budgetStatus) {
        this.budgetStatus = budgetStatus;
    }

    public List<HierarchyBudgetBreakdown> getHierarchyBudgetBreakdown() {
        return hierarchyBudgetBreakdown;
    }

    public void setHierarchyBudgetBreakdown(List<HierarchyBudgetBreakdown> hierarchyBudgetBreakdown) {
        this.hierarchyBudgetBreakdown = hierarchyBudgetBreakdown;
    }

    public List<NodeTypeBudgetBreakdown> getNodeTypeBudgetBreakdown() {
        return nodeTypeBudgetBreakdown;
    }

    public void setNodeTypeBudgetBreakdown(List<NodeTypeBudgetBreakdown> nodeTypeBudgetBreakdown) {
        this.nodeTypeBudgetBreakdown = nodeTypeBudgetBreakdown;
    }

    public List<BudgetVarianceNode> getOverBudgetNodes() {
        return overBudgetNodes;
    }

    public void setOverBudgetNodes(List<BudgetVarianceNode> overBudgetNodes) {
        this.overBudgetNodes = overBudgetNodes;
    }

    public List<BudgetVarianceNode> getUnderBudgetNodes() {
        return underBudgetNodes;
    }

    public void setUnderBudgetNodes(List<BudgetVarianceNode> underBudgetNodes) {
        this.underBudgetNodes = underBudgetNodes;
    }

    public List<BudgetVarianceNode> getCriticalOverBudgetNodes() {
        return criticalOverBudgetNodes;
    }

    public void setCriticalOverBudgetNodes(List<BudgetVarianceNode> criticalOverBudgetNodes) {
        this.criticalOverBudgetNodes = criticalOverBudgetNodes;
    }

    public List<SpendingTrendData> getSpendingTrend() {
        return spendingTrend;
    }

    public void setSpendingTrend(List<SpendingTrendData> spendingTrend) {
        this.spendingTrend = spendingTrend;
    }

    public BudgetByStatus getBudgetByStatus() {
        return budgetByStatus;
    }

    public void setBudgetByStatus(BudgetByStatus budgetByStatus) {
        this.budgetByStatus = budgetByStatus;
    }

    public BudgetForecast getForecast() {
        return forecast;
    }

    public void setForecast(BudgetForecast forecast) {
        this.forecast = forecast;
    }
}
