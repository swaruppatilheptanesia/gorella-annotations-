package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "TreeNodes", indexes = {
    @Index(name = "idx_parent_hierarchy", columnList = "ParentNodeId,TreeLevel,ActiveFlag"),
    @Index(name = "idx_tree_path", columnList = "TreePath"),
    @Index(name = "idx_node_type", columnList = "NodeTypeId"),
    @Index(name = "idx_completion", columnList = "CompletionPercentage"),
    @Index(name = "idx_status_priority", columnList = "Status,Priority"),
    @Index(name = "idx_tree_level", columnList = "TreeLevel"),
    @Index(name = "idx_root_nodes", columnList = "IsRootNode,TreeCategoryId,ActiveFlag"),
    @Index(name = "idx_tree_category", columnList = "TreeCategoryId,IsRootNode"),
    @Index(name = "idx_root_reference", columnList = "RootNodeId,TreeLevel"),
    @Index(name = "idx_project_manager", columnList = "ProjectManager,Status")
})
public class TreeNodes extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentNodeId")
    private TreeNodes parentNode;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeTypeId", nullable = false)
    private NodeTypes nodeType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TreeCategoryId")
    private TreeCategories treeCategory;
    
    @Column(name = "NodeName", length = 200, nullable = false)
    private String nodeName;
    
    @Column(name = "NodeDescription", columnDefinition = "TEXT")
    private String nodeDescription;
    
    @Column(name = "NodeOrder")
    private Integer nodeOrder = 0;
    
    @Column(name = "TreePath", length = 1000)
    private String treePath;
    
    @Column(name = "TreeLevel")
    private Integer treeLevel = 0;
    
    // Project-specific fields
    @Column(name = "ProjectType", length = 50)
    private String projectType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ProjectManager")
    private User projectManager;
    
    @Column(name = "ProjectLocation", length = 500)
    private String projectLocation;
    
    @Column(name = "Currency", length = 3)
    private String currency = "INR";
    
    // Progress fields
    @Column(name = "CompletionPercentage", precision = 5, scale = 2)
    private BigDecimal completionPercentage = BigDecimal.ZERO;
    
    @Column(name = "StartDate")
    private LocalDate startDate;
    
    @Column(name = "EndDate")
    private LocalDate endDate;
    
    @Column(name = "ActualStartDate")
    private LocalDate actualStartDate;
    
    @Column(name = "ActualEndDate")
    private LocalDate actualEndDate;
    
    @Column(name = "Status", length = 50)
    private String status = "Not Started";
    
    @Column(name = "Priority", length = 20)
    private String priority = "Medium";
    
    // Financial fields
    @Column(name = "BudgetAmount", precision = 15, scale = 2)
    private BigDecimal budgetAmount = BigDecimal.ZERO;
    
    @Column(name = "ActualCost", precision = 15, scale = 2)
    private BigDecimal actualCost = BigDecimal.ZERO;
    
    // Dynamic properties
    @Column(name = "CustomProperties", columnDefinition = "JSON")
    private String customProperties;
    
    // Tree management
    @Column(name = "IsRootNode")
    private Boolean isRootNode = false;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RootNodeId")
    private TreeNodes rootNode;
    
    // Constructors
    public TreeNodes() {
        super();
    }
    
    public String getParentNodeId() {
        return parentNode != null ? parentNode.getRecCode() : null;
    }

    public String getRootNodeId() {
        return rootNode != null ? rootNode.getRecCode() : null;
    }

    public String getProjectManagerId() {
        return projectManager != null ? projectManager.getRecCode() : null;
    }
    
    // Getters and Setters
    public TreeNodes getParentNode() {
        return parentNode;
    }
    
    public void setParentNode(TreeNodes parentNode) {
        this.parentNode = parentNode;
    }
    
    public NodeTypes getNodeType() {
        return nodeType;
    }
    
    public void setNodeType(NodeTypes nodeType) {
        this.nodeType = nodeType;
    }
    
    public TreeCategories getTreeCategory() {
        return treeCategory;
    }
    
    public void setTreeCategory(TreeCategories treeCategory) {
        this.treeCategory = treeCategory;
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
    
    public User getProjectManager() {
        return projectManager;
    }
    
    public void setProjectManager(User projectManager) {
        this.projectManager = projectManager;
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
    
    public String getCustomProperties() {
        return customProperties;
    }
    
    public void setCustomProperties(String customProperties) {
        this.customProperties = customProperties;
    }
    
    public Boolean getIsRootNode() {
        return isRootNode;
    }
    
    public void setIsRootNode(Boolean isRootNode) {
        this.isRootNode = isRootNode;
    }
    
    public TreeNodes getRootNode() {
        return rootNode;
    }
    
    public void setRootNode(TreeNodes rootNode) {
        this.rootNode = rootNode;
    }
}