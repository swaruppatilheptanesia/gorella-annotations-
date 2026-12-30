package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RFQReportRequest {
    
    private String projectNodeId;
    private List<String> rfqStatuses;
    private List<String> evaluationStatuses;
    private LocalDate startDate;
    private LocalDate endDate;
    private String groupBy; // project, status, month, etc.
    private Boolean includeItems;
    private Boolean includeVendors;
    
    // Constructors
    public RFQReportRequest() {
    }
    
    // Getters and Setters
    public String getTreeNodeId() {
        return projectNodeId;
    }
    
    public void setTreeNodeId(String projectNodeId) {
        this.projectNodeId = projectNodeId;
    }
    
    public List<String> getRfqStatuses() {
        return rfqStatuses;
    }
    
    public void setRfqStatuses(List<String> rfqStatuses) {
        this.rfqStatuses = rfqStatuses;
    }
    
    public List<String> getEvaluationStatuses() {
        return evaluationStatuses;
    }
    
    public void setEvaluationStatuses(List<String> evaluationStatuses) {
        this.evaluationStatuses = evaluationStatuses;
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
    
    public String getGroupBy() {
        return groupBy;
    }
    
    public void setGroupBy(String groupBy) {
        this.groupBy = groupBy;
    }
    
    public Boolean getIncludeItems() {
        return includeItems;
    }
    
    public void setIncludeItems(Boolean includeItems) {
        this.includeItems = includeItems;
    }
    
    public Boolean getIncludeVendors() {
        return includeVendors;
    }
    
    public void setIncludeVendors(Boolean includeVendors) {
        this.includeVendors = includeVendors;
    }
}