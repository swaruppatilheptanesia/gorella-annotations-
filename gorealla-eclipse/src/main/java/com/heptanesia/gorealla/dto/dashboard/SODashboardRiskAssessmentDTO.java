package com.heptanesia.gorealla.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for Site Operations Dashboard Risk Assessment
 * Contains calculated risk metrics and risk breakdown
 */
public class SODashboardRiskAssessmentDTO {
    
    // Overall risk summary
    private String overallRiskLevel; // Low, Medium, High, Critical
    private BigDecimal overallRiskScore; // 0-100
    
    // Risk breakdown by category
    private RiskCategoryBreakdown scheduleRisk;
    private RiskCategoryBreakdown budgetRisk;
    private RiskCategoryBreakdown qualityRisk;
    private RiskCategoryBreakdown resourceRisk;
    
    // Risk distribution
    private RiskDistribution riskDistribution;
    
    // Top risk nodes
    private List<RiskNode> criticalRiskNodes;
    private List<RiskNode> highRiskNodes;
    
    // Risk trends
    private List<RiskTrendData> riskTrendOverTime;
    
    // Mitigation recommendations
    private List<String> recommendations;
    
    // Constructors
    public SODashboardRiskAssessmentDTO() {
    }

    // Inner classes
    public static class RiskCategoryBreakdown {
        private String category; // Schedule, Budget, Quality, Resource
        private String riskLevel; // Low, Medium, High, Critical
        private BigDecimal riskScore; // 0-100
        private Integer affectedNodes;
        private String primaryConcern;
        private List<String> riskIndicators;
        
        public RiskCategoryBreakdown() {
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getRiskLevel() {
            return riskLevel;
        }

        public void setRiskLevel(String riskLevel) {
            this.riskLevel = riskLevel;
        }

        public BigDecimal getRiskScore() {
            return riskScore;
        }

        public void setRiskScore(BigDecimal riskScore) {
            this.riskScore = riskScore;
        }

        public Integer getAffectedNodes() {
            return affectedNodes;
        }

        public void setAffectedNodes(Integer affectedNodes) {
            this.affectedNodes = affectedNodes;
        }

        public String getPrimaryConcern() {
            return primaryConcern;
        }

        public void setPrimaryConcern(String primaryConcern) {
            this.primaryConcern = primaryConcern;
        }

        public List<String> getRiskIndicators() {
            return riskIndicators;
        }

        public void setRiskIndicators(List<String> riskIndicators) {
            this.riskIndicators = riskIndicators;
        }
    }
    
    public static class RiskDistribution {
        private Integer criticalRiskNodes;
        private Integer highRiskNodes;
        private Integer mediumRiskNodes;
        private Integer lowRiskNodes;
        private Integer noRiskNodes;
        
        public RiskDistribution() {
        }

        public Integer getCriticalRiskNodes() {
            return criticalRiskNodes;
        }

        public void setCriticalRiskNodes(Integer criticalRiskNodes) {
            this.criticalRiskNodes = criticalRiskNodes;
        }

        public Integer getHighRiskNodes() {
            return highRiskNodes;
        }

        public void setHighRiskNodes(Integer highRiskNodes) {
            this.highRiskNodes = highRiskNodes;
        }

        public Integer getMediumRiskNodes() {
            return mediumRiskNodes;
        }

        public void setMediumRiskNodes(Integer mediumRiskNodes) {
            this.mediumRiskNodes = mediumRiskNodes;
        }

        public Integer getLowRiskNodes() {
            return lowRiskNodes;
        }

        public void setLowRiskNodes(Integer lowRiskNodes) {
            this.lowRiskNodes = lowRiskNodes;
        }

        public Integer getNoRiskNodes() {
            return noRiskNodes;
        }

        public void setNoRiskNodes(Integer noRiskNodes) {
            this.noRiskNodes = noRiskNodes;
        }
    }
    
    public static class RiskNode {
        private String nodeId;
        private String nodeName;
        private String nodePath;
        private String riskLevel;
        private BigDecimal riskScore;
        private List<String> riskFactors;
        private String primaryRiskCategory;
        private String recommendedAction;
        
