package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CriticalNodeDTO {
    private String nodeId;
    private String nodeName;
    private BigDecimal completionPercentage;
    private LocalDate plannedEndDate;
    private Integer daysRemaining;
    private Boolean isOnTrack;
    private List<String> blockingFactors;
    
    // Getters and Setters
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
    
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public LocalDate getPlannedEndDate() {
        return plannedEndDate;
    }
    
    public void setPlannedEndDate(LocalDate plannedEndDate) {
        this.plannedEndDate = plannedEndDate;
    }
    
    public Integer getDaysRemaining() {
        return daysRemaining;
    }
    
    public void setDaysRemaining(Integer daysRemaining) {
        this.daysRemaining = daysRemaining;
    }
    
    public Boolean getIsOnTrack() {
        return isOnTrack;
    }
    
    public void setIsOnTrack(Boolean isOnTrack) {
        this.isOnTrack = isOnTrack;
    }
    
    public List<String> getBlockingFactors() {
        return blockingFactors;
    }
    
    public void setBlockingFactors(List<String> blockingFactors) {
        this.blockingFactors = blockingFactors;
    }
}