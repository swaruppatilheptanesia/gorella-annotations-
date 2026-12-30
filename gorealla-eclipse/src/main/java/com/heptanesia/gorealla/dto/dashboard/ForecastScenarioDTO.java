package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ForecastScenarioDTO {
    private String scenarioName;
    private BigDecimal probability;
    private LocalDate completionDate;
    private BigDecimal totalCost;
    private BigDecimal finalCompletion;
    private String assumptions;
    
    // Getters and Setters
    public String getScenarioName() {
        return scenarioName;
    }
    
    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }
    
    public BigDecimal getProbability() {
        return probability;
    }
    
    public void setProbability(BigDecimal probability) {
        this.probability = probability;
    }
    
    public LocalDate getCompletionDate() {
        return completionDate;
    }
    
    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }
    
    public BigDecimal getTotalCost() {
        return totalCost;
    }
    
    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }
    
    public BigDecimal getFinalCompletion() {
        return finalCompletion;
    }
    
    public void setFinalCompletion(BigDecimal finalCompletion) {
        this.finalCompletion = finalCompletion;
    }
    
    public String getAssumptions() {
        return assumptions;
    }
    
    public void setAssumptions(String assumptions) {
        this.assumptions = assumptions;
    }
}