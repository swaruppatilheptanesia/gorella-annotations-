package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IntegrationIssueDTO {
    private String integrationName;
    private String integrationType;
    private String status; // DOWN, DEGRADED, ERROR
    private LocalDateTime lastSuccessTime;
    private Integer failureCount;
    private String errorMessage;
    private String endpoint;
    private Long responseTime;
    private String recommendation;
    
    // Getters and Setters
    public String getIntegrationName() {
        return integrationName;
    }
    
    public void setIntegrationName(String integrationName) {
        this.integrationName = integrationName;
    }
    
    public String getIntegrationType() {
        return integrationType;
    }
    
    public void setIntegrationType(String integrationType) {
        this.integrationType = integrationType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getLastSuccessTime() {
        return lastSuccessTime;
    }
    
    public void setLastSuccessTime(LocalDateTime lastSuccessTime) {
        this.lastSuccessTime = lastSuccessTime;
    }
    
    public Integer getFailureCount() {
        return failureCount;
    }
    
    public void setFailureCount(Integer failureCount) {
        this.failureCount = failureCount;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public String getEndpoint() {
        return endpoint;
    }
    
    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }
    
    public Long getResponseTime() {
        return responseTime;
    }
    
    public void setResponseTime(Long responseTime) {
        this.responseTime = responseTime;
    }
    
    public String getRecommendation() {
        return recommendation;
    }
    
    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }
}