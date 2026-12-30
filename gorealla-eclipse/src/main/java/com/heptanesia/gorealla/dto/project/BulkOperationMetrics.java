package com.heptanesia.gorealla.dto.project;

public class BulkOperationMetrics {
    private String operationType;
    private Long startTime;
    private Long endTime;
    private Long durationMs;
    private Long memoryUsedMB;
    private Integer itemsProcessed;
    private Integer successCount;
    private Integer errorCount;
    
    // Getters and setters
    public String getOperationType() { return operationType; }
    public void setOperationType(String operationType) { this.operationType = operationType; }
    
    public Long getStartTime() { return startTime; }
    public void setStartTime(Long startTime) { this.startTime = startTime; }
    
    public Long getEndTime() { return endTime; }
    public void setEndTime(Long endTime) { this.endTime = endTime; }
    
    public Long getDurationMs() { return durationMs; }
    public void setDurationMs(Long durationMs) { this.durationMs = durationMs; }
    
    public Long getMemoryUsedMB() { return memoryUsedMB; }
    public void setMemoryUsedMB(Long memoryUsedMB) { this.memoryUsedMB = memoryUsedMB; }
    
    public Integer getItemsProcessed() { return itemsProcessed; }
    public void setItemsProcessed(Integer itemsProcessed) { this.itemsProcessed = itemsProcessed; }
    
    public Integer getSuccessCount() { return successCount; }
    public void setSuccessCount(Integer successCount) { this.successCount = successCount; }
    
    public Integer getErrorCount() { return errorCount; }
    public void setErrorCount(Integer errorCount) { this.errorCount = errorCount; }
}