package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportRequestDTO {
    private String reportType; // EXECUTIVE, DETAILED, SUMMARY, CUSTOM
    private String reportFormat; // PDF, EXCEL, CSV, JSON
    private LocalDate startDate;
    private LocalDate endDate;
    private List<String> projectIds;
    private List<String> nodeIds;
    private List<String> userIds;
    private List<String> metrics; // Specific metrics to include
    private Map<String, String> filters;
    private Boolean includeCharts;
    private Boolean includeDetails;
    private Boolean includeSummary;
    private String groupBy; // PROJECT, NODE, USER, DATE
    private String sortBy;
    private String sortOrder; // ASC, DESC
    private Map<String, Object> customParameters;
    
    // Getters and Setters
    public String getReportType() {
        return reportType;
    }
    
    public void setReportType(String reportType) {
        this.reportType = reportType;
    }
    
    public String getReportFormat() {
        return reportFormat;
    }
    
    public void setReportFormat(String reportFormat) {
        this.reportFormat = reportFormat;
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
    
    public List<String> getProjectIds() {
        return projectIds;
    }
    
    public void setProjectIds(List<String> projectIds) {
        this.projectIds = projectIds;
    }
    
    public List<String> getNodeIds() {
        return nodeIds;
    }
    
    public void setNodeIds(List<String> nodeIds) {
        this.nodeIds = nodeIds;
    }
    
    public List<String> getUserIds() {
        return userIds;
    }
    
    public void setUserIds(List<String> userIds) {
        this.userIds = userIds;
    }
    
    public List<String> getMetrics() {
        return metrics;
    }
    
    public void setMetrics(List<String> metrics) {
        this.metrics = metrics;
    }
    
    public Map<String, String> getFilters() {
        return filters;
    }
    
    public void setFilters(Map<String, String> filters) {
        this.filters = filters;
    }
    
    public Boolean getIncludeCharts() {
        return includeCharts;
    }
    
    public void setIncludeCharts(Boolean includeCharts) {
        this.includeCharts = includeCharts;
    }
    
    public Boolean getIncludeDetails() {
        return includeDetails;
    }
    
    public void setIncludeDetails(Boolean includeDetails) {
        this.includeDetails = includeDetails;
    }
    
    public Boolean getIncludeSummary() {
        return includeSummary;
    }
    
    public void setIncludeSummary(Boolean includeSummary) {
        this.includeSummary = includeSummary;
    }
    
    public String getGroupBy() {
        return groupBy;
    }
    
    public void setGroupBy(String groupBy) {
        this.groupBy = groupBy;
    }
    
    public String getSortBy() {
        return sortBy;
    }
    
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }
    
    public String getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public Map<String, Object> getCustomParameters() {
        return customParameters;
    }
    
    public void setCustomParameters(Map<String, Object> customParameters) {
        this.customParameters = customParameters;
    }
}