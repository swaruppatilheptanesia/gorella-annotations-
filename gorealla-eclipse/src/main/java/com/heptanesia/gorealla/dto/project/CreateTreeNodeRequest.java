package com.heptanesia.gorealla.dto.project;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class CreateTreeNodeRequest {
    private String parentNodeId;
    
    @NotBlank(message = "Node type is required")
    private String nodeTypeId;
    
    private String treeCategoryId; // Required for root nodes
    
    @NotBlank(message = "Node name is required")
    @Size(max = 200, message = "Node name must not exceed 200 characters")
    private String nodeName;
    
    private String nodeDescription;
    private Integer nodeOrder;
    
    // Project-specific fields (for root nodes)
    private String projectType;
    private String projectManagerId;
    private String projectLocation;
    private String currency;
    
    // Dates and status
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String priority;
    
    // Financial
    private BigDecimal budgetAmount;
    
    // Custom properties
    private Map<String, Object> customProperties;
    
    // Getters and setters
    public String getParentNodeId() {
        return parentNodeId;
    }
    
    public void setParentNodeId(String parentNodeId) {
        this.parentNodeId = parentNodeId;
    }
    
    public String getNodeTypeId() {
        return nodeTypeId;
    }
    
    public void setNodeTypeId(String nodeTypeId) {
        this.nodeTypeId = nodeTypeId;
    }
    
    public String getTreeCategoryId() {
        return treeCategoryId;
    }
    
    public void setTreeCategoryId(String treeCategoryId) {
        this.treeCategoryId = treeCategoryId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
    
    public String getNodeDescription() {
        return nodeDescription;
    }
    
    public void setNodeDescription(String nodeDescription) {
        this.nodeDescription = nodeDescription;
    }
    
    public Integer getNodeOrder() {
        return nodeOrder;
    }
    
    public void setNodeOrder(Integer nodeOrder) {
        this.nodeOrder = nodeOrder;
    }
    
    public String getProjectType() {
        return projectType;
    }
    
    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }
    
    public String getProjectManagerId() {
        return projectManagerId;
    }
    
    public void setProjectManagerId(String projectManagerId) {
        this.projectManagerId = projectManagerId;
    }
    
    public String getProjectLocation() {
        return projectLocation;
    }
    
    public void setProjectLocation(String projectLocation) {
        this.projectLocation = projectLocation;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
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
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }
    
    public void setBudgetAmount(BigDecimal budgetAmount) {
        this.budgetAmount = budgetAmount;
    }
    
    public Map<String, Object> getCustomProperties() {
        return customProperties;
    }
    
    public void setCustomProperties(Map<String, Object> customProperties) {
        this.customProperties = customProperties;
    }
}