package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TreeNodeTreeDTO {
    private String recCode;
    private String parentNodeId;
    private String nodeName;
    private String nodeTypeName;
    private String nodeTypeId;
    private String iconName;
    private String colorCode;
    private Integer treeLevel;
    private BigDecimal completionPercentage;
    private String status;
    private List<TreeNodeTreeDTO> children;
    private Boolean hasChildren;
    private Boolean isExpanded;
    
    // All getters and setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getParentNodeId() {
        return parentNodeId;
    }
    
    public void setParentNodeId(String parentNodeId) {
        this.parentNodeId = parentNodeId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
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
    
    public String getIconName() {
        return iconName;
    }
    
    public void setIconName(String iconName) {
        this.iconName = iconName;
    }
    
    public String getColorCode() {
        return colorCode;
    }
    
    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }
    
    public Integer getTreeLevel() {
        return treeLevel;
    }
    
    public void setTreeLevel(Integer treeLevel) {
        this.treeLevel = treeLevel;
    }
    
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<TreeNodeTreeDTO> getChildren() {
        return children;
    }
    
    public void setChildren(List<TreeNodeTreeDTO> children) {
        this.children = children;
    }
    
    public Boolean getHasChildren() {
        return hasChildren;
    }
    
    public void setHasChildren(Boolean hasChildren) {
        this.hasChildren = hasChildren;
    }
    
    public Boolean getIsExpanded() {
        return isExpanded;
    }
    
    public void setIsExpanded(Boolean isExpanded) {
        this.isExpanded = isExpanded;
    }
}