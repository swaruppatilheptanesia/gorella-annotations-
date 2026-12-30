package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class HealthCheckDTO {
    private String healthCheckId;
    private LocalDateTime checkTimestamp;
    private String overallStatus; // HEALTHY, WARNING, CRITICAL
    private Integer healthScore; // 0-100
    
    // System Health
    private String systemStatus;
    private String databaseStatus;
    private String fileStorageStatus;
    private Long responseTime;
    private Double cpuUsage;
    private Double memoryUsage;
    private Long diskSpace;
    
    // Data Health
    private Integer dataQualityScore;
    private Integer missingDataCount;
    private Integer duplicateDataCount;
    private Integer inconsistentDataCount;
    private List<DataIssueDTO> dataIssues;
    
    // Process Health
    private Integer stuckProcesses;
    private Integer failedJobs;
    private List<ProcessIssueDTO> processIssues;
    
    // Integration Health
    private Map<String, String> integrationStatus;
    private List<IntegrationIssueDTO> integrationIssues;
    
    // Performance Metrics
    private Double averageResponseTime;
    private Integer slowQueries;
    private Integer errorRate;
    
    // Recommendations
    private List<String> criticalIssues;
    private List<String> warnings;
    private List<String> recommendations;
    
    // Getters and Setters
    public String getHealthCheckId() {
        return healthCheckId;
    }
    
    public void setHealthCheckId(String healthCheckId) {
        this.healthCheckId = healthCheckId;
    }
    
    public LocalDateTime getCheckTimestamp() {
        return checkTimestamp;
    }
    
    public void setCheckTimestamp(LocalDateTime checkTimestamp) {
        this.checkTimestamp = checkTimestamp;
    }
    
    public String getOverallStatus() {
        return overallStatus;
    }
    
    public void setOverallStatus(String overallStatus) {
        this.overallStatus = overallStatus;
    }
    
    public Integer getHealthScore() {
        return healthScore;
    }
    
    public void setHealthScore(Integer healthScore) {
        this.healthScore = healthScore;
    }
    
    public String getSystemStatus() {
        return systemStatus;
    }
    
    public void setSystemStatus(String systemStatus) {
        this.systemStatus = systemStatus;
    }
    
    public String getDatabaseStatus() {
        return databaseStatus;
    }
    
    public void setDatabaseStatus(String databaseStatus) {
        this.databaseStatus = databaseStatus;
    }
    
    public String getFileStorageStatus() {
        return fileStorageStatus;
    }
    
    public void setFileStorageStatus(String fileStorageStatus) {
        this.fileStorageStatus = fileStorageStatus;
    }
    
    public Long getResponseTime() {
        return responseTime;
    }
    
    public void setResponseTime(Long responseTime) {
        this.responseTime = responseTime;
    }
    
    public Double getCpuUsage() {
        return cpuUsage;
    }
    
    public void setCpuUsage(Double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }
    
    public Double getMemoryUsage() {
        return memoryUsage;
    }
    
    public void setMemoryUsage(Double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }
    
    public Long getDiskSpace() {
        return diskSpace;
    }
    
    public void setDiskSpace(Long diskSpace) {
        this.diskSpace = diskSpace;
    }
    
    public Integer getDataQualityScore() {
        return dataQualityScore;
    }
    
    public void setDataQualityScore(Integer dataQualityScore) {
        this.dataQualityScore = dataQualityScore;
    }
    
    public Integer getMissingDataCount() {
        return missingDataCount;
    }
    
    public void setMissingDataCount(Integer missingDataCount) {
        this.missingDataCount = missingDataCount;
    }
    
    public Integer getDuplicateDataCount() {
        return duplicateDataCount;
    }
    
    public void setDuplicateDataCount(Integer duplicateDataCount) {
        this.duplicateDataCount = duplicateDataCount;
    }
    
    public Integer getInconsistentDataCount() {
        return inconsistentDataCount;
    }
    
    public void setInconsistentDataCount(Integer inconsistentDataCount) {
        this.inconsistentDataCount = inconsistentDataCount;
    }
    
    public List<DataIssueDTO> getDataIssues() {
        return dataIssues;
    }
    
    public void setDataIssues(List<DataIssueDTO> dataIssues) {
        this.dataIssues = dataIssues;
    }
    
    public Integer getStuckProcesses() {
        return stuckProcesses;
    }
    
    public void setStuckProcesses(Integer stuckProcesses) {
        this.stuckProcesses = stuckProcesses;
    }
    
    public Integer getFailedJobs() {
        return failedJobs;
    }
    
    public void setFailedJobs(Integer failedJobs) {
        this.failedJobs = failedJobs;
    }
    
    public List<ProcessIssueDTO> getProcessIssues() {
        return processIssues;
    }
    
    public void setProcessIssues(List<ProcessIssueDTO> processIssues) {
        this.processIssues = processIssues;
    }
    
    public Map<String, String> getIntegrationStatus() {
        return integrationStatus;
    }
    
    public void setIntegrationStatus(Map<String, String> integrationStatus) {
        this.integrationStatus = integrationStatus;
    }
    
    public List<IntegrationIssueDTO> getIntegrationIssues() {
        return integrationIssues;
    }
    
    public void setIntegrationIssues(List<IntegrationIssueDTO> integrationIssues) {
        this.integrationIssues = integrationIssues;
    }
    
    public Double getAverageResponseTime() {
        return averageResponseTime;
    }
    
    public void setAverageResponseTime(Double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }
    
    public Integer getSlowQueries() {
        return slowQueries;
    }
    
    public void setSlowQueries(Integer slowQueries) {
        this.slowQueries = slowQueries;
    }
    
    public Integer getErrorRate() {
        return errorRate;
    }
    
    public void setErrorRate(Integer errorRate) {
        this.errorRate = errorRate;
    }
    
    public List<String> getCriticalIssues() {
        return criticalIssues;
    }
    
    public void setCriticalIssues(List<String> criticalIssues) {
        this.criticalIssues = criticalIssues;
    }
    
    public List<String> getWarnings() {
        return warnings;
    }
    
    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }
    
    public List<String> getRecommendations() {
        return recommendations;
    }
    
    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }
}