package com.heptanesia.gorealla.dto.node;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.List;

public class NodeUpdateLogSearchRequest {
    
    // Node filters
    private String nodeId;
    private String projectId;
    private List<String> nodeIds;
    
    // Entity filters
    private String entityType;
    private String entityId;
    private List<String> entityTypes;
    
    // Update classification filters
    private String updateType;
    private String updateCategory;
    private List<String> updateTypes;
    
    // User filters
    private String insertUser;
    private List<String> insertUsers;
    
    // Source and system filters
    private String updateSource;
    private Boolean isSystemGenerated;
    private Boolean isMajorUpdate;
    
    // Date range filters
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endDate;
    
    // Batch filter
    private String batchId;
    
    // Search term (for description search)
    private String searchTerm;
    
    // Assignment filters
    private String assigneeId;
    private String assignmentType;
    
    // Status and progress filters
    private String status;
    private String previousStatus;
    private String newStatus;
    
    // Sorting and pagination hints
    private String sortBy; // insertDate, updateType, entityType
    private String sortDirection; // ASC, DESC
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public List<String> getNodeIds() {
        return nodeIds;
    }
    
    public void setNodeIds(List<String> nodeIds) {
        this.nodeIds = nodeIds;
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
    
    public List<String> getEntityTypes() {
        return entityTypes;
    }
    
    public void setEntityTypes(List<String> entityTypes) {
        this.entityTypes = entityTypes;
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
    
    public List<String> getUpdateTypes() {
        return updateTypes;
    }
    
    public void setUpdateTypes(List<String> updateTypes) {
        this.updateTypes = updateTypes;
    }
    
    public String getInsertUser() {
        return insertUser;
    }
    
    public void setInsertUser(String insertUser) {
        this.insertUser = insertUser;
    }
    
    public List<String> getInsertUsers() {
        return insertUsers;
    }
    
    public void setInsertUsers(List<String> insertUsers) {
        this.insertUsers = insertUsers;
    }
    
    public String getUpdateSource() {
        return updateSource;
    }
    
    public void setUpdateSource(String updateSource) {
        this.updateSource = updateSource;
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
    
    public LocalDateTime getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }
    
    public LocalDateTime getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
    
    public String getBatchId() {
        return batchId;
    }
    
    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }
    
    public String getSearchTerm() {
        return searchTerm;
    }
    
    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }
    
    public String getAssigneeId() {
        return assigneeId;
    }
    
    public void setAssigneeId(String assigneeId) {
        this.assigneeId = assigneeId;
    }
    
    public String getAssignmentType() {
        return assignmentType;
    }
    
    public void setAssignmentType(String assignmentType) {
        this.assignmentType = assignmentType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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
    
    public String getSortBy() {
        return sortBy;
    }
    
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }
    
    public String getSortDirection() {
        return sortDirection;
    }
    
    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }
}
