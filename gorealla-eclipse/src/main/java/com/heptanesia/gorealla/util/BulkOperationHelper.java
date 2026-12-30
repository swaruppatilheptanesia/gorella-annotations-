package com.heptanesia.gorealla.util;

import com.heptanesia.gorealla.dto.project.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class BulkOperationHelper {
    
    /**
     * Create error response for bulk operation
     */
    public static BulkOperationError createError(String itemId, String itemName, String errorCode, String errorMessage) {
        return new BulkOperationError(itemId, itemName, errorCode, errorMessage);
    }
    
    /**
     * Create success result for bulk operation
     */
    public static <T> BulkOperationResult<T> createSuccessResult(List<T> items, String message) {
        BulkOperationResult<T> result = new BulkOperationResult<>();
        result.setSuccess(true);
        result.setTotalProcessed(items.size());
        result.setSuccessCount(items.size());
        result.setFailureCount(0);
        result.setSuccessItems(items);
        result.setErrors(new ArrayList<>());
        result.setMessage(message);
        return result;
    }
    
    /**
     * Create partial success result for bulk operation
     */
    public static <T> BulkOperationResult<T> createPartialResult(
            List<T> successItems, 
            List<BulkOperationError> errors, 
            String message) {
        
        BulkOperationResult<T> result = new BulkOperationResult<>();
        result.setSuccess(errors.isEmpty());
        result.setTotalProcessed(successItems.size() + errors.size());
        result.setSuccessCount(successItems.size());
        result.setFailureCount(errors.size());
        result.setSuccessItems(successItems);
        result.setErrors(errors);
        result.setMessage(message);
        return result;
    }
    
    /**
     * Split large list into chunks for batch processing
     */
    public static <T> List<List<T>> chunkList(List<T> list, int chunkSize) {
        List<List<T>> chunks = new ArrayList<>();
        for (int i = 0; i < list.size(); i += chunkSize) {
            chunks.add(list.subList(i, Math.min(i + chunkSize, list.size())));
        }
        return chunks;
    }
    
    /**
     * Merge multiple bulk operation results
     */
    public static <T> BulkOperationResult<T> mergeResults(List<BulkOperationResult<T>> results) {
        BulkOperationResult<T> merged = new BulkOperationResult<>();
        
        List<T> allSuccessItems = new ArrayList<>();
        List<BulkOperationError> allErrors = new ArrayList<>();
        int totalProcessed = 0;
        
        for (BulkOperationResult<T> result : results) {
            if (result.getSuccessItems() != null) {
                allSuccessItems.addAll(result.getSuccessItems());
            }
            if (result.getErrors() != null) {
                allErrors.addAll(result.getErrors());
            }
            totalProcessed += result.getTotalProcessed() != null ? result.getTotalProcessed() : 0;
        }
        
        merged.setSuccess(allErrors.isEmpty());
        merged.setTotalProcessed(totalProcessed);
        merged.setSuccessCount(allSuccessItems.size());
        merged.setFailureCount(allErrors.size());
        merged.setSuccessItems(allSuccessItems);
        merged.setErrors(allErrors);
        merged.setMessage(String.format("Processed %d items: %d successful, %d failed", 
                                       totalProcessed, allSuccessItems.size(), allErrors.size()));
        
        return merged;
    }
    
    /**
     * Sort nodes by hierarchy for processing order
     */
    public static List<BulkNodeCreateItem> sortNodesByHierarchy(List<BulkNodeCreateItem> nodes) {
        // Build parent-child relationships
        Map<String, List<BulkNodeCreateItem>> childrenMap = new HashMap<>();
        List<BulkNodeCreateItem> rootNodes = new ArrayList<>();
        
        for (BulkNodeCreateItem node : nodes) {
            if (node.getParentNodeId() == null || node.getParentNodeId().trim().isEmpty()) {
                rootNodes.add(node);
            } else {
                childrenMap.computeIfAbsent(node.getParentNodeId(), k -> new ArrayList<>()).add(node);
            }
        }
        
        // Perform topological sort
        List<BulkNodeCreateItem> sorted = new ArrayList<>();
        sortNodesRecursive(rootNodes, childrenMap, sorted);
        
        return sorted;
    }
    
    private static void sortNodesRecursive(
            List<BulkNodeCreateItem> currentLevel,
            Map<String, List<BulkNodeCreateItem>> childrenMap,
            List<BulkNodeCreateItem> result) {
        
        for (BulkNodeCreateItem node : currentLevel) {
            result.add(node);
            
            List<BulkNodeCreateItem> children = childrenMap.get(node.getRecCode());
            if (children != null) {
                sortNodesRecursive(children, childrenMap, result);
            }
        }
    }
    
    /**
     * Generate summary statistics for bulk operation
     */
    public static Map<String, Object> generateBulkOperationSummary(BulkOperationResult<?> result) {
        Map<String, Object> summary = new HashMap<>();
        
        summary.put("totalProcessed", result.getTotalProcessed());
        summary.put("successCount", result.getSuccessCount());
        summary.put("failureCount", result.getFailureCount());
        summary.put("successRate", calculateSuccessRate(result));
        
        if (result.getErrors() != null && !result.getErrors().isEmpty()) {
            Map<String, Long> errorsByType = result.getErrors().stream()
                    .collect(Collectors.groupingBy(
                        BulkOperationError::getErrorCode,
                        Collectors.counting()
                    ));
            summary.put("errorsByType", errorsByType);
        }
        
        return summary;
    }
    
    private static double calculateSuccessRate(BulkOperationResult<?> result) {
        if (result.getTotalProcessed() == null || result.getTotalProcessed() == 0) {
            return 0.0;
        }
        
        int successCount = result.getSuccessCount() != null ? result.getSuccessCount() : 0;
        return (double) successCount / result.getTotalProcessed() * 100.0;
    }
    
    /**
     * Validate batch size limits
     */
    public static void validateBatchSize(int size, String operationType) {
        if (size > AppConstants.BULK_OPERATION_MAX_ITEMS) {
            throw new IllegalArgumentException(
                String.format("%s operation cannot process more than %d items at once. Requested: %d",
                             operationType, AppConstants.BULK_OPERATION_MAX_ITEMS, size)
            );
        }
    }
    
    /**
     * Create operation timeout exception
     */
    public static RuntimeException createTimeoutException(String operationType, long durationMs) {
        return new RuntimeException(
            String.format("%s operation timed out after %d ms", operationType, durationMs)
        );
    }
}