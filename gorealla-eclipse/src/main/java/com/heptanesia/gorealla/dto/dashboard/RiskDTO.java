package com.heptanesia.gorealla.dto.dashboard;

public class RiskDTO {
    private String riskId;
    private String riskCategory;
    private String description;
    private String probability;
    private String impact;
    private String mitigationPlan;
    
    // Getters and Setters
    public String getRiskId() {
        return riskId;
    }
    
    public void setRiskId(String riskId) {
        this.riskId = riskId;
    }
    
    public String getRiskCategory() {
        return riskCategory;
    }
    
    public void setRiskCategory(String riskCategory) {
        this.riskCategory = riskCategory;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getProbability() {
        return probability;
    }
    
    public void setProbability(String probability) {
        this.probability = probability;
    }
    
    public String getImpact() {
        return impact;
    }
    
    public void setImpact(String impact) {
        this.impact = impact;
    }
    
    public String getMitigationPlan() {
        return mitigationPlan;
    }
    
    public void setMitigationPlan(String mitigationPlan) {
        this.mitigationPlan = mitigationPlan;
    }
}