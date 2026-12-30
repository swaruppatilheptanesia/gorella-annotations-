package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RiskFactorDTO {
    private String factorName;
    private String category; // SCHEDULE, COST, RESOURCE, QUALITY
    private BigDecimal probability; // 0-100
    private BigDecimal impact; // 0-100
    private BigDecimal riskScore; // probability * impact
    private String description;
    private String mitigation;
    
    // Getters and Setters
    public String getFactorName() {
        return factorName;
    }
    
    public void setFactorName(String factorName) {
        this.factorName = factorName;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public BigDecimal getProbability() {
        return probability;
    }
    
    public void setProbability(BigDecimal probability) {
        this.probability = probability;
    }
    
    public BigDecimal getImpact() {
        return impact;
    }
    
    public void setImpact(BigDecimal impact) {
        this.impact = impact;
    }
    
    public BigDecimal getRiskScore() {
        return riskScore;
    }
    
    public void setRiskScore(BigDecimal riskScore) {
        this.riskScore = riskScore;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getMitigation() {
        return mitigation;
    }
    
    public void setMitigation(String mitigation) {
        this.mitigation = mitigation;
    }
}