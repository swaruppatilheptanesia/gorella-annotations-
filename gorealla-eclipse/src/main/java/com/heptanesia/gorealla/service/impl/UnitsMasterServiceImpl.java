package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.dto.project.BulkOperationResult;
import com.heptanesia.gorealla.dto.project.BulkOperationError;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.UnitsMaster;
import com.heptanesia.gorealla.repository.UnitsMasterRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.UnitsMasterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class UnitsMasterServiceImpl implements UnitsMasterService {
    
    private static final Logger logger = LoggerFactory.getLogger(UnitsMasterServiceImpl.class);
    
    @Autowired
    private UnitsMasterRepository unitsMasterRepository;
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    @Override
    public UnitsMasterDTO createUnit(CreateUnitsMasterRequest request) {
        logger.info("Creating new unit: {}", request.getUnitName());
        
        // Validate the request
        validateUnitForCreation(request);
        
        UnitsMaster unit = new UnitsMaster();
        
        // Set basic properties
        unit.setUnitCode(request.getUnitCode());
        unit.setUnitName(request.getUnitName());
        unit.setUnitType(request.getUnitType());
        unit.setUnitCategory(request.getUnitCategory());
        unit.setUnitSymbol(request.getUnitSymbol());
        unit.setUnitDescription(request.getUnitDescription());
        unit.setIsSystemUnit(request.getIsSystemUnit());
        unit.setDisplayOrder(request.getDisplayOrder());
        
        // Set conversion properties
        unit.setConversionFactor(request.getConversionFactor());
        unit.setConversionFormula(request.getConversionFormula());
        
        // Set base unit if provided
        if (request.getBaseUnitId() != null) {
            UnitsMaster baseUnit = getUnitEntityById(request.getBaseUnitId());
            
            // Validate that base unit is of the same type
            if (!baseUnit.getUnitType().equals(request.getUnitType())) {
                throw new BusinessException("Base unit must be of the same type as the unit being created");
            }
            
            // Check for circular dependency
            if (hasCircularDependency(null, request.getBaseUnitId())) {
                throw new BusinessException("Setting this base unit would create a circular dependency");
            }
            
            unit.setBaseUnit(baseUnit);
        }
        
        unit.setInsertUser(getCurrentUserId());
        
        UnitsMaster savedUnit = unitsMasterRepository.save(unit);
        
        logger.info("Created unit with ID: {}", savedUnit.getRecCode());
        return mapEntityToDto(savedUnit);
    }
    
    @Override
    public UnitsMasterDTO updateUnit(String unitId, UnitsMasterDTO unitDTO) {
        logger.info("Updating unit: {}", unitId);
        
        // Validate the update
        validateUnitForUpdate(unitId, unitDTO);
        
        UnitsMaster unit = getUnitEntityById(unitId);
        
        // Update fields
        mapDtoToEntity(unitDTO, unit);
        unit.setUpdateUser(getCurrentUserId());
        
        UnitsMaster updatedUnit = unitsMasterRepository.save(unit);
        
        logger.info("Updated unit: {}", unitId);
        return mapEntityToDto(updatedUnit);
    }
    
    @Override
    @Transactional(readOnly = true)
    public UnitsMasterDTO getUnitById(String unitId) {
        UnitsMaster unit = unitsMasterRepository.findByIdWithDetails(unitId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Unit", unitId));
        return mapEntityToDto(unit);
    }
    
    @Override
    public void deleteUnit(String unitId) {
        logger.info("Deleting unit: {}", unitId);
        
        if (!canDeleteUnit(unitId)) {
            throw new BusinessException("Cannot delete unit - it may be used as a base unit by other units");
        }
        
        UnitsMaster unit = getUnitEntityById(unitId);
        unit.setActiveFlag(false);
        unit.setUpdateUser(getCurrentUserId());
        
        unitsMasterRepository.save(unit);
        
        logger.info("Deleted unit: {}", unitId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<UnitsMasterDTO> searchUnits(String searchTerm, UnitsMasterSearchRequest request, Pageable pageable) {
        logger.info("Searching units with term: '{}' and filters", searchTerm);
        
        Page<UnitsMaster> unitsPage = unitsMasterRepository.searchUnitsWithFilters(
                searchTerm != null && !searchTerm.trim().isEmpty() ? searchTerm.trim() : null,
                request.getUnitType(),
                request.getUnitCategory(),
                request.getBaseUnitId(),
                request.getIsSystemUnit(),
                request.getIsBaseUnit(),
                request.getMinConversionFactor(),
                request.getMaxConversionFactor(),
                request.getIncludeInactive(),
                pageable
        );
        
        return unitsPage.map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<UnitsMasterDTO> getAllUnits(Pageable pageable) {
        return unitsMasterRepository.findAll(pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getUnitsByType(String unitType) {
        return unitsMasterRepository.findByUnitType(unitType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getUnitsByCategory(String unitCategory) {
        return unitsMasterRepository.findByUnitCategory(unitCategory, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getUnitsByTypeAndCategory(String unitType, String unitCategory) {
        return unitsMasterRepository.findByUnitTypeAndCategory(unitType, unitCategory, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getBaseUnits() {
        return unitsMasterRepository.findBaseUnits(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getDerivedUnitsByBaseUnit(String baseUnitId) {
        return unitsMasterRepository.findDerivedUnitsByBaseUnit(baseUnitId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getConvertibleUnits(String unitType, String excludeUnitId) {
        return unitsMasterRepository.findConvertibleUnits(unitType, excludeUnitId != null ? excludeUnitId : "", true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getSystemUnits() {
        return unitsMasterRepository.findByIsSystemUnit(true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getUserDefinedUnits() {
        return unitsMasterRepository.findByIsSystemUnit(false, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void markAsSystemUnit(String unitId, boolean isSystemUnit) {
        UnitsMaster unit = getUnitEntityById(unitId);
        unit.setIsSystemUnit(isSystemUnit);
        unit.setUpdateUser(getCurrentUserId());
        unitsMasterRepository.save(unit);
    }
    
    @Override
    @Transactional(readOnly = true)
    public UnitConversionResponse convertValue(UnitConversionRequest request) {
        logger.info("Converting {} from unit {} to unit {}", request.getValue(), request.getFromUnitId(), request.getToUnitId());
        
        validateConversionRequest(request);
        
        UnitsMaster fromUnit = getUnitEntityById(request.getFromUnitId());
        UnitsMaster toUnit = getUnitEntityById(request.getToUnitId());
        
        // Check if units are convertible (same type)
        if (!areUnitsConvertible(request.getFromUnitId(), request.getToUnitId())) {
            throw new BusinessException("Units are not convertible - they must be of the same type");
        }
        
        BigDecimal convertedValue = performConversion(request.getValue(), fromUnit, toUnit);
        
        // Round to specified precision
        convertedValue = convertedValue.setScale(request.getPrecision(), RoundingMode.HALF_UP);
        
        UnitConversionResponse response = new UnitConversionResponse();
        response.setOriginalValue(request.getValue());
        response.setFromUnitName(fromUnit.getUnitName());
        response.setFromUnitSymbol(fromUnit.getUnitSymbol());
        response.setConvertedValue(convertedValue);
        response.setToUnitName(toUnit.getUnitName());
        response.setToUnitSymbol(toUnit.getUnitSymbol());
        response.setConversionFactor(getConversionFactor(request.getFromUnitId(), request.getToUnitId()));
        response.setIsDirectConversion(fromUnit.getBaseUnit() != null && fromUnit.getBaseUnit().getRecCode().equals(request.getToUnitId()) ||
                                      toUnit.getBaseUnit() != null && toUnit.getBaseUnit().getRecCode().equals(request.getFromUnitId()));
        
        return response;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getConversionFactor(String fromUnitId, String toUnitId) {
        UnitsMaster fromUnit = getUnitEntityById(fromUnitId);
        UnitsMaster toUnit = getUnitEntityById(toUnitId);
        
        if (!areUnitsConvertible(fromUnitId, toUnitId)) {
            throw new BusinessException("Units are not convertible");
        }
        
        // If same unit, factor is 1
        if (fromUnitId.equals(toUnitId)) {
            return BigDecimal.ONE;
        }
        
        // Convert both to base unit first, then calculate factor
        BigDecimal fromToBase = getConversionFactorToBase(fromUnit);
        BigDecimal toToBase = getConversionFactorToBase(toUnit);
        
        return fromToBase.divide(toToBase, 10, RoundingMode.HALF_UP);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean areUnitsConvertible(String fromUnitId, String toUnitId) {
        UnitsMaster fromUnit = getUnitEntityById(fromUnitId);
        UnitsMaster toUnit = getUnitEntityById(toUnitId);
        
        return fromUnit.getUnitType().equals(toUnit.getUnitType());
    }
    
    @Override
    public void updateDisplayOrder(String unitId, Integer displayOrder) {
        unitsMasterRepository.updateDisplayOrder(unitId, displayOrder, getCurrentUserId());
    }
    
    @Override
    public void reorderUnitsInType(String unitType, List<String> orderedUnitIds) {
        for (int i = 0; i < orderedUnitIds.size(); i++) {
            updateDisplayOrder(orderedUnitIds.get(i), i + 1);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Integer getNextDisplayOrder(String unitType) {
        Integer maxOrder = unitsMasterRepository.getMaxDisplayOrderForType(unitType);
        return maxOrder + 1;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isUnitCodeUnique(String unitCode, String excludeId) {
        return !unitsMasterRepository.existsByUnitCodeIgnoreCase(unitCode, 
                excludeId != null ? excludeId : "");
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isUnitNameUnique(String unitName, String excludeId) {
        return !unitsMasterRepository.existsByUnitNameIgnoreCase(unitName,
                excludeId != null ? excludeId : "");
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteUnit(String unitId) {
        return unitsMasterRepository.canDeleteUnit(unitId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasCircularDependency(String unitId, String newBaseUnitId) {
        if (newBaseUnitId == null) {
            return false;
        }
        
        if (unitId != null && unitId.equals(newBaseUnitId)) {
            return true;
        }
        
        Integer hasCircular = unitsMasterRepository.checkCircularDependency(newBaseUnitId);
        return hasCircular != null && hasCircular > 0;
    }
    
    // Bulk Operations
    
    @Override
    public BulkOperationResult<UnitsMasterDTO> bulkCreateUnits(BulkUnitCreateRequest request) {
        logger.info("Bulk creating {} units", request.getUnits().size());
        
        BulkOperationResult<UnitsMasterDTO> result = new BulkOperationResult<>();
        List<UnitsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            // Validate all units first
            for (CreateUnitsMasterRequest unit : request.getUnits()) {
                try {
                    validateUnitForCreation(unit);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        unit.getUnitCode(), unit.getUnitName(),
                        "VALIDATION_ERROR", e.getMessage()
                    ));
                }
            }
            
            // If validation-only mode, return results
            if (request.getValidateOnly()) {
                result.setSuccess(errors.isEmpty());
                result.setTotalProcessed(request.getUnits().size());
                result.setSuccessCount(request.getUnits().size() - errors.size());
                result.setFailureCount(errors.size());
                result.setErrors(errors);
                result.setMessage("Validation completed");
                return result;
            }
            
            // Process each unit
            for (CreateUnitsMasterRequest unit : request.getUnits()) {
                try {
                    // Skip duplicates if requested
                    if (request.getSkipDuplicates() && !isUnitCodeUnique(unit.getUnitCode(), null)) {
                        continue;
                    }
                    
                    UnitsMasterDTO createdUnit = createUnit(unit);
                    successItems.add(createdUnit);
                    
                } catch (Exception e) {
                    logger.error("Error creating unit: {}", unit.getUnitName(), e);
                    errors.add(new BulkOperationError(
                        unit.getUnitCode(), unit.getUnitName(),
                        "CREATION_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getUnits().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Created %d of %d units successfully", 
                                           successItems.size(), request.getUnits().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk create operation failed", e);
            throw new ServerErrorException("Bulk create operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<UnitsMasterDTO> bulkUpdateDisplayOrder(BulkUnitDisplayOrderUpdateRequest request) {
        logger.info("Bulk updating display order for {} units", request.getUnits().size());
        
        BulkOperationResult<UnitsMasterDTO> result = new BulkOperationResult<>();
        List<UnitsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            for (BulkUnitDisplayOrderUpdateRequest.UnitDisplayOrderItem item : request.getUnits()) {
                try {
                    updateDisplayOrder(item.getUnitId(), item.getDisplayOrder());
                    UnitsMasterDTO unit = getUnitById(item.getUnitId());
                    successItems.add(unit);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        item.getUnitId(), "Unknown",
                        "UPDATE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getUnits().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Updated display order for %d of %d units successfully", 
                                           successItems.size(), request.getUnits().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk display order update operation failed", e);
            throw new ServerErrorException("Bulk display order update operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<UnitsMasterDTO> bulkUpdateConversionProperties(BulkUnitConversionUpdateRequest request) {
        logger.info("Bulk updating conversion properties for {} units", request.getUnitIds().size());
        
        BulkOperationResult<UnitsMasterDTO> result = new BulkOperationResult<>();
        List<UnitsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            unitsMasterRepository.batchUpdateConversionProperties(
                request.getUnitIds(),
                request.getBaseUnitId(),
                request.getConversionFactor(),
                request.getConversionFormula(),
                getCurrentUserId()
            );
            
            // Fetch updated units
            for (String unitId : request.getUnitIds()) {
                try {
                    UnitsMasterDTO unit = getUnitById(unitId);
                    successItems.add(unit);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        unitId, "Unknown",
                        "UPDATE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getUnitIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Updated conversion properties for %d of %d units successfully", 
                                           successItems.size(), request.getUnitIds().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk conversion properties update operation failed", e);
            throw new ServerErrorException("Bulk conversion properties update operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<String> bulkDeleteUnits(BulkUnitDeleteRequest request) {
        logger.info("Bulk deleting {} units, force: {}", request.getUnitIds().size(), request.getForce());
        
        BulkOperationResult<String> result = new BulkOperationResult<>();
        List<String> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            for (String unitId : request.getUnitIds()) {
                try {
                    if (!request.getForce() && !canDeleteUnit(unitId)) {
                        UnitsMaster unit = getUnitEntityById(unitId);
                        errors.add(new BulkOperationError(
                            unitId, unit.getUnitCode(), unit.getUnitName(),
                            "CANNOT_DELETE Unit has dependencies or references"
                        ));
                        continue;
                    }
                    
                    deleteUnit(unitId);
                    successItems.add(unitId);
                    
                } catch (Exception e) {
                    logger.error("Error deleting unit: {}", unitId, e);
                    errors.add(new BulkOperationError(
                        unitId, "Unknown",
                        "DELETE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getUnitIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Deleted %d of %d units successfully", 
                                           successItems.size(), request.getUnitIds().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk delete operation failed", e);
            throw new ServerErrorException("Bulk delete operation failed: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getAllUnitTypes() {
        return unitsMasterRepository.findAllUnitTypes(true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getAllUnitCategories() {
        return unitsMasterRepository.findAllUnitCategories(true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getAllUnitSymbols() {
        return unitsMasterRepository.findAllUnitSymbols(true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, List<UnitsMasterDTO>> getUnitsByTypeGrouped() {
        List<UnitsMaster> allUnits = unitsMasterRepository.findAllByDisplayOrder(true);
        
        return allUnits.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.groupingBy(UnitsMasterDTO::getUnitType));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUnitStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        long totalUnits = unitsMasterRepository.count();
        statistics.put("totalUnits", totalUnits);
        
        // Get statistics by type
        List<Object[]> typeStats = unitsMasterRepository.getUnitStatisticsByType(true);
        List<Map<String, Object>> typeData = new ArrayList<>();
        
        for (Object[] stat : typeStats) {
            Map<String, Object> typeMap = new HashMap<>();
            typeMap.put("unitType", stat[0]);
            typeMap.put("totalCount", stat[1]);
            typeMap.put("baseUnits", stat[2]);
            typeMap.put("derivedUnits", stat[3]);
            typeMap.put("systemUnits", stat[4]);
            typeData.add(typeMap);
        }
        
        statistics.put("typeStatistics", typeData);
        
        // Get conversion factor statistics
        Object[] conversionStats = unitsMasterRepository.getConversionFactorStatistics(true);
        Map<String, Object> conversionData = new HashMap<>();
        conversionData.put("baseUnits", conversionStats[0]);
        conversionData.put("smallerUnits", conversionStats[1]);
        conversionData.put("largerUnits", conversionStats[2]);
        conversionData.put("totalUnits", conversionStats[3]);
        conversionData.put("avgConversionFactor", conversionStats[4]);
        conversionData.put("minConversionFactor", conversionStats[5]);
        conversionData.put("maxConversionFactor", conversionStats[6]);
        statistics.put("conversionStatistics", conversionData);
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUnitStatisticsByType() {
        Map<String, Object> statistics = new HashMap<>();
        
        List<Object[]> typeStats = unitsMasterRepository.getUnitStatisticsByType(true);
        List<Map<String, Object>> typeData = new ArrayList<>();
        
        for (Object[] stat : typeStats) {
            Map<String, Object> typeMap = new HashMap<>();
            typeMap.put("unitType", stat[0]);
            typeMap.put("totalCount", stat[1]);
            typeMap.put("baseUnits", stat[2]);
            typeMap.put("derivedUnits", stat[3]);
            typeMap.put("systemUnits", stat[4]);
            typeData.add(typeMap);
        }
        
        statistics.put("typeStatistics", typeData);
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUnitStatisticsByCategory() {
        Map<String, Object> statistics = new HashMap<>();
        
        List<Object[]> categoryStats = unitsMasterRepository.getUnitStatisticsByCategory(true);
        List<Map<String, Object>> categoryData = new ArrayList<>();
        
        for (Object[] stat : categoryStats) {
            Map<String, Object> categoryMap = new HashMap<>();
            categoryMap.put("unitCategory", stat[0]);
            categoryMap.put("unitCount", stat[1]);
            categoryMap.put("avgConversionFactor", stat[2]);
            categoryData.add(categoryMap);
        }
        
        statistics.put("categoryStatistics", categoryData);
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getConversionFactorStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        Object[] conversionStats = unitsMasterRepository.getConversionFactorStatistics(true);
        statistics.put("baseUnits", conversionStats[0]);
        statistics.put("smallerUnits", conversionStats[1]);
        statistics.put("largerUnits", conversionStats[2]);
        statistics.put("totalUnits", conversionStats[3]);
        statistics.put("avgConversionFactor", conversionStats[4]);
        statistics.put("minConversionFactor", conversionStats[5]);
        statistics.put("maxConversionFactor", conversionStats[6]);
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getUnitsWithMissingInformation() {
        return unitsMasterRepository.findUnitsWithMissingInformation(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getUnitsWithComplexConversions() {
        return unitsMasterRepository.findUnitsWithComplexConversions(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getRecentlyAddedUnits(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return unitsMasterRepository.findRecentlyAddedUnits(true, pageable)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> validateUnitData(String unitId) {
        Map<String, Object> validation = new HashMap<>();
        UnitsMaster unit = getUnitEntityById(unitId);
        
        List<String> issues = new ArrayList<>();
        
        if (unit.getUnitSymbol() == null || unit.getUnitSymbol().isEmpty()) {
            issues.add("Missing unit symbol");
        }
        if (unit.getUnitDescription() == null || unit.getUnitDescription().isEmpty()) {
            issues.add("Missing unit description");
        }
        if (unit.getUnitCategory() == null) {
            issues.add("Missing unit category");
        }
        if (unit.getBaseUnit() == null && unit.getConversionFactor().compareTo(BigDecimal.ONE) != 0) {
            issues.add("Base unit should have conversion factor of 1.0");
        }
        if (unit.getBaseUnit() != null && unit.getConversionFactor().compareTo(BigDecimal.ZERO) <= 0) {
            issues.add("Derived unit must have positive conversion factor");
        }
        
        validation.put("issues", issues);
        validation.put("isValid", issues.isEmpty());
        validation.put("unitId", unitId);
        
        return validation;
    }
    
    // Placeholder implementations for remaining methods
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getDataQualityIssues() {
        List<String> issues = new ArrayList<>();
        
        // Find units with missing information
        List<UnitsMaster> unitsWithMissingInfo = unitsMasterRepository.findUnitsWithMissingInformation(true);
        if (!unitsWithMissingInfo.isEmpty()) {
            issues.add(String.format("%d units have missing information", unitsWithMissingInfo.size()));
        }
        
        // Add more quality checks as needed
        return issues;
    }
    
    @Override
    public void fixDataQualityIssues(List<String> issueTypes) {
        logger.info("Fixing data quality issues: {}", issueTypes);
        // Implementation would depend on specific issue types
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUnitHierarchy(String unitType) {
        Map<String, Object> hierarchy = new HashMap<>();
        
        List<UnitsMaster> baseUnits = unitsMasterRepository.findByUnitType(unitType, true)
                .stream()
                .filter(unit -> unit.getBaseUnit() == null)
                .collect(Collectors.toList());
        
        List<Map<String, Object>> hierarchyData = new ArrayList<>();
        
        for (UnitsMaster baseUnit : baseUnits) {
            Map<String, Object> baseUnitData = new HashMap<>();
            baseUnitData.put("unit", mapEntityToDto(baseUnit));
            
            List<UnitsMaster> derivedUnits = unitsMasterRepository.findDerivedUnitsByBaseUnit(baseUnit.getRecCode(), true);
            baseUnitData.put("derivedUnits", derivedUnits.stream().map(this::mapEntityToDto).collect(Collectors.toList()));
            
            hierarchyData.add(baseUnitData);
        }
        
        hierarchy.put("unitType", unitType);
        hierarchy.put("hierarchy", hierarchyData);
        
        return hierarchy;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> getUnitPath(String unitId) {
        List<UnitsMasterDTO> path = new ArrayList<>();
        UnitsMaster unit = getUnitEntityById(unitId);
        
        path.add(mapEntityToDto(unit));
        
        // Traverse up to base unit
        while (unit.getBaseUnit() != null) {
            unit = unit.getBaseUnit();
            path.add(0, mapEntityToDto(unit)); // Add at beginning to show path from base to target
        }
        
        return path;
    }
    
    @Override
    public void validateUnitHierarchy(String unitType) {
        // Implementation would validate the hierarchy for circular dependencies, etc.
        logger.info("Validating unit hierarchy for type: {}", unitType);
    }
    
    @Override
    public Map<String, Object> exportUnits(List<String> unitIds, String exportFormat) {
        Map<String, Object> result = new HashMap<>();
        result.put("exportFormat", exportFormat);
        result.put("unitCount", unitIds != null ? unitIds.size() : 0);
        result.put("status", "Export initiated");
        return result;
    }
    
    @Override
    public BulkOperationResult<UnitsMasterDTO> importUnits(String importData, String importFormat, boolean validateOnly) {
        throw new UnsupportedOperationException("Import functionality not yet implemented");
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UnitsMasterDTO> suggestUnitsForType(String unitType, String query) {
        // Implementation would provide intelligent suggestions
        return getUnitsByType(unitType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getCommonConversions(String fromUnitId) {
        Map<String, BigDecimal> conversions = new HashMap<>();
        
        UnitsMaster fromUnit = getUnitEntityById(fromUnitId);
        List<UnitsMaster> convertibleUnits = unitsMasterRepository.findConvertibleUnits(
                fromUnit.getUnitType(), fromUnitId, true);
        
        for (UnitsMaster toUnit : convertibleUnits) {
            BigDecimal factor = getConversionFactor(fromUnitId, toUnit.getRecCode());
            conversions.put(toUnit.getUnitName(), factor);
        }
        
        return conversions;
    }
    
    @Override
    public void optimizeDisplayOrders(String unitType) {
        List<UnitsMaster> units = unitsMasterRepository.findByUnitType(unitType, true);
        
        // Sort by current display order, then by name
        units.sort((u1, u2) -> {
            int orderCompare = Integer.compare(u1.getDisplayOrder(), u2.getDisplayOrder());
            return orderCompare != 0 ? orderCompare : u1.getUnitName().compareTo(u2.getUnitName());
        });
        
        // Reassign display orders in increments of 10
        for (int i = 0; i < units.size(); i++) {
            updateDisplayOrder(units.get(i).getRecCode(), (i + 1) * 10);
        }
    }
    
    // Placeholder implementations for conversion history and favorites
    
    @Override
    public void saveConversionToHistory(String fromUnitId, String toUnitId, BigDecimal value, BigDecimal result) {
        // Implementation would save to a conversion history table
        logger.info("Saving conversion to history: {} {} -> {} {}", value, fromUnitId, result, toUnitId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getConversionHistory(int limit) {
        // Implementation would fetch from conversion history table
        return new ArrayList<>();
    }
    
    @Override
    public void addToFavoriteConversions(String fromUnitId, String toUnitId) {
        // Implementation would save to favorite conversions table
        logger.info("Adding to favorite conversions: {} -> {}", fromUnitId, toUnitId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getFavoriteConversions() {
        // Implementation would fetch from favorite conversions table
        return new ArrayList<>();
    }
    
    // Validation Methods
    
    @Override
    public void validateUnitForCreation(CreateUnitsMasterRequest request) {
        // Check unit code uniqueness
        if (!isUnitCodeUnique(request.getUnitCode(), null)) {
            throw new DuplicateResourceException("Unit", "unitCode", request.getUnitCode());
        }
        
        // Check unit name uniqueness
        if (!isUnitNameUnique(request.getUnitName(), null)) {
            throw new DuplicateResourceException("Unit", "unitName", request.getUnitName());
        }
        
        // Check base unit exists if provided
        if (request.getBaseUnitId() != null) {
            UnitsMaster baseUnit = unitsMasterRepository.findById(request.getBaseUnitId())
                    .orElseThrow(() -> new ResourceNotFoundException("Base Unit", request.getBaseUnitId()));
            
            // Check same type
            if (!baseUnit.getUnitType().equals(request.getUnitType())) {
                throw new BusinessException("Base unit must be of the same type");
            }
        }
    }
    
    @Override
    public void validateUnitForUpdate(String unitId, UnitsMasterDTO unitDTO) {
        // Check unit code uniqueness if changed
        if (unitDTO.getUnitCode() != null) {
            if (!isUnitCodeUnique(unitDTO.getUnitCode(), unitId)) {
                throw new DuplicateResourceException("Unit", "unitCode", unitDTO.getUnitCode());
            }
        }
        
        // Check unit name uniqueness if changed
        if (unitDTO.getUnitName() != null) {
            if (!isUnitNameUnique(unitDTO.getUnitName(), unitId)) {
                throw new DuplicateResourceException("Unit", "unitName", unitDTO.getUnitName());
            }
        }
        
        // Check base unit if specified
        if (unitDTO.getBaseUnitId() != null) {
            if (!unitsMasterRepository.existsById(unitDTO.getBaseUnitId())) {
                throw new ResourceNotFoundException("Base Unit", unitDTO.getBaseUnitId());
            }
            
            // Check for circular dependency
            if (hasCircularDependency(unitId, unitDTO.getBaseUnitId())) {
                throw new BusinessException("Setting this base unit would create a circular dependency");
            }
        }
    }
    
    @Override
    public void validateBulkOperation(List<String> unitIds, String operationType) {
        // Validate that all units exist and are active
        for (String unitId : unitIds) {
            if (!unitsMasterRepository.existsById(unitId)) {
                throw new ResourceNotFoundException("Unit", unitId);
            }
        }
        
        // Additional validation based on operation type
        switch (operationType.toLowerCase()) {
            case "delete":
                // Check if units can be deleted
                for (String unitId : unitIds) {
                    if (!canDeleteUnit(unitId)) {
                        throw new BusinessException("Some units cannot be deleted due to dependencies");
                    }
                }
                break;
            default:
                break;
        }
    }
    
    @Override
    public void validateConversionRequest(UnitConversionRequest request) {
        if (request.getValue().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Value cannot be negative");
        }
        
        if (request.getPrecision() < 0 || request.getPrecision() > 10) {
            throw new ValidationException("Precision must be between 0 and 10");
        }
        
        // Check that units exist
        if (!unitsMasterRepository.existsById(request.getFromUnitId())) {
            throw new ResourceNotFoundException("From Unit", request.getFromUnitId());
        }
        
        if (!unitsMasterRepository.existsById(request.getToUnitId())) {
            throw new ResourceNotFoundException("To Unit", request.getToUnitId());
        }
    }
    
    // Helper methods
    
    private UnitsMaster getUnitEntityById(String unitId) {
        return unitsMasterRepository.findById(unitId)
                .filter(UnitsMaster::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Unit", unitId));
    }
    
    private BigDecimal performConversion(BigDecimal value, UnitsMaster fromUnit, UnitsMaster toUnit) {
        if (fromUnit.getRecCode().equals(toUnit.getRecCode())) {
            return value;
        }
        
        // Convert to base unit first
        BigDecimal baseValue = convertToBaseUnit(value, fromUnit);
        
        // Convert from base unit to target unit
        return convertFromBaseUnit(baseValue, toUnit);
    }
    
    private BigDecimal convertToBaseUnit(BigDecimal value, UnitsMaster unit) {
        if (unit.getBaseUnit() == null) {
            return value; // Already base unit
        }
        
        // Apply conversion factor
        BigDecimal converted = value.multiply(unit.getConversionFactor());
        
        // If unit has a base unit, continue conversion
        if (unit.getBaseUnit() != null) {
            converted = convertToBaseUnit(converted, unit.getBaseUnit());
        }
        
        return converted;
    }
    
    private BigDecimal convertFromBaseUnit(BigDecimal value, UnitsMaster unit) {
        if (unit.getBaseUnit() == null) {
            return value; // Already base unit
        }
        
        // Convert from base to this unit's base first
        BigDecimal converted = convertFromBaseUnit(value, unit.getBaseUnit());
        
        // Apply inverse conversion factor
        return converted.divide(unit.getConversionFactor(), 10, RoundingMode.HALF_UP);
    }
    
    private BigDecimal getConversionFactorToBase(UnitsMaster unit) {
        if (unit.getBaseUnit() == null) {
            return BigDecimal.ONE;
        }
        
        BigDecimal factor = unit.getConversionFactor();
        if (unit.getBaseUnit() != null) {
            factor = factor.multiply(getConversionFactorToBase(unit.getBaseUnit()));
        }
        
        return factor;
    }
    
    private UnitsMasterDTO mapEntityToDto(UnitsMaster entity) {
        UnitsMasterDTO dto = new UnitsMasterDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setUnitCode(entity.getUnitCode());
        dto.setUnitName(entity.getUnitName());
        dto.setUnitType(entity.getUnitType());
        dto.setUnitCategory(entity.getUnitCategory());
        dto.setBaseUnitId(entity.getBaseUnit() != null ? entity.getBaseUnit().getRecCode() : null);
        dto.setBaseUnitName(entity.getBaseUnit() != null ? entity.getBaseUnit().getUnitName() : null);
        dto.setBaseUnitSymbol(entity.getBaseUnit() != null ? entity.getBaseUnit().getUnitSymbol() : null);
        dto.setConversionFactor(entity.getConversionFactor());
        dto.setConversionFormula(entity.getConversionFormula());
        dto.setUnitSymbol(entity.getUnitSymbol());
        dto.setUnitDescription(entity.getUnitDescription());
        dto.setIsSystemUnit(entity.getIsSystemUnit());
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Set computed fields
        dto.setIsBaseUnit(entity.getBaseUnit() == null);
        dto.setDerivedUnitsCount(unitsMasterRepository.countDerivedUnits(entity.getRecCode(), true).intValue());
        dto.setFullDisplayName(buildFullDisplayName(entity));
        
        return dto;
    }
    
    private void mapDtoToEntity(UnitsMasterDTO dto, UnitsMaster entity) {
        if (dto.getUnitCode() != null) entity.setUnitCode(dto.getUnitCode());
        if (dto.getUnitName() != null) entity.setUnitName(dto.getUnitName());
        if (dto.getUnitType() != null) entity.setUnitType(dto.getUnitType());
        if (dto.getUnitCategory() != null) entity.setUnitCategory(dto.getUnitCategory());
        if (dto.getConversionFactor() != null) entity.setConversionFactor(dto.getConversionFactor());
        if (dto.getConversionFormula() != null) entity.setConversionFormula(dto.getConversionFormula());
        if (dto.getUnitSymbol() != null) entity.setUnitSymbol(dto.getUnitSymbol());
        if (dto.getUnitDescription() != null) entity.setUnitDescription(dto.getUnitDescription());
        if (dto.getIsSystemUnit() != null) entity.setIsSystemUnit(dto.getIsSystemUnit());
        if (dto.getDisplayOrder() != null) entity.setDisplayOrder(dto.getDisplayOrder());
        
        // Handle base unit update
        if (dto.getBaseUnitId() != null) {
            UnitsMaster baseUnit = getUnitEntityById(dto.getBaseUnitId());
            entity.setBaseUnit(baseUnit);
        }
    }
    
    private String buildFullDisplayName(UnitsMaster unit) {
        if (unit.getUnitSymbol() != null && !unit.getUnitSymbol().isEmpty()) {
            return String.format("%s (%s)", unit.getUnitName(), unit.getUnitSymbol());
        }
        return unit.getUnitName();
    }
}