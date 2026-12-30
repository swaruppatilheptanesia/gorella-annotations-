package com.heptanesia.gorealla.dto.project;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TreeNodeDTO extends BaseDTO {
    private String parentNodeId;
    private String nodeTypeId;
    private String nodeTypeName;
    private String treeCategoryId;
    private String treeCategoryName;
    
    // @NotBlank(message = "Node name is required") // HITS: 2025.08.04
    @Size(max = 200, message = "Node name must not exceed 200 characters")
    private String nodeName;
    
    private String nodeDescription;
    private Integer nodeOrder;
    private String treePath;
    private Integer treeLevel;
    
    // Project-specific fields
    private String projectType;
    private String projectManagerId;
    private String projectManagerName;
    private String projectLocation;
    private String currency;
    
    // Progress fields
    @DecimalMin(value = "0.0", message = "Completion percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Completion percentage cannot exceed 100")
    private BigDecimal completionPercentage;
    
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private String status;
    private String priority;
    
    // Financial fields
    @DecimalMin(value = "0.0", message = "Budget amount cannot be negative")
    private BigDecimal budgetAmount;
    
    @DecimalMin(value = "0.0", message = "Actual cost cannot be negative")
    private BigDecimal actualCost;
    
    // Dynamic properties
    private Map<String, Object> customProperties;
    
    // Tree management
    private Boolean isRootNode;
    private String rootNodeId;
    
    // Additional computed fields
    private Integer childCount;
    private List<String> tags;
    private Integer activeTaskCount;
    private Integer openIssueCount;
    
    // All getters and setters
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
    
    public String getNodeTypeName() {
        return nodeTypeName;
    }
    
    public void setNodeTypeName(String nodeTypeName) {
        this.nodeTypeName = nodeTypeName;
    }
    
    public String getTreeCategoryId() {
        return treeCategoryId;
    }
    
    public void setTreeCategoryId(String treeCategoryId) {
        this.treeCategoryId = treeCategoryId;
    }
    
    public String getTreeCategoryName() {
        return treeCategoryName;
    }
    
    public void setTreeCategoryName(String treeCategoryName) {
        this.treeCategoryName = treeCategoryName;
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
    
    public String getTreePath() {
        return treePath;
    }
    
    public void setTreePath(String treePath) {
        this.treePath = treePath;
    }
    
    public Integer getTreeLevel() {
        return treeLevel;
    }
    
    public void setTreeLevel(Integer treeLevel) {
        this.treeLevel = treeLevel;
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
    
    public String getProjectManagerName() {
        return projectManagerName;
    }
    
    public void setProjectManagerName(String projectManagerName) {
        this.projectManagerName = projectManagerName;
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
    
    public LocalDate getActualStartDate() {
        return actualStartDate;
    }
    
    public void setActualStartDate(LocalDate actualStartDate) {
        this.actualStartDate = actualStartDate;
    }
    
    public LocalDate getActualEndDate() {
        return actualEndDate;
    }
    
    public void setActualEndDate(LocalDate actualEndDate) {
        this.actualEndDate = actualEndDate;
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
    
    public BigDecimal getActualCost() {
        return actualCost;
    }
    
    public void setActualCost(BigDecimal actualCost) {
        this.actualCost = actualCost;
    }
    
    public Map<String, Object> getCustomProperties() {
        return customProperties;
    }
    
    public void setCustomProperties(Map<String, Object> customProperties) {
        this.customProperties = customProperties;
    }
    
    public Boolean getIsRootNode() {
        return isRootNode;
    }
    
    public void setIsRootNode(Boolean isRootNode) {
        this.isRootNode = isRootNode;
    }
    
    public String getRootNodeId() {
        return rootNodeId;
    }
    
    public void setRootNodeId(String rootNodeId) {
        this.rootNodeId = rootNodeId;
    }
    
    public Integer getChildCount() {
        return childCount;
    }
    
    public void setChildCount(Integer childCount) {
        this.childCount = childCount;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public Integer getActiveTaskCount() {
        return activeTaskCount;
    }
    
    public void setActiveTaskCount(Integer activeTaskCount) {
        this.activeTaskCount = activeTaskCount;
    }
    
    public Integer getOpenIssueCount() {
        return openIssueCount;
    }
    
    public void setOpenIssueCount(Integer openIssueCount) {
        this.openIssueCount = openIssueCount;
    }
}