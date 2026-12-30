package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.dto.project.BulkOperationResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface UnitsMasterService {
    
    // CRUD Operations
    UnitsMasterDTO createUnit(CreateUnitsMasterRequest request);
    UnitsMasterDTO updateUnit(String unitId, UnitsMasterDTO unitDTO);
    UnitsMasterDTO getUnitById(String unitId);
    void deleteUnit(String unitId);
    
    // Search and Filtering
    Page<UnitsMasterDTO> searchUnits(String searchTerm, UnitsMasterSearchRequest request, Pageable pageable);
    Page<UnitsMasterDTO> getAllUnits(Pageable pageable);
    List<UnitsMasterDTO> getUnitsByType(String unitType);
    List<UnitsMasterDTO> getUnitsByCategory(String unitCategory);
    List<UnitsMasterDTO> getUnitsByTypeAndCategory(String unitType, String unitCategory);
    
    // Base and Derived Units
    List<UnitsMasterDTO> getBaseUnits();
    List<UnitsMasterDTO> getDerivedUnitsByBaseUnit(String baseUnitId);
    List<UnitsMasterDTO> getConvertibleUnits(String unitType, String excludeUnitId);
    
    // System Units
    List<UnitsMasterDTO> getSystemUnits();
    List<UnitsMasterDTO> getUserDefinedUnits();
    void markAsSystemUnit(String unitId, boolean isSystemUnit);
    
    // Conversion Utilities
    UnitConversionResponse convertValue(UnitConversionRequest request);
    BigDecimal getConversionFactor(String fromUnitId, String toUnitId);
    boolean areUnitsConvertible(String fromUnitId, String toUnitId);
    
    // Display Order Management
    void updateDisplayOrder(String unitId, Integer displayOrder);
    void reorderUnitsInType(String unitType, List<String> orderedUnitIds);
    Integer getNextDisplayOrder(String unitType);
    
    // Validation
    boolean isUnitCodeUnique(String unitCode, String excludeId);
    boolean isUnitNameUnique(String unitName, String excludeId);
    boolean canDeleteUnit(String unitId);
    boolean hasCircularDependency(String unitId, String newBaseUnitId);
    
    // Bulk Operations
    BulkOperationResult<UnitsMasterDTO> bulkCreateUnits(BulkUnitCreateRequest request);
    BulkOperationResult<UnitsMasterDTO> bulkUpdateDisplayOrder(BulkUnitDisplayOrderUpdateRequest request);
    BulkOperationResult<UnitsMasterDTO> bulkUpdateConversionProperties(BulkUnitConversionUpdateRequest request);
    BulkOperationResult<String> bulkDeleteUnits(BulkUnitDeleteRequest request);
    
    // Metadata and Properties
    List<String> getAllUnitTypes();
    List<String> getAllUnitCategories();
    List<String> getAllUnitSymbols();
    Map<String, List<UnitsMasterDTO>> getUnitsByTypeGrouped();
    
    // Analytics and Reporting
    Map<String, Object> getUnitStatistics();
    Map<String, Object> getUnitStatisticsByType();
    Map<String, Object> getUnitStatisticsByCategory();
    Map<String, Object> getConversionFactorStatistics();
    
    // Data Quality and Maintenance
    List<UnitsMasterDTO> getUnitsWithMissingInformation();
    List<UnitsMasterDTO> getUnitsWithComplexConversions();
    List<UnitsMasterDTO> getRecentlyAddedUnits(int limit);
    Map<String, Object> validateUnitData(String unitId);
    List<String> getDataQualityIssues();
    void fixDataQualityIssues(List<String> issueTypes);
    
    // Hierarchy Management
    Map<String, Object> getUnitHierarchy(String unitType);
    List<UnitsMasterDTO> getUnitPath(String unitId);
    void validateUnitHierarchy(String unitType);
    
    // Import/Export
    Map<String, Object> exportUnits(List<String> unitIds, String exportFormat);
    BulkOperationResult<UnitsMasterDTO> importUnits(String importData, String importFormat, boolean validateOnly);
    
    // Advanced Features
    List<UnitsMasterDTO> suggestUnitsForType(String unitType, String query);
    Map<String, BigDecimal> getCommonConversions(String fromUnitId);
    void optimizeDisplayOrders(String unitType);
    
    // Unit Conversion History and Favorites
    void saveConversionToHistory(String fromUnitId, String toUnitId, BigDecimal value, BigDecimal result);
    List<Map<String, Object>> getConversionHistory(int limit);
    void addToFavoriteConversions(String fromUnitId, String toUnitId);
    List<Map<String, Object>> getFavoriteConversions();
    
    // Validation Methods
    void validateUnitForCreation(CreateUnitsMasterRequest request);
    void validateUnitForUpdate(String unitId, UnitsMasterDTO unitDTO);
    void validateBulkOperation(List<String> unitIds, String operationType);
    void validateConversionRequest(UnitConversionRequest request);
}