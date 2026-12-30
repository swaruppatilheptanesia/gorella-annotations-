package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IndentSearchRequest {
    
    private String projectNodeId;
    private String indentStatus;
    private String approvalStatus;
    private String procurementStatus;
    private String priority;
    private Boolean isUrgent;
    private String requestedById;
    private String locationId;
    private String budgetCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate requiredByStartDate;
    private LocalDate requiredByEndDate;
    
    // Constructors
    public IndentSearchRequest() {
    }
    
    // Getters and Setters
    public String getTreeNodeId() {
        return projectNodeId;
    }
    
    public void setTreeNodeId(String projectNodeId) {
        this.projectNodeId = projectNodeId;
    }
    
    public String getIndentStatus() {
        return indentStatus;
    }
    
    public void setIndentStatus(String indentStatus) {
        this.indentStatus = indentStatus;
    }
    
    public String getApprovalStatus() {
        return approvalStatus;
    }
    
    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
    
    public String getProcurementStatus() {
        return procurementStatus;
    }
    
    public void setProcurementStatus(String procurementStatus) {
        this.procurementStatus = procurementStatus;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public Boolean getIsUrgent() {
        return isUrgent;
    }
    
    public void setIsUrgent(Boolean isUrgent) {
        this.isUrgent = isUrgent;
    }
    
    public String getRequestedById() {
        return requestedById;
    }
    
    public void setRequestedById(String requestedById) {
        this.requestedById = requestedById;
    }
    
    public String getLocationId() {
        return locationId;
    }
    
    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }
    
    public String getBudgetCode() {
        return budgetCode;
    }
    
    public void setBudgetCode(String budgetCode) {
        this.budgetCode = budgetCode;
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
    
    public LocalDate getRequiredByStartDate() {
        return requiredByStartDate;
    }
    
    public void setRequiredByStartDate(LocalDate requiredByStartDate) {
        this.requiredByStartDate = requiredByStartDate;
    }
    
    public LocalDate getRequiredByEndDate() {
        return requiredByEndDate;
    }
    
    public void setRequiredByEndDate(LocalDate requiredByEndDate) {
        this.requiredByEndDate = requiredByEndDate;
    }
}