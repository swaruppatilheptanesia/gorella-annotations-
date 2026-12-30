package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.dto.project.BulkOperationResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ItemsMasterService {
    
    // CRUD Operations
    ItemsMasterDTO createItem(CreateItemsMasterRequest request);
    ItemsMasterDTO updateItem(String itemId, ItemsMasterDTO itemDTO);
    ItemsMasterDTO getItemById(String itemId);
    void deleteItem(String itemId);
    
    // Search and Filtering
    Page<ItemsMasterDTO> searchItems(String searchTerm, ItemsMasterSearchRequest request, Pageable pageable);
    Page<ItemsMasterDTO> getAllItems(Pageable pageable);
    List<ItemsMasterDTO> getItemsByCategory(String categoryId);
    List<ItemsMasterDTO> getItemsByBaseUnit(String baseUnitId);
    List<ItemsMasterDTO> getItemsByStatus(String status);
    List<ItemsMasterDTO> getItemsByMaterialAndGrade(String material, String grade);
    List<ItemsMasterDTO> getItemsByHsnCode(String hsnCode);
    List<ItemsMasterDTO> getItemsByPreferredVendor(String vendorId);
    List<ItemsMasterDTO> getItemsByUnitType(String unitType);
    
    // Testing and Quality Requirements
    List<ItemsMasterDTO> getItemsByTestingRequirements(Boolean isTestingRequired, Boolean isSampleRequired, 
                                                       Boolean isQRTrackingRequired, Boolean isSerialNumberRequired);
    List<ItemsMasterDTO> getItemsRequiringTesting();
    List<ItemsMasterDTO> getItemsRequiringSamples();
    List<ItemsMasterDTO> getItemsRequiringQRTracking();
    List<ItemsMasterDTO> getItemsRequiringSerialNumbers();
    
    // Inventory Management
    List<ItemsMasterDTO> getItemsRequiringReorder();
    List<ItemsMasterDTO> getItemsByCostRange(BigDecimal minCost, BigDecimal maxCost);
    List<ItemsMasterDTO> getItemsWithMissingInformation();
    List<ItemsMasterDTO> getRecentlyAddedItems(int limit);
    
    // Unit Management
    Long getItemCountByBaseUnit(String baseUnitId);
    boolean canDeleteBaseUnit(String baseUnitId);
    void updateItemBaseUnit(String itemId, String baseUnitId);
    
    // Validation
    boolean isItemCodeUnique(String itemCode, String excludeId);
    boolean isItemNameUniqueInCategory(String itemName, String categoryId, String excludeId);
    boolean canDeleteItem(String itemId);
    String generateItemCode();
    
    // Bulk Operations
    BulkOperationResult<ItemsMasterDTO> bulkCreateItems(BulkItemCreateRequest request);
    BulkOperationResult<ItemsMasterDTO> bulkUpdateItemStatus(BulkItemStatusUpdateRequest request);
    BulkOperationResult<ItemsMasterDTO> bulkUpdateItemCategory(BulkItemCategoryUpdateRequest request);
    BulkOperationResult<ItemsMasterDTO> bulkUpdateBaseUnit(BulkItemBaseUnitUpdateRequest request);
    BulkOperationResult<ItemsMasterDTO> bulkUpdateTestingRequirements(BulkItemTestingUpdateRequest request);
    BulkOperationResult<ItemsMasterDTO> bulkUpdateInventoryProperties(BulkItemInventoryUpdateRequest request);
    BulkOperationResult<ItemsMasterDTO> bulkUpdatePreferredVendor(BulkItemVendorUpdateRequest request);
    BulkOperationResult<String> bulkDeleteItems(BulkItemDeleteRequest request);
    
    // Advanced Features
    void updateItemMetadata(String itemId, Map<String, Object> metadata);
    Map<String, Object> getItemMetadata(String itemId);
    void updateAlternateUnits(String itemId, List<Map<String, Object>> alternateUnits);
    List<Map<String, Object>> getAlternateUnits(String itemId);
    
    // Analytics and Reporting
    Map<String, Object> getItemStatistics();
    Map<String, Object> getItemStatisticsByCategory();
    Map<String, Object> getItemStatisticsByUnit();
    Map<String, Object> getItemStatisticsByStatus();
    Map<String, Object> getItemStatisticsByMaterial();
    Map<String, Object> getTestingRequirementStatistics();
    Map<String, Object> getInventoryAnalytics();
    Map<String, Object> getCostAnalytics();
    
    // Export and Import
    Map<String, Object> exportItems(List<String> itemIds, String exportFormat, boolean includeMetadata);
    BulkOperationResult<ItemsMasterDTO> importItems(String importData, String importFormat, boolean validateOnly);
    
    // Standards and Compliance
    List<ItemsMasterDTO> getItemsByStandard(String standardType, String standardValue);
    List<ItemsMasterDTO> getItemsByISIStandard(String isiStandard);
    List<ItemsMasterDTO> getItemsByBISStandard(String bisStandard);
    List<String> getAllMaterials();
    List<String> getAllGrades();
    List<String> getAllHSNCodes();
    
    // Vendor Integration
    void updatePreferredVendor(String itemId, String vendorId);
    void removePreferredVendor(String itemId);
    List<ItemsMasterDTO> getItemsWithoutPreferredVendor();
    Map<String, Long> getItemCountByVendor();
    
    // Cost Management
    void updateEstimatedCost(String itemId, BigDecimal estimatedCost);
    void updateLastPurchaseInfo(String itemId, BigDecimal lastPurchaseRate, java.time.LocalDate lastPurchaseDate);
    List<ItemsMasterDTO> getItemsWithoutCostInfo();
    List<ItemsMasterDTO> getHighValueItems(BigDecimal threshold);
    
    // Inventory Properties Management
    void updateInventoryProperties(String itemId, BigDecimal reorderLevel, BigDecimal maxStockLevel, BigDecimal safetyStock);
    void updateMinOrderQuantity(String itemId, BigDecimal minOrderQuantity);
    List<ItemsMasterDTO> getItemsWithoutInventorySettings();
    
    // System Management
    List<ItemsMasterDTO> getSystemItems();
    List<ItemsMasterDTO> getUserDefinedItems();
    void markAsSystemItem(String itemId, boolean isSystemItem);
    
    // Data Quality
    List<ItemsMasterDTO> findDuplicateItems();
    Map<String, Object> validateItemData(String itemId);
    List<String> getDataQualityIssues();
    void fixDataQualityIssues(List<String> issueTypes);
    
    // Search Suggestions
    List<String> getItemNameSuggestions(String partialName, int limit);
    List<String> getMaterialSuggestions(String partialMaterial, int limit);
    List<String> getGradeSuggestions(String partialGrade, int limit);
    
    // Validation Methods
    void validateItemForCreation(CreateItemsMasterRequest request);
    void validateItemForUpdate(String itemId, ItemsMasterDTO itemDTO);
    void validateBulkOperation(List<String> itemIds, String operationType);
}