package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RFQSearchRequest {
    
    private String projectNodeId;
    private String rfqStatus;
    private String approvalStatus;
    private String evaluationStatus;
    private String sourceIndentId;
    private LocalDate startDate;
    private LocalDate endDate;
    
    // Constructors
    public RFQSearchRequest() {
    }
    
    // Getters and Setters
    public String getTreeNodeId() {
        return projectNodeId;
    }
    
    public void setTreeNodeId(String projectNodeId) {
        this.projectNodeId = projectNodeId;
    }
    
    public String getRfqStatus() {
        return rfqStatus;
    }
    
    public void setRfqStatus(String rfqStatus) {
        this.rfqStatus = rfqStatus;
    }
    
    public String getApprovalStatus() {
        return approvalStatus;
    }
    
    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
    
    public String getEvaluationStatus() {
        return evaluationStatus;
    }
    
    public void setEvaluationStatus(String evaluationStatus) {
        this.evaluationStatus = evaluationStatus;
    }
    
    public String getSourceIndentId() {
        return sourceIndentId;
    }
    
    public void setSourceIndentId(String sourceIndentId) {
        this.sourceIndentId = sourceIndentId;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}