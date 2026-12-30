package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IndentReportRequest {
    
    private String projectNodeId;
    private List<String> indentStatuses;
    private List<String> approvalStatuses;
    private List<String> procurementStatuses;
    private List<String> priorities;
    private Boolean isUrgent;
    private String requestedById;
    private String locationId;
    private String budgetCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate requiredByStartDate;
    private LocalDate requiredByEndDate;
    private String reportType; // Summary, Detailed, Items, Vendors
    private String exportFormat; // PDF, Excel, CSV
    private Boolean includeItems;
    private Boolean includeApprovalHistory;
    
    // Constructors
    public IndentReportRequest() {
    }
    
    // Getters and Setters
    public String getTreeNodeId() {
        return projectNodeId;
    }
    
    public void setTreeNodeId(String projectNodeId) {
        this.projectNodeId = projectNodeId;
    }
    
    public List<String> getIndentStatuses() {
        return indentStatuses;
    }
    
    public void setIndentStatuses(List<String> indentStatuses) {
        this.indentStatuses = indentStatuses;
    }
    
    public List<String> getApprovalStatuses() {
        return approvalStatuses;
    }
    
    public void setApprovalStatuses(List<String> approvalStatuses) {
        this.approvalStatuses = approvalStatuses;
    }
    
    public List<String> getProcurementStatuses() {
        return procurementStatuses;
    }
    
    public void setProcurementStatuses(List<String> procurementStatuses) {
        this.procurementStatuses = procurementStatuses;
    }
    
    public List<String> getPriorities() {
        return priorities;
    }
    
    public void setPriorities(List<String> priorities) {
        this.priorities = priorities;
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
    
    public String getReportType() {
        return reportType;
    }
    
    public void setReportType(String reportType) {
        this.reportType = reportType;
    }
    
    public String getExportFormat() {
        return exportFormat;
    }
    
    public void setExportFormat(String exportFormat) {
        this.exportFormat = exportFormat;
    }
    
    public Boolean getIncludeItems() {
        return includeItems;
    }
    
    public void setIncludeItems(Boolean includeItems) {
        this.includeItems = includeItems;
    }
    
    public Boolean getIncludeApprovalHistory() {
        return includeApprovalHistory;
    }
    
    public void setIncludeApprovalHistory(Boolean includeApprovalHistory) {
        this.includeApprovalHistory = includeApprovalHistory;
    }
}