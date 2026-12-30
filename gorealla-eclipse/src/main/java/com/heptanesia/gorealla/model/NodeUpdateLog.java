package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Entity
@Table(name = "NodeUpdateLog", indexes = {
    @Index(name = "idx_entity_updates", columnList = "EntityType,EntityId,InsertDate DESC"),
    @Index(name = "idx_related_node_updates", columnList = "RelatedNodeId,EntityType,InsertDate DESC"),
    @Index(name = "idx_notification_queue_lookup", columnList = "EntityType,IsMajorUpdate,InsertDate DESC"),
    @Index(name = "idx_node_updates", columnList = "NodeId,InsertDate DESC"),
    @Index(name = "idx_update_type", columnList = "UpdateType,UpdateCategory"),
    @Index(name = "idx_update_date", columnList = "InsertDate DESC"),
    @Index(name = "idx_batch_updates", columnList = "BatchId"),
    @Index(name = "idx_major_updates", columnList = "IsMajorUpdate,InsertDate DESC"),
    @Index(name = "idx_system_updates", columnList = "IsSystemGenerated,UpdateType"),
    @Index(name = "idx_progress_changes", columnList = "NodeId,NewCompletionPercentage,InsertDate DESC"),
    @Index(name = "idx_status_changes", columnList = "NodeId,NewStatus,InsertDate DESC"),
    @Index(name = "idx_assignment_changes", columnList = "NodeId,NewAssignee,InsertDate DESC"),
    @Index(name = "idx_user_updates", columnList = "InsertUser,InsertDate DESC")
})
public class NodeUpdateLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeId", nullable = false)
    @NotNull(message = "Node is required")
    private TreeNodes node;

    @Column(name = "EntityType", length = 50, nullable = false)
    @NotBlank(message = "Entity type is required")
    @Size(max = 50, message = "Entity type must not exceed 50 characters")
    private String entityType; // TreeNode, NodeTask, NodeNote, NodeGallery, NodeAssignment, ChatMessage

    @Column(name = "EntityId", length = 36, nullable = false)
    @NotBlank(message = "Entity ID is required")
    @Size(max = 36, message = "Entity ID must not exceed 36 characters")
    private String entityId; // RecCode of the entity being tracked

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RelatedNodeId")
    private TreeNodes relatedNode; // Link back to node for filtering

    @Column(name = "UpdateType", length = 50, nullable = false)
    @NotBlank(message = "Update type is required")
    @Size(max = 50, message = "Update type must not exceed 50 characters")
    private String updateType; // Status, Progress, Properties, Assignment, General

    @Column(name = "UpdateCategory", length = 50)
    @Size(max = 50, message = "Update category must not exceed 50 characters")
    private String updateCategory; // Created, Modified, Deleted, Assigned, Completed, etc.

    // Change tracking
    @Column(name = "OldValue", columnDefinition = "TEXT")
    private String oldValue; // JSON or text representation of old value

    @Column(name = "NewValue", columnDefinition = "TEXT")
    private String newValue; // JSON or text representation of new value

    @Column(name = "FieldsChanged", columnDefinition = "JSON")
    private String fieldsChanged; // Array of field names that changed

    @Column(name = "ChangeDescription", columnDefinition = "TEXT")
    private String changeDescription; // Human readable description

    // Context information
    @Column(name = "UpdateReason", length = 200)
    @Size(max = 200, message = "Update reason must not exceed 200 characters")
    private String updateReason; // Why was the update made

    @Column(name = "UpdateSource", length = 50)
    @Size(max = 50, message = "Update source must not exceed 50 characters")
    private String updateSource = "Manual"; // Manual, System, Import, API, Mobile

    @Column(name = "BatchId", length = 36)
    @Size(max = 36, message = "Batch ID must not exceed 36 characters")
    private String batchId; // For grouping related updates

    // Progress tracking specific fields
    @Column(name = "PreviousCompletionPercentage", precision = 5, scale = 2)
    private BigDecimal previousCompletionPercentage;

    @Column(name = "NewCompletionPercentage", precision = 5, scale = 2)
    private BigDecimal newCompletionPercentage;

    @Column(name = "PreviousStatus", length = 50)
    @Size(max = 50, message = "Previous status must not exceed 50 characters")
    private String previousStatus;

    @Column(name = "NewStatus", length = 50)
    @Size(max = 50, message = "New status must not exceed 50 characters")
    private String newStatus;

    // Assignment tracking
    @Column(name = "PreviousAssignee", length = 36)
    @Size(max = 36, message = "Previous assignee must not exceed 36 characters")
    private String previousAssignee;

    @Column(name = "NewAssignee", length = 36)
    @Size(max = 36, message = "New assignee must not exceed 36 characters")
    private String newAssignee;

    @Column(name = "AssignmentType", length = 50)
    @Size(max = 50, message = "Assignment type must not exceed 50 characters")
    private String assignmentType; // User, Stakeholder

    // Metadata
    @Column(name = "UpdateMetadata", columnDefinition = "JSON")
    private String updateMetadata; // Additional context like device info, location, etc.

    @Column(name = "IsSystemGenerated", nullable = false)
    private Boolean isSystemGenerated = false;

    @Column(name = "IsMajorUpdate", nullable = false)
    private Boolean isMajorUpdate = false; // Flag for significant changes

    // Constructors
    public NodeUpdateLog() {
        super();
    }

    public NodeUpdateLog(TreeNodes node, String entityType, String entityId, 
                        String updateType, String changeDescription) {
        super();
        this.node = node;
        this.relatedNode = node;
        this.entityType = entityType;
        this.entityId = entityId;
        this.updateType = updateType;
        this.changeDescription = changeDescription;
    }

    // Helper methods
    public String getNodeId() {
        return node != null ? node.getRecCode() : null;
    }

    public String getRelatedNodeId() {
        return relatedNode != null ? relatedNode.getRecCode() : null;
    }

    public boolean isTreeNodeUpdate() {
        return "TreeNode".equals(this.entityType);
    }

    public boolean isTaskUpdate() {
        return "NodeTask".equals(this.entityType);
    }

    public boolean isNoteUpdate() {
        return "NodeNote".equals(this.entityType);
    }

    public boolean isGalleryUpdate() {
        return "NodeGallery".equals(this.entityType);
    }

    public boolean isAssignmentUpdate() {
        return "NodeAssignment".equals(this.entityType);
    }

    public boolean isChatUpdate() {
        return "ChatMessage".equals(this.entityType);
    }

    public boolean isStatusChange() {
        return "Status".equals(this.updateType);
    }

    public boolean isProgressUpdate() {
        return "Progress".equals(this.updateType);
    }

    public boolean isAssignmentChange() {
        return "Assignment".equals(this.updateType);
    }

    // Getters and Setters
    public TreeNodes getNode() {
        return node;
    }

    public void setNode(TreeNodes node) {
        this.node = node;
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

    public TreeNodes getRelatedNode() {
        return relatedNode;
    }

    public void setRelatedNode(TreeNodes relatedNode) {
        this.relatedNode = relatedNode;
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

    public String getNewAssignee() {
        return newAssignee;
    }

    public void setNewAssignee(String newAssignee) {
        this.newAssignee = newAssignee;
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

    public void setUpdateMetadata(String updateMetadata) {
        this.updateMetadata = updateMetadata;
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
}