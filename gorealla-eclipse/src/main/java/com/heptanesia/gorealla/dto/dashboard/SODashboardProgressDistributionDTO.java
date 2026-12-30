package com.heptanesia.gorealla.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * DTO for Site Operations Dashboard Progress Distribution
 * Shows progress breakdown by hierarchy levels and status
 */
public class SODashboardProgressDistributionDTO {
    
    // Overall distribution
    private Map<String, Integer> statusDistribution; // Status -> Count
    private Map<String, BigDecimal> statusProgressPercentage; // Status -> Average Progress %
    
    // Hierarchy level breakdown
    private List<HierarchyLevelProgress> hierarchyLevelProgress;
    
    // Node type breakdown
    private Map<Object, Integer> nodeTypeDistribution; // NodeType -> Count
    
    // Progress ranges
    private ProgressRangeBreakdown progressRanges;
    
    // Trend data (for charts)
    private List<ProgressTrendData> progressTrendOverTime;
    
    // Constructors
    public SODashboardProgressDistributionDTO() {
    }

    // Inner classes
    public static class HierarchyLevelProgress {
        private Integer level;
        private String levelName; // L1, L2, L3, etc.
        private Integer totalNodes;
        private Integer completedNodes;
        private Integer inProgressNodes;
        private Integer notStartedNodes;
        private Integer onHoldNodes;
        private BigDecimal averageProgress;
        
        public HierarchyLevelProgress() {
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

        public Integer getTotalNodes() {
            return totalNodes;
        }

        public void setTotalNodes(Integer totalNodes) {
            this.totalNodes = totalNodes;
        }

        public Integer getCompletedNodes() {
            return completedNodes;
        }

        public void setCompletedNodes(Integer completedNodes) {
            this.completedNodes = completedNodes;
        }

        public Integer getInProgressNodes() {
            return inProgressNodes;
        }

        public void setInProgressNodes(Integer inProgressNodes) {
            this.inProgressNodes = inProgressNodes;
        }

        public Integer getNotStartedNodes() {
            return notStartedNodes;
        }

        public void setNotStartedNodes(Integer notStartedNodes) {
            this.notStartedNodes = notStartedNodes;
        }

        public Integer getOnHoldNodes() {
            return onHoldNodes;
        }

        public void setOnHoldNodes(Integer onHoldNodes) {
            this.onHoldNodes = onHoldNodes;
        }

        public BigDecimal getAverageProgress() {
            return averageProgress;
        }

        public void setAverageProgress(BigDecimal averageProgress) {
            this.averageProgress = averageProgress;
        }
    }
    
    public static class ProgressRangeBreakdown {
        private Integer range0to25; // 0-25%
        private Integer range26to50; // 26-50%
        private Integer range51to75; // 51-75%
        private Integer range76to99; // 76-99%
        private Integer range100; // 100%
        
        public ProgressRangeBreakdown() {
        }

        public Integer getRange0to25() {
            return range0to25;
        }

        public void setRange0to25(Integer range0to25) {
            this.range0to25 = range0to25;
        }

        public Integer getRange26to50() {
            return range26to50;
        }

        public void setRange26to50(Integer range26to50) {
            this.range26to50 = range26to50;
        }

        public Integer getRange51to75() {
            return range51to75;
        }

        public void setRange51to75(Integer range51to75) {
            this.range51to75 = range51to75;
        }

        public Integer getRange76to99() {
            return range76to99;
        }

        public void setRange76to99(Integer range76to99) {
            this.range76to99 = range76to99;
        }

        public Integer getRange100() {
            return range100;
        }

        public void setRange100(Integer range100) {
            this.range100 = range100;
        }
    }
    
    public static class ProgressTrendData {
        private String date; // yyyy-MM-dd
        private BigDecimal averageProgress;
        private Integer completedNodes;
        private Integer totalNodes;
        
        public ProgressTrendData() {
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public BigDecimal getAverageProgress() {
            return averageProgress;
        }

        public void setAverageProgress(BigDecimal averageProgress) {
            this.averageProgress = averageProgress;
        }

        public Integer getCompletedNodes() {
            return completedNodes;
        }

        public void setCompletedNodes(Integer completedNodes) {
            this.completedNodes = completedNodes;
        }

        public Integer getTotalNodes() {
            return totalNodes;
        }

        public void setTotalNodes(Integer totalNodes) {
            this.totalNodes = totalNodes;
        }
    }

    // Getters and Setters
    public Map<String, Integer> getStatusDistribution() {
        return statusDistribution;
    }

    public void setStatusDistribution(Map<String, Integer> statusDistribution) {
        this.statusDistribution = statusDistribution;
    }

    public Map<String, BigDecimal> getStatusProgressPercentage() {
        return statusProgressPercentage;
    }

    public void setStatusProgressPercentage(Map<String, BigDecimal> statusProgressPercentage) {
        this.statusProgressPercentage = statusProgressPercentage;
    }

    public List<HierarchyLevelProgress> getHierarchyLevelProgress() {
        return hierarchyLevelProgress;
    }

    public void setHierarchyLevelProgress(List<HierarchyLevelProgress> hierarchyLevelProgress) {
        this.hierarchyLevelProgress = hierarchyLevelProgress;
    }

    public Map<Object, Integer> getNodeTypeDistribution() {
        return nodeTypeDistribution;
    }

    public void setNodeTypeDistribution(Map<Object, Integer> nodeTypeDistribution) {
        this.nodeTypeDistribution = nodeTypeDistribution;
    }

    public ProgressRangeBreakdown getProgressRanges() {
        return progressRanges;
    }

    public void setProgressRanges(ProgressRangeBreakdown progressRanges) {
        this.progressRanges = progressRanges;
    }

    public List<ProgressTrendData> getProgressTrendOverTime() {
        return progressTrendOverTime;
    }

    public void setProgressTrendOverTime(List<ProgressTrendData> progressTrendOverTime) {
        this.progressTrendOverTime = progressTrendOverTime;
    }
}
