package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DelayedNodeDTO {
    private String nodeId;
    private String nodeName;
    private String nodeType;
    private LocalDate plannedEndDate;
    private LocalDate revisedEndDate;
    private Integer delayDays;
    private BigDecimal completionPercentage;
    private String currentStatus;
    private List<String> delayReasons;
    private String primaryCause;
    private String assignedTo;
    private BigDecimal impactCost;
    private List<String> affectedNodes;
    private String mitigationPlan;
    private String priority;
    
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
    
    public String getNodeType() {
        return nodeType;
    }
    
    public void setNodeType(String nodeType) {
        this.nodeType = nodeType;
    }
    
    public LocalDate getPlannedEndDate() {
        return plannedEndDate;
    }
    
    public void setPlannedEndDate(LocalDate plannedEndDate) {
        this.plannedEndDate = plannedEndDate;
    }
    
    public LocalDate getRevisedEndDate() {
        return revisedEndDate;
    }
    
    public void setRevisedEndDate(LocalDate revisedEndDate) {
        this.revisedEndDate = revisedEndDate;
    }
    
    public Integer getDelayDays() {
        return delayDays;
    }
    
    public void setDelayDays(Integer delayDays) {
        this.delayDays = delayDays;
    }
    
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public String getCurrentStatus() {
        return currentStatus;
    }
    
    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }
    
    public List<String> getDelayReasons() {
        return delayReasons;
    }
    
    public void setDelayReasons(List<String> delayReasons) {
        this.delayReasons = delayReasons;
    }
    
    public String getPrimaryCause() {
        return primaryCause;
    }
    
    public void setPrimaryCause(String primaryCause) {
        this.primaryCause = primaryCause;
    }
    
    public String getAssignedTo() {
        return assignedTo;
    }
    
    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }
    
    public BigDecimal getImpactCost() {
        return impactCost;
    }
    
    public void setImpactCost(BigDecimal impactCost) {
        this.impactCost = impactCost;
    }
    
    public List<String> getAffectedNodes() {
        return affectedNodes;
    }
    
    public void setAffectedNodes(List<String> affectedNodes) {
        this.affectedNodes = affectedNodes;
    }
    
    public String getMitigationPlan() {
        return mitigationPlan;
    }
    
    public void setMitigationPlan(String mitigationPlan) {
        this.mitigationPlan = mitigationPlan;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
}