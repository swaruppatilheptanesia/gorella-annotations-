package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RiskIndicatorDTO {
    private String riskType; // SCHEDULE, BUDGET, RESOURCE, QUALITY
    private String severity; // HIGH, MEDIUM, LOW
    private String description;
    private BigDecimal impactScore;
    private List<String> affectedNodes;
    private String recommendedAction;
    
    // Getters and Setters
    public String getRiskType() {
        return riskType;
    }
    
    public void setRiskType(String riskType) {
        this.riskType = riskType;
    }
    
    public String getSeverity() {
        return severity;
    }
    
    public void setSeverity(String severity) {
        this.severity = severity;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getImpactScore() {
        return impactScore;
    }
    
    public void setImpactScore(BigDecimal impactScore) {
        this.impactScore = impactScore;
    }
    
    public List<String> getAffectedNodes() {
        return affectedNodes;
    }
    
    public void setAffectedNodes(List<String> affectedNodes) {
        this.affectedNodes = affectedNodes;
    }
    
    public String getRecommendedAction() {
        return recommendedAction;
    }
    
    public void setRecommendedAction(String recommendedAction) {
        this.recommendedAction = recommendedAction;
    }
}