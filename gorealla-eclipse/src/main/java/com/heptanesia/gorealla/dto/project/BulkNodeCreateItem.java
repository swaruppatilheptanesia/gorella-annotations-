package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkNodeCreateItem {
    
    @NotNull(message = "RecCode is required")
    private String recCode;
    
    @NotBlank(message = "Node name is required")
    @Size(max = 200, message = "Node name must not exceed 200 characters")
    private String nodeName;
    
    private String nodeDescription;
    private String parentNodeId;
    
    @NotNull(message = "Node type ID is required")
    private String nodeTypeId;
    
    private String treeCategoryId;
    private Integer nodeOrder;
    private String projectType;
    private String projectManagerId;
    private String projectLocation;
    private String currency;
    private BigDecimal completionPercentage;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String priority;
    private BigDecimal budgetAmount;
    private Map<String, Object> customProperties;
    private List<StakeholderAssignmentDTO> stakeholderAssignments;
    private List<String> tags;
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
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
    
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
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
    
    public List<StakeholderAssignmentDTO> getStakeholderAssignments() {
        return stakeholderAssignments;
    }
    
    public void setStakeholderAssignments(List<StakeholderAssignmentDTO> stakeholderAssignments) {
        this.stakeholderAssignments = stakeholderAssignments;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}