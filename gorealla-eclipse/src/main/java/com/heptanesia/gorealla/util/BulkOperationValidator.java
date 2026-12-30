package com.heptanesia.gorealla.util;

import com.heptanesia.gorealla.dto.project.*;
import com.heptanesia.gorealla.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class BulkOperationValidator {
    
    /**
     * Validate bulk create request
     */
    public void validateBulkCreateRequest(BulkNodeCreateRequest request) {
        if (request.getNodes() == null || request.getNodes().isEmpty()) {
            throw new ValidationException("Nodes list cannot be empty");
        }
        
        if (request.getNodes().size() > AppConstants.BULK_OPERATION_MAX_ITEMS) {
            throw new ValidationException(
                String.format("Cannot create more than %d nodes in a single operation", 
                             AppConstants.BULK_OPERATION_MAX_ITEMS)
            );
        }
        
        // Check for duplicate RecCodes
        Set<String> recCodes = request.getNodes().stream()
                .map(BulkNodeCreateItem::getRecCode)
                .collect(Collectors.toSet());
        
        if (recCodes.size() != request.getNodes().size()) {
            throw new ValidationException("Duplicate RecCodes found in request");
        }
        
        // Validate individual items
        for (int i = 0; i < request.getNodes().size(); i++) {
            BulkNodeCreateItem item = request.getNodes().get(i);
            validateBulkCreateItem(item, i);
        }
        
        // Validate tree structure
        validateTreeStructure(request.getNodes());
    }
    
    /**
     * Validate bulk update request
     */
    public void validateBulkUpdateRequest(BulkNodeUpdateRequest request) {
        if (request.getUpdates() == null || request.getUpdates().isEmpty()) {
            throw new ValidationException("Updates list cannot be empty");
        }
        
        if (request.getUpdates().size() > AppConstants.BULK_OPERATION_MAX_ITEMS) {
            throw new ValidationException(
                String.format("Cannot update more than %d nodes in a single operation", 
                             AppConstants.BULK_OPERATION_MAX_ITEMS)
            );
        }
        
        // Check for duplicate node IDs
        Set<String> nodeIds = request.getUpdates().stream()
                .map(BulkNodeUpdateItem::getNodeId)
                .collect(Collectors.toSet());
        
        if (nodeIds.size() != request.getUpdates().size()) {
            throw new ValidationException("Duplicate node IDs found in request");
        }
        
        // Validate individual items
        for (int i = 0; i < request.getUpdates().size(); i++) {
            BulkNodeUpdateItem item = request.getUpdates().get(i);
            validateBulkUpdateItem(item, i);
        }
    }
    
    /**
     * Validate bulk delete request
     */
    public void validateBulkDeleteRequest(BulkNodeDeleteRequest request) {
        if (request.getNodeIds() == null || request.getNodeIds().isEmpty()) {
            throw new ValidationException("Node IDs list cannot be empty");
        }
        
        if (request.getNodeIds().size() > AppConstants.BULK_OPERATION_MAX_ITEMS) {
            throw new ValidationException(
                String.format("Cannot delete more than %d nodes in a single operation", 
                             AppConstants.BULK_OPERATION_MAX_ITEMS)
            );
        }
        
        // Check for duplicate node IDs
        Set<String> uniqueIds = request.getNodeIds().stream().collect(Collectors.toSet());
        if (uniqueIds.size() != request.getNodeIds().size()) {
            throw new ValidationException("Duplicate node IDs found in request");
        }
        
        // Validate UUID format
        for (String nodeId : request.getNodeIds()) {
            if (!isValidUUID(nodeId)) {
                throw new ValidationException("Invalid node ID format: " + nodeId);
            }
        }
    }
    
    private void validateBulkCreateItem(BulkNodeCreateItem item, int index) {
        String itemPrefix = String.format("Item %d: ", index);
        
        if (item.getRecCode() == null || item.getRecCode().trim().isEmpty()) {
            throw new ValidationException(itemPrefix + "RecCode is required");
        }
        
        if (!isValidUUID(item.getRecCode())) {
            throw new ValidationException(itemPrefix + "Invalid RecCode format");
        }
        
        if (item.getNodeName() == null || item.getNodeName().trim().isEmpty()) {
            throw new ValidationException(itemPrefix + "Node name is required");
        }
        
        if (item.getNodeName().length() > 200) {
            throw new ValidationException(itemPrefix + "Node name must not exceed 200 characters");
        }
        
        if (item.getNodeTypeId() == null || item.getNodeTypeId().trim().isEmpty()) {
            throw new ValidationException(itemPrefix + "Node type ID is required");
        }
        
        if (!isValidUUID(item.getNodeTypeId())) {
            throw new ValidationException(itemPrefix + "Invalid node type ID format");
        }
        
        // Validate parent node ID if provided
        if (item.getParentNodeId() != null && !item.getParentNodeId().trim().isEmpty()) {
            if (!isValidUUID(item.getParentNodeId())) {
                throw new ValidationException(itemPrefix + "Invalid parent node ID format");
            }
        }
        
        // Validate completion percentage
        if (item.getCompletionPercentage() != null) {
            if (item.getCompletionPercentage().compareTo(java.math.BigDecimal.ZERO) < 0 ||
                item.getCompletionPercentage().compareTo(new java.math.BigDecimal("100")) > 0) {
                throw new ValidationException(itemPrefix + "Completion percentage must be between 0 and 100");
            }
        }
        
        // Validate budget amount
        if (item.getBudgetAmount() != null && item.getBudgetAmount().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new ValidationException(itemPrefix + "Budget amount cannot be negative");
        }
        
        // Validate status
        if (item.getStatus() != null && !isValidStatus(item.getStatus())) {
            throw new ValidationException(itemPrefix + "Invalid status: " + item.getStatus());
        }
        
        // Validate priority
        if (item.getPriority() != null && !isValidPriority(item.getPriority())) {
            throw new ValidationException(itemPrefix + "Invalid priority: " + item.getPriority());
        }
    }
    
    private void validateBulkUpdateItem(BulkNodeUpdateItem item, int index) {
        String itemPrefix = String.format("Item %d: ", index);
        
        if (item.getNodeId() == null || item.getNodeId().trim().isEmpty()) {
            throw new ValidationException(itemPrefix + "Node ID is required");
        }
        
        if (!isValidUUID(item.getNodeId())) {
            throw new ValidationException(itemPrefix + "Invalid node ID format");
        }
        
        // Validate completion percentage if provided
        if (item.getCompletionPercentage() != null) {
            if (item.getCompletionPercentage().compareTo(java.math.BigDecimal.ZERO) < 0 ||
                item.getCompletionPercentage().compareTo(new java.math.BigDecimal("100")) > 0) {
                throw new ValidationException(itemPrefix + "Completion percentage must be between 0 and 100");
            }
        }
        
        // Validate budget amount if provided
        if (item.getBudgetAmount() != null && item.getBudgetAmount().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new ValidationException(itemPrefix + "Budget amount cannot be negative");
        }
        
        // Validate status if provided
        if (item.getStatus() != null && !isValidStatus(item.getStatus())) {
            throw new ValidationException(itemPrefix + "Invalid status: " + item.getStatus());
        }
        
        // Validate priority if provided
        if (item.getPriority() != null && !isValidPriority(item.getPriority())) {
            throw new ValidationException(itemPrefix + "Invalid priority: " + item.getPriority());
        }
        
        // Check that at least one field is being updated
        if (isEmptyUpdate(item)) {
            throw new ValidationException(itemPrefix + "At least one field must be provided for update");
        }
    }
    
    private void validateTreeStructure(List<BulkNodeCreateItem> nodes) {
        // Create a map of node ID to parent ID
        Map<String, String> nodeParentMap = nodes.stream()
                .collect(Collectors.toMap(
                    BulkNodeCreateItem::getRecCode,
                    node -> node.getParentNodeId(),
                    (existing, replacement) -> existing
                ));
        
        // Check for circular references
        for (BulkNodeCreateItem node : nodes) {
            if (hasCircularReference(node.getRecCode(), nodeParentMap, 0)) {
                throw new ValidationException(
                    "Circular reference detected in tree structure for node: " + node.getNodeName()
                );
            }
        }
        
        // Check tree depth
        for (BulkNodeCreateItem node : nodes) {
            int depth = calculateDepth(node.getRecCode(), nodeParentMap, 0);
            if (depth > AppConstants.MAX_TREE_DEPTH) {
                throw new ValidationException(
                    String.format("Tree depth exceeds maximum allowed (%d) for node: %s", 
                                 AppConstants.MAX_TREE_DEPTH, node.getNodeName())
                );
            }
        }
    }
    
    private boolean hasCircularReference(String nodeId, Map<String, String> nodeParentMap, int depth) {
        if (depth > AppConstants.MAX_TREE_DEPTH) {
            return true; // Assume circular if too deep
        }
        
        String parentId = nodeParentMap.get(nodeId);
        if (parentId == null) {
            return false; // Root node
        }
        
        if (parentId.equals(nodeId)) {
            return true; // Node is its own parent
        }
        
        return hasCircularReference(parentId, nodeParentMap, depth + 1);
    }
    
    private int calculateDepth(String nodeId, Map<String, String> nodeParentMap, int currentDepth) {
        String parentId = nodeParentMap.get(nodeId);
        if (parentId == null) {
            return currentDepth; // Root node
        }
        
        return calculateDepth(parentId, nodeParentMap, currentDepth + 1);
    }
    
    private boolean isEmptyUpdate(BulkNodeUpdateItem item) {
        return item.getNodeDescription() == null &&
               item.getNodeOrder() == null &&
               item.getProjectType() == null &&
               item.getProjectManagerId() == null &&
               item.getProjectLocation() == null &&
               item.getCurrency() == null &&
               item.getCompletionPercentage() == null &&
               item.getStartDate() == null &&
               item.getEndDate() == null &&
               item.getStatus() == null &&
               item.getPriority() == null &&
               item.getBudgetAmount() == null &&
               item.getCustomProperties() == null &&
               item.getStakeholderAssignments() == null &&
               item.getTags() == null;
    }
    
    private boolean isValidUUID(String uuid) {
        if (uuid == null) return false;
        try {
            java.util.UUID.fromString(uuid);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    private boolean isValidStatus(String status) {
        return status.equals(AppConstants.STATUS_NOT_STARTED) ||
               status.equals(AppConstants.STATUS_IN_PROGRESS) ||
               status.equals(AppConstants.STATUS_ON_HOLD) ||
               status.equals(AppConstants.STATUS_COMPLETED) ||
               status.equals(AppConstants.STATUS_CANCELLED);
    }
    
    private boolean isValidPriority(String priority) {
        return priority.equals(AppConstants.PRIORITY_LOW) ||
               priority.equals(AppConstants.PRIORITY_MEDIUM) ||
               priority.equals(AppConstants.PRIORITY_HIGH) ||
               priority.equals(AppConstants.PRIORITY_URGENT);
    }
}