        public RiskNode() {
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

        public String getRiskLevel() {
            return riskLevel;
        }

        public void setRiskLevel(String riskLevel) {
            this.riskLevel = riskLevel;
        }

        public BigDecimal getRiskScore() {
            return riskScore;
        }

        public void setRiskScore(BigDecimal riskScore) {
            this.riskScore = riskScore;
        }

        public List<String> getRiskFactors() {
            return riskFactors;
        }

        public void setRiskFactors(List<String> riskFactors) {
            this.riskFactors = riskFactors;
        }

        public String getPrimaryRiskCategory() {
            return primaryRiskCategory;
        }

        public void setPrimaryRiskCategory(String primaryRiskCategory) {
            this.primaryRiskCategory = primaryRiskCategory;
        }

        public String getRecommendedAction() {
            return recommendedAction;
        }

        public void setRecommendedAction(String recommendedAction) {
            this.recommendedAction = recommendedAction;
        }
    }
    
    public static class RiskTrendData {
        private String date; // yyyy-MM-dd
        private BigDecimal averageRiskScore;
        private Integer criticalNodes;
        private Integer highRiskNodes;
        
        public RiskTrendData() {
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public BigDecimal getAverageRiskScore() {
            return averageRiskScore;
        }

        public void setAverageRiskScore(BigDecimal averageRiskScore) {
            this.averageRiskScore = averageRiskScore;
        }

        public Integer getCriticalNodes() {
            return criticalNodes;
        }

        public void setCriticalNodes(Integer criticalNodes) {
            this.criticalNodes = criticalNodes;
        }

        public Integer getHighRiskNodes() {
            return highRiskNodes;
        }

        public void setHighRiskNodes(Integer highRiskNodes) {
            this.highRiskNodes = highRiskNodes;
        }
    }

    // Getters and Setters
    public String getOverallRiskLevel() {
        return overallRiskLevel;
    }

    public void setOverallRiskLevel(String overallRiskLevel) {
        this.overallRiskLevel = overallRiskLevel;
    }

    public BigDecimal getOverallRiskScore() {
        return overallRiskScore;
    }

    public void setOverallRiskScore(BigDecimal overallRiskScore) {
        this.overallRiskScore = overallRiskScore;
    }

    public RiskCategoryBreakdown getScheduleRisk() {
        return scheduleRisk;
    }

    public void setScheduleRisk(RiskCategoryBreakdown scheduleRisk) {
        this.scheduleRisk = scheduleRisk;
    }

    public RiskCategoryBreakdown getBudgetRisk() {
        return budgetRisk;
    }

    public void setBudgetRisk(RiskCategoryBreakdown budgetRisk) {
        this.budgetRisk = budgetRisk;
    }

    public RiskCategoryBreakdown getQualityRisk() {
        return qualityRisk;
    }

    public void setQualityRisk(RiskCategoryBreakdown qualityRisk) {
        this.qualityRisk = qualityRisk;
    }

    public RiskCategoryBreakdown getResourceRisk() {
        return resourceRisk;
    }

    public void setResourceRisk(RiskCategoryBreakdown resourceRisk) {
        this.resourceRisk = resourceRisk;
    }

    public RiskDistribution getRiskDistribution() {
        return riskDistribution;
    }

    public void setRiskDistribution(RiskDistribution riskDistribution) {
        this.riskDistribution = riskDistribution;
    }

    public List<RiskNode> getCriticalRiskNodes() {
        return criticalRiskNodes;
    }

    public void setCriticalRiskNodes(List<RiskNode> criticalRiskNodes) {
        this.criticalRiskNodes = criticalRiskNodes;
    }

    public List<RiskNode> getHighRiskNodes() {
        return highRiskNodes;
    }

    public void setHighRiskNodes(List<RiskNode> highRiskNodes) {
        this.highRiskNodes = highRiskNodes;
    }

    public List<RiskTrendData> getRiskTrendOverTime() {
        return riskTrendOverTime;
    }

    public void setRiskTrendOverTime(List<RiskTrendData> riskTrendOverTime) {
        this.riskTrendOverTime = riskTrendOverTime;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }
}
