package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnomalyDTO {
    private String anomalyId;
    private String anomalyType; // COST_SPIKE, PROGRESS_SLOWDOWN, RESOURCE_OVERLOAD, etc.
    private String severity; // CRITICAL, HIGH, MEDIUM, LOW
    private String description;
    private String affectedEntity; // PROJECT, NODE, TASK, USER
    private String affectedEntityId;
    private String affectedEntityName;
    private BigDecimal deviationPercentage;
    private BigDecimal expectedValue;
    private BigDecimal actualValue;
    private LocalDateTime detectedAt;
    private String recommendation;
    private Boolean isResolved;
    private LocalDateTime resolvedAt;
    
    // Getters and Setters
    public String getAnomalyId() {
        return anomalyId;
    }
    
    public void setAnomalyId(String anomalyId) {
        this.anomalyId = anomalyId;
    }
    
    public String getAnomalyType() {
        return anomalyType;
    }
    
    public void setAnomalyType(String anomalyType) {
        this.anomalyType = anomalyType;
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
    
    public String getAffectedEntity() {
        return affectedEntity;
    }
    
    public void setAffectedEntity(String affectedEntity) {
        this.affectedEntity = affectedEntity;
    }
    
    public String getAffectedEntityId() {
        return affectedEntityId;
    }
    
    public void setAffectedEntityId(String affectedEntityId) {
        this.affectedEntityId = affectedEntityId;
    }
    
    public String getAffectedEntityName() {
        return affectedEntityName;
    }
    
    public void setAffectedEntityName(String affectedEntityName) {
        this.affectedEntityName = affectedEntityName;
    }
    
    public BigDecimal getDeviationPercentage() {
        return deviationPercentage;
    }
    
    public void setDeviationPercentage(BigDecimal deviationPercentage) {
        this.deviationPercentage = deviationPercentage;
    }
    
    public BigDecimal getExpectedValue() {
        return expectedValue;
    }
    
    public void setExpectedValue(BigDecimal expectedValue) {
        this.expectedValue = expectedValue;
    }
    
    public BigDecimal getActualValue() {
        return actualValue;
    }
    
    public void setActualValue(BigDecimal actualValue) {
        this.actualValue = actualValue;
    }
    
    public LocalDateTime getDetectedAt() {
        return detectedAt;
    }
    
    public void setDetectedAt(LocalDateTime detectedAt) {
        this.detectedAt = detectedAt;
    }
    
    public String getRecommendation() {
        return recommendation;
    }
    
    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }
    
    public Boolean getIsResolved() {
        return isResolved;
    }
    
    public void setIsResolved(Boolean isResolved) {
        this.isResolved = isResolved;
    }
    
    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }
    
    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}