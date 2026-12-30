package com.heptanesia.gorealla.dto.node;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeUpdateLogDTO extends BaseDTO {
    
    // Basic identifiers
    private String nodeId;
    private String nodeName;
    private String entityType;
    private String entityId;
    private String relatedNodeId;
    private String relatedNodeName;
    
    // Update classification
    private String updateType;
    private String updateCategory;
    
    // Change tracking
    private String oldValue;
    private String newValue;
    private String fieldsChanged;
    private String changeDescription;
    
    // Context information
    private String updateReason;
    private String updateSource;
    private String batchId;
    
    // Progress tracking
    private BigDecimal previousCompletionPercentage;
    private BigDecimal newCompletionPercentage;
    private String previousStatus;
    private String newStatus;
    
    // Assignment tracking
    private String previousAssignee;
    private String previousAssigneeName;
    private String newAssignee;
    private String newAssigneeName;
    private String assignmentType;
    
    // Metadata
    private String updateMetadata;
    private Boolean isSystemGenerated;
    private Boolean isMajorUpdate;
    
    // User information
    private String insertUserName;
    
    // Computed fields for reporting
    private String updateSummary;
    private String timeSinceUpdate;
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getEntityId() {
        return entityId;
    }
    
    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }
    
    public String getRelatedNodeId() {
        return relatedNodeId;
    }
    
    public void setRelatedNodeId(String relatedNodeId) {
        this.relatedNodeId = relatedNodeId;
    }
    
    public String getRelatedNodeName() {
        return relatedNodeName;
    }
    
    public void setRelatedNodeName(String relatedNodeName) {
        this.relatedNodeName = relatedNodeName;
    }
    
    public String getUpdateType() {
        return updateType;
    }
    
    public void setUpdateType(String updateType) {
        this.updateType = updateType;
    }
    
    public String getUpdateCategory() {
        return updateCategory;
    }
    
    public void setUpdateCategory(String updateCategory) {
        this.updateCategory = updateCategory;
    }
    
    public String getOldValue() {
        return oldValue;
    }
    
    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }
    
    public String getNewValue() {
        return newValue;
    }
    
    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }
    
    public String getFieldsChanged() {
        return fieldsChanged;
    }
    
    public void setFieldsChanged(String fieldsChanged) {
        this.fieldsChanged = fieldsChanged;
    }
    
    public String getChangeDescription() {
        return changeDescription;
    }
    
    public void setChangeDescription(String changeDescription) {
        this.changeDescription = changeDescription;
    }
    
    public String getUpdateReason() {
        return updateReason;
    }
    
    public void setUpdateReason(String updateReason) {
        this.updateReason = updateReason;
    }
    
    public String getUpdateSource() {
        return updateSource;
    }
    
    public void setUpdateSource(String updateSource) {
        this.updateSource = updateSource;
    }
    
    public String getBatchId() {
        return batchId;
    }
    
    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }
    
    public BigDecimal getPreviousCompletionPercentage() {
        return previousCompletionPercentage;
    }
    
    public void setPreviousCompletionPercentage(BigDecimal previousCompletionPercentage) {
        this.previousCompletionPercentage = previousCompletionPercentage;
    }
    
    public BigDecimal getNewCompletionPercentage() {
        return newCompletionPercentage;
    }
    
    public void setNewCompletionPercentage(BigDecimal newCompletionPercentage) {
        this.newCompletionPercentage = newCompletionPercentage;
    }
    
    public String getPreviousStatus() {
        return previousStatus;
    }
    
    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }
    
    public String getNewStatus() {
        return newStatus;
    }
    
    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }
    
    public String getPreviousAssignee() {
        return previousAssignee;
    }
    
    public void setPreviousAssignee(String previousAssignee) {
        this.previousAssignee = previousAssignee;
    }
    
    public String getPreviousAssigneeName() {
        return previousAssigneeName;
    }
    
    public void setPreviousAssigneeName(String previousAssigneeName) {
        this.previousAssigneeName = previousAssigneeName;
    }
    
    public String getNewAssignee() {
        return newAssignee;
    }
    
    public void setNewAssignee(String newAssignee) {
        this.newAssignee = newAssignee;
    }
    
    public String getNewAssigneeName() {
        return newAssigneeName;
    }
    
    public void setNewAssigneeName(String newAssigneeName) {
        this.newAssigneeName = newAssigneeName;
    }
    
    public String getAssignmentType() {
        return assignmentType;
    }
    
    public void setAssignmentType(String assignmentType) {
        this.assignmentType = assignmentType;
    }
    
    public String getUpdateMetadata() {
        return updateMetadata;
    }
    
    public void setUpdateMetadata(String string) {
        this.updateMetadata = string;
    }
    
    public Boolean getIsSystemGenerated() {
        return isSystemGenerated;
    }
    
    public void setIsSystemGenerated(Boolean isSystemGenerated) {
        this.isSystemGenerated = isSystemGenerated;
    }
    
    public Boolean getIsMajorUpdate() {
        return isMajorUpdate;
    }
    
    public void setIsMajorUpdate(Boolean isMajorUpdate) {
        this.isMajorUpdate = isMajorUpdate;
    }
    
    public String getInsertUserName() {
        return insertUserName;
    }
    
    public void setInsertUserName(String insertUserName) {
        this.insertUserName = insertUserName;
    }
    
    public String getUpdateSummary() {
        return updateSummary;
    }
    
    public void setUpdateSummary(String updateSummary) {
        this.updateSummary = updateSummary;
    }
    
    public String getTimeSinceUpdate() {
        return timeSinceUpdate;
    }
    
    public void setTimeSinceUpdate(String timeSinceUpdate) {
        this.timeSinceUpdate = timeSinceUpdate;
    }
}
