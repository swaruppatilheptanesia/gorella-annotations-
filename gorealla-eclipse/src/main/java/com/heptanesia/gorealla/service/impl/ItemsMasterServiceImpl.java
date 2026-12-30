package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.dto.project.BulkOperationError;
import com.heptanesia.gorealla.dto.project.BulkOperationResult;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.ItemsMasterService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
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
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ItemsMasterServiceImpl implements ItemsMasterService {
    
    private static final Logger logger = LoggerFactory.getLogger(ItemsMasterServiceImpl.class);
    
    @Autowired
    private ItemsMasterRepository itemsMasterRepository;
    
    @Autowired
    private ItemCategoriesRepository itemCategoriesRepository;
    
    @Autowired
    private VendorsRepository vendorsRepository;
    
    @Autowired
    private UnitsMasterRepository unitsMasterRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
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
    public ItemsMasterDTO createItem(CreateItemsMasterRequest request) {
        logger.info("Creating new item: {}", request.getItemName());
        
        // Validate the request
        validateItemForCreation(request);
        
        ItemsMaster item = new ItemsMaster();
        
        // Set item code - generate if not provided
        if (request.getItemCode() != null && !request.getItemCode().trim().isEmpty()) {
            if (!isItemCodeUnique(request.getItemCode(), null)) {
                throw new DuplicateResourceException("Item", "itemCode", request.getItemCode());
            }
            item.setItemCode(request.getItemCode());
        } else {
            item.setItemCode(generateItemCode());
        }
        
        // Set basic properties
        item.setItemName(request.getItemName());
        item.setItemDescription(request.getItemDescription());
        item.setTechnicalSpecifications(request.getTechnicalSpecifications());
        
        // Set item category
        ItemCategories itemCategory = itemCategoriesRepository.findById(request.getItemCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("ItemCategory", request.getItemCategoryId()));
        item.setItemCategory(itemCategory);
        
        // Set base unit
        UnitsMaster baseUnit = unitsMasterRepository.findById(request.getBaseUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("BaseUnit", request.getBaseUnitId()));
        item.setBaseUnit(baseUnit);
        
        // Set physical properties
        item.setDimensions(request.getDimensions());
        item.setWeight(request.getWeight());
        item.setVolume(request.getVolume());
        item.setMaterial(request.getMaterial());
        item.setColor(request.getColor());
        item.setGrade(request.getGrade());
        
        // Set standards
        item.setIsiStandard(request.getIsiStandard());
        item.setBisStandard(request.getBisStandard());
        item.setOtherStandards(request.getOtherStandards());
        item.setHsnCode(request.getHsnCode());
        
        // Set procurement properties
        item.setIsTestingRequired(request.getIsTestingRequired());
        item.setIsSampleRequired(request.getIsSampleRequired());
        item.setIsQRTrackingRequired(request.getIsQRTrackingRequired());
        item.setIsSerialNumberRequired(request.getIsSerialNumberRequired());
        item.setShelfLife(request.getShelfLife());
        item.setMinOrderQuantity(request.getMinOrderQuantity());
        
        // Set cost information
        item.setEstimatedCost(request.getEstimatedCost());
        item.setLastPurchaseRate(request.getLastPurchaseRate());
        item.setLastPurchaseDate(request.getLastPurchaseDate());
        
        // Set preferred vendor if provided
        if (request.getPreferredVendorId() != null) {
            Vendors preferredVendor = vendorsRepository.findById(request.getPreferredVendorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vendor", request.getPreferredVendorId()));
            item.setPreferredVendor(preferredVendor);
        }
        
        // Set inventory properties
        item.setReorderLevel(request.getReorderLevel());
        item.setMaxStockLevel(request.getMaxStockLevel());
        item.setSafetyStock(request.getSafetyStock());
        
        // Set status and metadata
        item.setItemStatus(request.getItemStatus());
        item.setIsSystemItem(request.getIsSystemItem());
        item.setItemNotes(request.getItemNotes());
        
        // Set JSON fields
        if (request.getAlternateUnits() != null) {
            item.setAlternateUnits(convertListToJson(request.getAlternateUnits()));
        }
        if (request.getItemMetadata() != null) {
            item.setItemMetadata(convertMapToJson(request.getItemMetadata()));
        }
        
        item.setInsertUser(getCurrentUserId());
        
        ItemsMaster savedItem = itemsMasterRepository.save(item);
        
        logger.info("Created item with ID: {}", savedItem.getRecCode());
        return mapEntityToDto(savedItem);
    }
    
    @Override
    public ItemsMasterDTO updateItem(String itemId, ItemsMasterDTO itemDTO) {
        logger.info("Updating item: {}", itemId);
        
        // Validate the update
        validateItemForUpdate(itemId, itemDTO);
        
        ItemsMaster item = getItemEntityById(itemId);
        
        // Update fields
        mapDtoToEntity(itemDTO, item);
        item.setUpdateUser(getCurrentUserId());
        
        ItemsMaster updatedItem = itemsMasterRepository.save(item);
        
        logger.info("Updated item: {}", itemId);
        return mapEntityToDto(updatedItem);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ItemsMasterDTO getItemById(String itemId) {
        ItemsMaster item = itemsMasterRepository.findByIdWithDetails(itemId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Item", itemId));
        return mapEntityToDto(item);
    }
    
    @Override
    public void deleteItem(String itemId) {
        logger.info("Deleting item: {}", itemId);
        
        if (!canDeleteItem(itemId)) {
            throw new BusinessException("Cannot delete item - it may be referenced by orders or other entities");
        }
        
        ItemsMaster item = getItemEntityById(itemId);
        item.setActiveFlag(false);
        item.setUpdateUser(getCurrentUserId());
        
        itemsMasterRepository.save(item);
        
        logger.info("Deleted item: {}", itemId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ItemsMasterDTO> searchItems(String searchTerm, ItemsMasterSearchRequest request, Pageable pageable) {
        logger.info("Searching items with term: '{}' and filters", searchTerm);
        
        Page<ItemsMaster> itemsPage = itemsMasterRepository.searchItemsWithFilters(
                searchTerm != null && !searchTerm.trim().isEmpty() ? searchTerm.trim() : null,
                request.getItemCategoryId(),
                request.getBaseUnitId(),
                request.getMaterial(),
                request.getGrade(),
                request.getItemStatus(),
                request.getIsiStandard(),
                request.getBisStandard(),
                request.getHsnCode(),
                request.getIsTestingRequired(),
                request.getIsSampleRequired(),
                request.getIsQRTrackingRequired(),
                request.getIsSerialNumberRequired(),
                request.getPreferredVendorId(),
                request.getMinCost(),
                request.getMaxCost(),
                request.getMinWeight(),
                request.getMaxWeight(),
                request.getColor(),
                request.getMinReorderLevel(),
                request.getMaxReorderLevel(),
                request.getIsSystemItem(),
                request.getIncludeInactive(),
                pageable
        );
        
        return itemsPage.map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ItemsMasterDTO> getAllItems(Pageable pageable) {
        return itemsMasterRepository.findAll(pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByCategory(String categoryId) {
        return itemsMasterRepository.findByItemCategoryId(categoryId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByBaseUnit(String baseUnitId) {
        return itemsMasterRepository.findByBaseUnitId(baseUnitId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByStatus(String status) {
        return itemsMasterRepository.findByItemStatus(status, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByMaterialAndGrade(String material, String grade) {
        return itemsMasterRepository.findByMaterialAndGrade(material, grade, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByHsnCode(String hsnCode) {
        return itemsMasterRepository.findByHsnCode(hsnCode, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByPreferredVendor(String vendorId) {
        return itemsMasterRepository.findByPreferredVendorId(vendorId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByUnitType(String unitType) {
        return itemsMasterRepository.findByUnitType(unitType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByTestingRequirements(Boolean isTestingRequired, Boolean isSampleRequired, 
                                                             Boolean isQRTrackingRequired, Boolean isSerialNumberRequired) {
        return itemsMasterRepository.findByTestingRequirements(isTestingRequired, isSampleRequired, 
                isQRTrackingRequired, isSerialNumberRequired, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsRequiringTesting() {
        return getItemsByTestingRequirements(true, null, null, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsRequiringSamples() {
        return getItemsByTestingRequirements(null, true, null, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsRequiringQRTracking() {
        return getItemsByTestingRequirements(null, null, true, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsRequiringSerialNumbers() {
        return getItemsByTestingRequirements(null, null, null, true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsRequiringReorder() {
        return itemsMasterRepository.findItemsRequiringReorder(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByCostRange(BigDecimal minCost, BigDecimal maxCost) {
        return itemsMasterRepository.findByCostRange(minCost, maxCost, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsWithMissingInformation() {
        return itemsMasterRepository.findItemsWithMissingInformation(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getRecentlyAddedItems(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return itemsMasterRepository.findRecentlyAddedItems(true, pageable)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Unit Management Methods
    
    @Override
    @Transactional(readOnly = true)
    public Long getItemCountByBaseUnit(String baseUnitId) {
        return itemsMasterRepository.countByBaseUnitId(baseUnitId, true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteBaseUnit(String baseUnitId) {
        return itemsMasterRepository.canDeleteBaseUnit(baseUnitId);
    }
    
    @Override
    public void updateItemBaseUnit(String itemId, String baseUnitId) {
        logger.info("Updating base unit for item: {} to unit: {}", itemId, baseUnitId);
        
        ItemsMaster item = getItemEntityById(itemId);
        UnitsMaster baseUnit = unitsMasterRepository.findById(baseUnitId)
                .orElseThrow(() -> new ResourceNotFoundException("BaseUnit", baseUnitId));
        
        item.setBaseUnit(baseUnit);
        item.setUpdateUser(getCurrentUserId());
        
        itemsMasterRepository.save(item);
        
        logger.info("Updated base unit for item: {}", itemId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isItemCodeUnique(String itemCode, String excludeId) {
        return !itemsMasterRepository.existsByItemCodeIgnoreCase(itemCode, 
                excludeId != null ? excludeId : "");
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isItemNameUniqueInCategory(String itemName, String categoryId, String excludeId) {
        return !itemsMasterRepository.existsByItemNameInCategory(itemName, categoryId,
                excludeId != null ? excludeId : "");
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteItem(String itemId) {
        // Check if item is referenced by other entities
        List<ItemsMaster> deletableItems = itemsMasterRepository.findDeletableItems(
                Collections.singletonList(itemId), true);
        return !deletableItems.isEmpty();
    }
    
    @Override
    @Transactional(readOnly = true)
    public String generateItemCode() {
        Integer nextSequence = itemsMasterRepository.getNextItemCodeSequence();
        return String.format("ITM%06d", nextSequence);
    }
    
    // Bulk Operations
    
    @Override
    public BulkOperationResult<ItemsMasterDTO> bulkCreateItems(BulkItemCreateRequest request) {
        logger.info("Bulk creating {} items", request.getItems().size());
        
        BulkOperationResult<ItemsMasterDTO> result = new BulkOperationResult<>();
        List<ItemsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            // Validate all items first
            for (CreateItemsMasterRequest item : request.getItems()) {
                try {
                    validateItemForCreation(item);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        item.getItemCode(), item.getItemName(),
                        "VALIDATION_ERROR", e.getMessage()
                    ));
                }
            }
            
            // If validation-only mode, return results
            if (request.getValidateOnly()) {
                result.setSuccess(errors.isEmpty());
                result.setTotalProcessed(request.getItems().size());
                result.setSuccessCount(request.getItems().size() - errors.size());
                result.setFailureCount(errors.size());
                result.setErrors(errors);
                result.setMessage("Validation completed");
                return result;
            }
            
            // Process each item
            for (CreateItemsMasterRequest item : request.getItems()) {
                try {
                    // Skip duplicates if requested
                    if (request.getSkipDuplicates() && item.getItemCode() != null && 
                        !isItemCodeUnique(item.getItemCode(), null)) {
                        continue;
                    }
                    
                    ItemsMasterDTO createdItem = createItem(item);
                    successItems.add(createdItem);
                    
                } catch (Exception e) {
                    logger.error("Error creating item: {}", item.getItemName(), e);
                    errors.add(new BulkOperationError(
                        item.getItemCode(), item.getItemName(),
                        "CREATION_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getItems().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Created %d of %d items successfully", 
                                           successItems.size(), request.getItems().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk create operation failed", e);
            throw new ServerErrorException("Bulk create operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<ItemsMasterDTO> bulkUpdateItemStatus(BulkItemStatusUpdateRequest request) {
        logger.info("Bulk updating status for {} items to: {}", request.getItemIds().size(), request.getNewStatus());
        
        BulkOperationResult<ItemsMasterDTO> result = new BulkOperationResult<>();
        List<ItemsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            // Use batch update for efficiency
            itemsMasterRepository.batchUpdateItemStatus(request.getItemIds(), request.getNewStatus(), getCurrentUserId());
            
            // Fetch updated items
            for (String itemId : request.getItemIds()) {
                try {
                    ItemsMasterDTO item = getItemById(itemId);
                    successItems.add(item);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        itemId, "Unknown",
                        "UPDATE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getItemIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Updated status for %d of %d items successfully", 
                                           successItems.size(), request.getItemIds().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk status update operation failed", e);
            throw new ServerErrorException("Bulk status update operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<ItemsMasterDTO> bulkUpdateItemCategory(BulkItemCategoryUpdateRequest request) {
        logger.info("Bulk updating category for {} items to: {}", request.getItemIds().size(), request.getNewCategoryId());
        
        // Validate category exists
        if (!itemCategoriesRepository.existsById(request.getNewCategoryId())) {
            throw new ResourceNotFoundException("ItemCategory", request.getNewCategoryId());
        }
        
        BulkOperationResult<ItemsMasterDTO> result = new BulkOperationResult<>();
        List<ItemsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            itemsMasterRepository.batchUpdateItemCategory(request.getItemIds(), request.getNewCategoryId(), getCurrentUserId());
            
            // Fetch updated items
            for (String itemId : request.getItemIds()) {
                try {
                    ItemsMasterDTO item = getItemById(itemId);
                    successItems.add(item);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        itemId, "Unknown",
                        "UPDATE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getItemIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Updated category for %d of %d items successfully", 
                                           successItems.size(), request.getItemIds().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk category update operation failed", e);
            throw new ServerErrorException("Bulk category update operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<ItemsMasterDTO> bulkUpdateBaseUnit(BulkItemBaseUnitUpdateRequest request) {
        logger.info("Bulk updating base unit for {} items to: {}", request.getItemIds().size(), request.getBaseUnitId());
        
        // Validate base unit exists
        if (!unitsMasterRepository.existsById(request.getBaseUnitId())) {
            throw new ResourceNotFoundException("BaseUnit", request.getBaseUnitId());
        }
        
        BulkOperationResult<ItemsMasterDTO> result = new BulkOperationResult<>();
        List<ItemsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            itemsMasterRepository.batchUpdateBaseUnit(request.getItemIds(), request.getBaseUnitId(), getCurrentUserId());
            
            // Fetch updated items
            for (String itemId : request.getItemIds()) {
                try {
                    ItemsMasterDTO item = getItemById(itemId);
                    successItems.add(item);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        itemId, "Unknown",
                        "UPDATE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getItemIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Updated base unit for %d of %d items successfully", 
                                           successItems.size(), request.getItemIds().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk base unit update operation failed", e);
            throw new ServerErrorException("Bulk base unit update operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<ItemsMasterDTO> bulkUpdateTestingRequirements(BulkItemTestingUpdateRequest request) {
        logger.info("Bulk updating testing requirements for {} items", request.getItemIds().size());
        
        BulkOperationResult<ItemsMasterDTO> result = new BulkOperationResult<>();
        List<ItemsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            itemsMasterRepository.batchUpdateTestingRequirements(
                request.getItemIds(),
                request.getIsTestingRequired(),
                request.getIsSampleRequired(),
                request.getIsQRTrackingRequired(),
                request.getIsSerialNumberRequired(),
                getCurrentUserId()
            );
            
            // Fetch updated items
            for (String itemId : request.getItemIds()) {
                try {
                    ItemsMasterDTO item = getItemById(itemId);
                    successItems.add(item);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        itemId, "Unknown",
                        "UPDATE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getItemIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Updated testing requirements for %d of %d items successfully", 
                                           successItems.size(), request.getItemIds().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk testing requirements update operation failed", e);
            throw new ServerErrorException("Bulk testing requirements update operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<ItemsMasterDTO> bulkUpdateInventoryProperties(BulkItemInventoryUpdateRequest request) {
        logger.info("Bulk updating inventory properties for {} items", request.getItemIds().size());
        
        BulkOperationResult<ItemsMasterDTO> result = new BulkOperationResult<>();
        List<ItemsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            itemsMasterRepository.batchUpdateInventoryProperties(
                request.getItemIds(),
                request.getReorderLevel(),
                request.getMaxStockLevel(),
                request.getSafetyStock(),
                request.getMinOrderQuantity(),
                getCurrentUserId()
            );
            
            // Fetch updated items
            for (String itemId : request.getItemIds()) {
                try {
                    ItemsMasterDTO item = getItemById(itemId);
                    successItems.add(item);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        itemId, "Unknown",
                        "UPDATE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getItemIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Updated inventory properties for %d of %d items successfully", 
                                           successItems.size(), request.getItemIds().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk inventory properties update operation failed", e);
            throw new ServerErrorException("Bulk inventory properties update operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<ItemsMasterDTO> bulkUpdatePreferredVendor(BulkItemVendorUpdateRequest request) {
        logger.info("Bulk updating preferred vendor for {} items to: {}", request.getItemIds().size(), request.getPreferredVendorId());
        
        // Validate vendor exists if provided
        if (request.getPreferredVendorId() != null && !vendorsRepository.existsById(request.getPreferredVendorId())) {
            throw new ResourceNotFoundException("Vendor", request.getPreferredVendorId());
        }
        
        BulkOperationResult<ItemsMasterDTO> result = new BulkOperationResult<>();
        List<ItemsMasterDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            itemsMasterRepository.batchUpdatePreferredVendor(request.getItemIds(), request.getPreferredVendorId(), getCurrentUserId());
            
            // Fetch updated items
            for (String itemId : request.getItemIds()) {
                try {
                    ItemsMasterDTO item = getItemById(itemId);
                    successItems.add(item);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        itemId, "Unknown",
                        "UPDATE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getItemIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Updated preferred vendor for %d of %d items successfully", 
                                           successItems.size(), request.getItemIds().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk preferred vendor update operation failed", e);
            throw new ServerErrorException("Bulk preferred vendor update operation failed: " + e.getMessage());
        }
    }
    
    @Override
    public BulkOperationResult<String> bulkDeleteItems(BulkItemDeleteRequest request) {
        logger.info("Bulk deleting {} items, force: {}", request.getItemIds().size(), request.getForce());
        
        BulkOperationResult<String> result = new BulkOperationResult<>();
        List<String> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            for (String itemId : request.getItemIds()) {
                try {
                    if (!request.getForce() && !canDeleteItem(itemId)) {
                        ItemsMaster item = getItemEntityById(itemId);
                        errors.add(new BulkOperationError(
                            itemId, item.getItemCode(), item.getItemName(),
                            "CANNOT_DELETE Item has dependencies or references"
                        ));
                        continue;
                    }
                    
                    deleteItem(itemId);
                    successItems.add(itemId);
                    
                } catch (Exception e) {
                    logger.error("Error deleting item: {}", itemId, e);
                    errors.add(new BulkOperationError(
                        itemId, "Unknown",
                        "DELETE_ERROR", e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getItemIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Deleted %d of %d items successfully", 
                                           successItems.size(), request.getItemIds().size()));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk delete operation failed", e);
            throw new ServerErrorException("Bulk delete operation failed: " + e.getMessage());
        }
    }
    
    // Advanced Features
    
    @Override
    public void updateItemMetadata(String itemId, Map<String, Object> metadata) {
        ItemsMaster item = getItemEntityById(itemId);
        item.setItemMetadata(convertMapToJson(metadata));
        item.setUpdateUser(getCurrentUserId());
        itemsMasterRepository.save(item);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getItemMetadata(String itemId) {
        ItemsMaster item = getItemEntityById(itemId);
        return convertJsonToMap(item.getItemMetadata());
    }
    
    @Override
    public void updateAlternateUnits(String itemId, List<Map<String, Object>> alternateUnits) {
        ItemsMaster item = getItemEntityById(itemId);
        item.setAlternateUnits(convertListToJson(alternateUnits));
        item.setUpdateUser(getCurrentUserId());
        itemsMasterRepository.save(item);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAlternateUnits(String itemId) {
        ItemsMaster item = getItemEntityById(itemId);
        return convertJsonToList(item.getAlternateUnits());
    }
    
    // Analytics and Reporting
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getItemStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        long totalItems = itemsMasterRepository.count();
        statistics.put("totalItems", totalItems);
        
        // Get statistics by status
        List<Object[]> statusStats = itemsMasterRepository.getItemStatisticsByStatus(true);
        Map<String, Long> statusCounts = new HashMap<>();
        for (Object[] stat : statusStats) {
            statusCounts.put((String) stat[0], (Long) stat[1]);
        }
        statistics.put("statusCounts", statusCounts);
        
        // Get testing requirement statistics
        Object[] testingStats = itemsMasterRepository.getTestingRequirementStatistics(true);
        Map<String, Object> testingCounts = new HashMap<>();
        testingCounts.put("testingRequired", testingStats[0]);
        testingCounts.put("sampleRequired", testingStats[1]);
        testingCounts.put("qrRequired", testingStats[2]);
        testingCounts.put("serialRequired", testingStats[3]);
        testingCounts.put("totalItems", testingStats[4]);
        statistics.put("testingRequirements", testingCounts);
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getItemStatisticsByCategory() {
        Map<String, Object> statistics = new HashMap<>();
        
        List<Object[]> categoryStats = itemsMasterRepository.getItemStatisticsByCategory(true);
        List<Map<String, Object>> categoryData = new ArrayList<>();
        
        for (Object[] stat : categoryStats) {
            Map<String, Object> categoryMap = new HashMap<>();
            categoryMap.put("categoryName", stat[0]);
            categoryMap.put("itemCount", stat[1]);
            categoryMap.put("averageCost", stat[2]);
            categoryMap.put("testingRequiredCount", stat[3]);
            categoryMap.put("activeCount", stat[4]);
            categoryData.add(categoryMap);
        }
        
        statistics.put("categoryStatistics", categoryData);
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getItemStatisticsByUnit() {
        Map<String, Object> statistics = new HashMap<>();
        
        List<Object[]> unitStats = itemsMasterRepository.getItemStatisticsByUnit(true);
        List<Map<String, Object>> unitData = new ArrayList<>();
        
        for (Object[] stat : unitStats) {
            Map<String, Object> unitMap = new HashMap<>();
            unitMap.put("unitName", stat[0]);
            unitMap.put("unitSymbol", stat[1]);
            unitMap.put("itemCount", stat[2]);
            unitMap.put("averageCost", stat[3]);
            unitData.add(unitMap);
        }
        
        statistics.put("unitStatistics", unitData);
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getItemStatisticsByStatus() {
        Map<String, Object> statistics = new HashMap<>();
        
        List<Object[]> statusStats = itemsMasterRepository.getItemStatisticsByStatus(true);
        Map<String, Long> statusCounts = new HashMap<>();
        
        for (Object[] stat : statusStats) {
            statusCounts.put((String) stat[0], (Long) stat[1]);
        }
        
        statistics.put("statusCounts", statusCounts);
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getItemStatisticsByMaterial() {
        Map<String, Object> statistics = new HashMap<>();
        
        List<Object[]> materialStats = itemsMasterRepository.getItemStatisticsByMaterial(true);
        List<Map<String, Object>> materialData = new ArrayList<>();
        
        for (Object[] stat : materialStats) {
            Map<String, Object> materialMap = new HashMap<>();
            materialMap.put("material", stat[0]);
            materialMap.put("itemCount", stat[1]);
            materialMap.put("averageCost", stat[2]);
            materialData.add(materialMap);
        }
        
        statistics.put("materialStatistics", materialData);
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTestingRequirementStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        Object[] testingStats = itemsMasterRepository.getTestingRequirementStatistics(true);
        statistics.put("testingRequired", testingStats[0]);
        statistics.put("sampleRequired", testingStats[1]);
        statistics.put("qrRequired", testingStats[2]);
        statistics.put("serialRequired", testingStats[3]);
        statistics.put("totalItems", testingStats[4]);
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getInventoryAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        List<ItemsMasterDTO> reorderItems = getItemsRequiringReorder();
        analytics.put("itemsRequiringReorder", reorderItems.size());
        analytics.put("reorderItems", reorderItems);
        
        List<ItemsMasterDTO> missingInfoItems = getItemsWithMissingInformation();
        analytics.put("itemsWithMissingInfo", missingInfoItems.size());
        
        return analytics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCostAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        // This would be implemented with specific cost analysis queries
        // For now, return basic structure
        analytics.put("totalEstimatedValue", BigDecimal.ZERO);
        analytics.put("averageItemCost", BigDecimal.ZERO);
        analytics.put("highValueItems", new ArrayList<>());
        
        return analytics;
    }
    
    // Placeholder implementations for remaining methods
    
    @Override
    public Map<String, Object> exportItems(List<String> itemIds, String exportFormat, boolean includeMetadata) {
        // Placeholder implementation
        Map<String, Object> result = new HashMap<>();
        result.put("exportFormat", exportFormat);
        result.put("itemCount", itemIds != null ? itemIds.size() : 0);
        result.put("includeMetadata", includeMetadata);
        result.put("status", "Export initiated");
        return result;
    }
    
    @Override
    public BulkOperationResult<ItemsMasterDTO> importItems(String importData, String importFormat, boolean validateOnly) {
        // Placeholder implementation
        throw new UnsupportedOperationException("Import functionality not yet implemented");
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByStandard(String standardType, String standardValue) {
        // Implementation would depend on specific standard type
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByISIStandard(String isiStandard) {
        // Would use repository method to find by ISI standard
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsByBISStandard(String bisStandard) {
        // Would use repository method to find by BIS standard
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getAllMaterials() {
        // Would implement query to get distinct materials
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getAllGrades() {
        // Would implement query to get distinct grades
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getAllHSNCodes() {
        // Would implement query to get distinct HSN codes
        return new ArrayList<>();
    }
    
    @Override
    public void updatePreferredVendor(String itemId, String vendorId) {
        ItemsMaster item = getItemEntityById(itemId);
        if (vendorId != null) {
            Vendors vendor = vendorsRepository.findById(vendorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Vendor", vendorId));
            item.setPreferredVendor(vendor);
        } else {
            item.setPreferredVendor(null);
        }
        item.setUpdateUser(getCurrentUserId());
        itemsMasterRepository.save(item);
    }
    
    @Override
    public void removePreferredVendor(String itemId) {
        updatePreferredVendor(itemId, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsWithoutPreferredVendor() {
        // Would implement repository query
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getItemCountByVendor() {
        // Would implement repository query
        return new HashMap<>();
    }
    
    @Override
    public void updateEstimatedCost(String itemId, BigDecimal estimatedCost) {
        ItemsMaster item = getItemEntityById(itemId);
        item.setEstimatedCost(estimatedCost);
        item.setUpdateUser(getCurrentUserId());
        itemsMasterRepository.save(item);
    }
    
    @Override
    public void updateLastPurchaseInfo(String itemId, BigDecimal lastPurchaseRate, LocalDate lastPurchaseDate) {
        ItemsMaster item = getItemEntityById(itemId);
        item.setLastPurchaseRate(lastPurchaseRate);
        item.setLastPurchaseDate(lastPurchaseDate);
        item.setUpdateUser(getCurrentUserId());
        itemsMasterRepository.save(item);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsWithoutCostInfo() {
        // Would implement repository query
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getHighValueItems(BigDecimal threshold) {
        return getItemsByCostRange(threshold, null);
    }
    
    @Override
    public void updateInventoryProperties(String itemId, BigDecimal reorderLevel, BigDecimal maxStockLevel, BigDecimal safetyStock) {
        ItemsMaster item = getItemEntityById(itemId);
        if (reorderLevel != null) item.setReorderLevel(reorderLevel);
        if (maxStockLevel != null) item.setMaxStockLevel(maxStockLevel);
        if (safetyStock != null) item.setSafetyStock(safetyStock);
        item.setUpdateUser(getCurrentUserId());
        itemsMasterRepository.save(item);
    }
    
    @Override
    public void updateMinOrderQuantity(String itemId, BigDecimal minOrderQuantity) {
        ItemsMaster item = getItemEntityById(itemId);
        item.setMinOrderQuantity(minOrderQuantity);
        item.setUpdateUser(getCurrentUserId());
        itemsMasterRepository.save(item);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getItemsWithoutInventorySettings() {
        // Would implement repository query
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getSystemItems() {
        // Would implement repository query for system items
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> getUserDefinedItems() {
        // Would implement repository query for user-defined items
        return new ArrayList<>();
    }
    
    @Override
    public void markAsSystemItem(String itemId, boolean isSystemItem) {
        ItemsMaster item = getItemEntityById(itemId);
        item.setIsSystemItem(isSystemItem);
        item.setUpdateUser(getCurrentUserId());
        itemsMasterRepository.save(item);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemsMasterDTO> findDuplicateItems() {
        // Would implement logic to find duplicate items
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> validateItemData(String itemId) {
        Map<String, Object> validation = new HashMap<>();
        ItemsMaster item = getItemEntityById(itemId);
        
        List<String> issues = new ArrayList<>();
        
        if (item.getEstimatedCost() == null) {
            issues.add("Missing estimated cost");
        }
        if (item.getPreferredVendor() == null) {
            issues.add("No preferred vendor assigned");
        }
        if (item.getHsnCode() == null || item.getHsnCode().isEmpty()) {
            issues.add("Missing HSN code");
        }
        if (item.getTechnicalSpecifications() == null || item.getTechnicalSpecifications().isEmpty()) {
            issues.add("Missing technical specifications");
        }
        if (item.getBaseUnit() == null) {
            issues.add("Missing base unit");
        }
        
        validation.put("issues", issues);
        validation.put("isValid", issues.isEmpty());
        validation.put("itemId", itemId);
        
        return validation;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getDataQualityIssues() {
        // Would implement comprehensive data quality analysis
        return new ArrayList<>();
    }
    
    @Override
    public void fixDataQualityIssues(List<String> issueTypes) {
        // Would implement fixes for various data quality issues
        logger.info("Fixing data quality issues: {}", issueTypes);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getItemNameSuggestions(String partialName, int limit) {
        // Would implement search suggestions
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getMaterialSuggestions(String partialMaterial, int limit) {
        // Would implement material suggestions
        return new ArrayList<>();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getGradeSuggestions(String partialGrade, int limit) {
        // Would implement grade suggestions
        return new ArrayList<>();
    }
    
    @Override
    public void validateItemForCreation(CreateItemsMasterRequest request) {
        // Check category exists
        if (!itemCategoriesRepository.existsById(request.getItemCategoryId())) {
            throw new ResourceNotFoundException("ItemCategory", request.getItemCategoryId());
        }
        
        // Check base unit exists
        if (!unitsMasterRepository.existsById(request.getBaseUnitId())) {
            throw new ResourceNotFoundException("BaseUnit", request.getBaseUnitId());
        }
        
        // Check item code uniqueness if provided
        if (request.getItemCode() != null && !request.getItemCode().trim().isEmpty()) {
            if (!isItemCodeUnique(request.getItemCode(), null)) {
                throw new DuplicateResourceException("Item", "itemCode", request.getItemCode());
            }
        }
        
        // Check item name uniqueness in category
        if (!isItemNameUniqueInCategory(request.getItemName(), request.getItemCategoryId(), null)) {
            throw new DuplicateResourceException("Item", "itemName", 
                    request.getItemName() + " in the specified category");
        }
        
        // Check preferred vendor exists if provided
        if (request.getPreferredVendorId() != null && 
            !vendorsRepository.existsById(request.getPreferredVendorId())) {
            throw new ResourceNotFoundException("Vendor", request.getPreferredVendorId());
        }
    }
    
    @Override
    public void validateItemForUpdate(String itemId, ItemsMasterDTO itemDTO) {
        // Check item code uniqueness if changed
        if (itemDTO.getItemCode() != null) {
            if (!isItemCodeUnique(itemDTO.getItemCode(), itemId)) {
                throw new DuplicateResourceException("Item", "itemCode", itemDTO.getItemCode());
            }
        }
        
        // Check item name uniqueness if changed
        if (itemDTO.getItemName() != null && itemDTO.getItemCategoryId() != null) {
            if (!isItemNameUniqueInCategory(itemDTO.getItemName(), itemDTO.getItemCategoryId(), itemId)) {
                throw new DuplicateResourceException("Item", "itemName", 
                        itemDTO.getItemName() + " in the specified category");
            }
        }
        
        // Check category exists if specified
        if (itemDTO.getItemCategoryId() != null && 
            !itemCategoriesRepository.existsById(itemDTO.getItemCategoryId())) {
            throw new ResourceNotFoundException("ItemCategory", itemDTO.getItemCategoryId());
        }
        
        // Check base unit exists if specified
        if (itemDTO.getBaseUnitId() != null && 
            !unitsMasterRepository.existsById(itemDTO.getBaseUnitId())) {
            throw new ResourceNotFoundException("BaseUnit", itemDTO.getBaseUnitId());
        }
        
        // Check preferred vendor exists if specified
        if (itemDTO.getPreferredVendorId() != null && 
            !vendorsRepository.existsById(itemDTO.getPreferredVendorId())) {
            throw new ResourceNotFoundException("Vendor", itemDTO.getPreferredVendorId());
        }
    }
    
    @Override
    public void validateBulkOperation(List<String> itemIds, String operationType) {
        // Validate that all items exist and are active
        for (String itemId : itemIds) {
            if (!itemsMasterRepository.existsById(itemId)) {
                throw new ResourceNotFoundException("Item", itemId);
            }
        }
        
        // Additional validation based on operation type
        switch (operationType.toLowerCase()) {
            case "delete":
                // Check if items can be deleted
                List<ItemsMaster> deletableItems = itemsMasterRepository.findDeletableItems(itemIds, true);
                if (deletableItems.size() != itemIds.size()) {
                    throw new BusinessException("Some items cannot be deleted due to dependencies");
                }
                break;
            default:
                // No additional validation for other operations
                break;
        }
    }
    
    // Helper methods
    
    private ItemsMaster getItemEntityById(String itemId) {
        return itemsMasterRepository.findById(itemId)
                .filter(ItemsMaster::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Item", itemId));
    }
    
    private ItemsMasterDTO mapEntityToDto(ItemsMaster entity) {
        ItemsMasterDTO dto = new ItemsMasterDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setItemCode(entity.getItemCode());
        dto.setItemName(entity.getItemName());
        dto.setItemCategoryId(entity.getItemCategory().getRecCode());
        dto.setItemCategoryName(entity.getItemCategory().getCategoryName());
        dto.setItemDescription(entity.getItemDescription());
        dto.setTechnicalSpecifications(entity.getTechnicalSpecifications());
        
        // Map base unit information
        dto.setBaseUnitId(entity.getBaseUnit().getRecCode());
        dto.setBaseUnitName(entity.getBaseUnit().getUnitName());
        dto.setBaseUnitSymbol(entity.getBaseUnit().getUnitSymbol());
        
        dto.setAlternateUnits(convertJsonToList(entity.getAlternateUnits()));
        dto.setDimensions(entity.getDimensions());
        dto.setWeight(entity.getWeight());
        dto.setVolume(entity.getVolume());
        dto.setMaterial(entity.getMaterial());
        dto.setColor(entity.getColor());
        dto.setGrade(entity.getGrade());
        dto.setIsiStandard(entity.getIsiStandard());
        dto.setBisStandard(entity.getBisStandard());
        dto.setOtherStandards(entity.getOtherStandards());
        dto.setHsnCode(entity.getHsnCode());
        dto.setIsTestingRequired(entity.getIsTestingRequired());
        dto.setIsSampleRequired(entity.getIsSampleRequired());
        dto.setIsQRTrackingRequired(entity.getIsQRTrackingRequired());
        dto.setIsSerialNumberRequired(entity.getIsSerialNumberRequired());
        dto.setShelfLife(entity.getShelfLife());
        dto.setMinOrderQuantity(entity.getMinOrderQuantity());
        dto.setEstimatedCost(entity.getEstimatedCost());
        dto.setLastPurchaseRate(entity.getLastPurchaseRate());
        dto.setLastPurchaseDate(entity.getLastPurchaseDate());
        dto.setPreferredVendorId(entity.getPreferredVendor() != null ? entity.getPreferredVendor().getRecCode() : null);
        dto.setPreferredVendorName(entity.getPreferredVendor() != null ? entity.getPreferredVendor().getCompanyName() : null);
        dto.setReorderLevel(entity.getReorderLevel());
        dto.setMaxStockLevel(entity.getMaxStockLevel());
        dto.setSafetyStock(entity.getSafetyStock());
        dto.setItemStatus(entity.getItemStatus());
        dto.setIsSystemItem(entity.getIsSystemItem());
        dto.setItemNotes(entity.getItemNotes());
        dto.setItemMetadata(convertJsonToMap(entity.getItemMetadata()));
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Set computed fields
        dto.setRequiresReorder(entity.getReorderLevel() != null && entity.getReorderLevel().compareTo(BigDecimal.ZERO) > 0);
        
        return dto;
    }
    
    private void mapDtoToEntity(ItemsMasterDTO dto, ItemsMaster entity) {
        if (dto.getItemCode() != null) entity.setItemCode(dto.getItemCode());
        if (dto.getItemName() != null) entity.setItemName(dto.getItemName());
        if (dto.getItemDescription() != null) entity.setItemDescription(dto.getItemDescription());
        if (dto.getTechnicalSpecifications() != null) entity.setTechnicalSpecifications(dto.getTechnicalSpecifications());
        if (dto.getDimensions() != null) entity.setDimensions(dto.getDimensions());
        if (dto.getWeight() != null) entity.setWeight(dto.getWeight());
        if (dto.getVolume() != null) entity.setVolume(dto.getVolume());
        if (dto.getMaterial() != null) entity.setMaterial(dto.getMaterial());
        if (dto.getColor() != null) entity.setColor(dto.getColor());
        if (dto.getGrade() != null) entity.setGrade(dto.getGrade());
        if (dto.getIsiStandard() != null) entity.setIsiStandard(dto.getIsiStandard());
        if (dto.getBisStandard() != null) entity.setBisStandard(dto.getBisStandard());
        if (dto.getOtherStandards() != null) entity.setOtherStandards(dto.getOtherStandards());
        if (dto.getHsnCode() != null) entity.setHsnCode(dto.getHsnCode());
        if (dto.getIsTestingRequired() != null) entity.setIsTestingRequired(dto.getIsTestingRequired());
        if (dto.getIsSampleRequired() != null) entity.setIsSampleRequired(dto.getIsSampleRequired());
        if (dto.getIsQRTrackingRequired() != null) entity.setIsQRTrackingRequired(dto.getIsQRTrackingRequired());
        if (dto.getIsSerialNumberRequired() != null) entity.setIsSerialNumberRequired(dto.getIsSerialNumberRequired());
        if (dto.getShelfLife() != null) entity.setShelfLife(dto.getShelfLife());
        if (dto.getMinOrderQuantity() != null) entity.setMinOrderQuantity(dto.getMinOrderQuantity());
        if (dto.getEstimatedCost() != null) entity.setEstimatedCost(dto.getEstimatedCost());
        if (dto.getLastPurchaseRate() != null) entity.setLastPurchaseRate(dto.getLastPurchaseRate());
        if (dto.getLastPurchaseDate() != null) entity.setLastPurchaseDate(dto.getLastPurchaseDate());
        if (dto.getReorderLevel() != null) entity.setReorderLevel(dto.getReorderLevel());
        if (dto.getMaxStockLevel() != null) entity.setMaxStockLevel(dto.getMaxStockLevel());
        if (dto.getSafetyStock() != null) entity.setSafetyStock(dto.getSafetyStock());
        if (dto.getItemStatus() != null) entity.setItemStatus(dto.getItemStatus());
        if (dto.getIsSystemItem() != null) entity.setIsSystemItem(dto.getIsSystemItem());
        if (dto.getItemNotes() != null) entity.setItemNotes(dto.getItemNotes());
        
        // Handle category update
        if (dto.getItemCategoryId() != null) {
            ItemCategories itemCategory = itemCategoriesRepository.findById(dto.getItemCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("ItemCategory", dto.getItemCategoryId()));
            entity.setItemCategory(itemCategory);
        }
        
        // Handle base unit update
        if (dto.getBaseUnitId() != null) {
            UnitsMaster baseUnit = unitsMasterRepository.findById(dto.getBaseUnitId())
                    .orElseThrow(() -> new ResourceNotFoundException("BaseUnit", dto.getBaseUnitId()));
            entity.setBaseUnit(baseUnit);
        }
        
        // Handle preferred vendor update
        if (dto.getPreferredVendorId() != null) {
            if (!dto.getPreferredVendorId().isEmpty()) {
                Vendors preferredVendor = vendorsRepository.findById(dto.getPreferredVendorId())
                        .orElseThrow(() -> new ResourceNotFoundException("Vendor", dto.getPreferredVendorId()));
                entity.setPreferredVendor(preferredVendor);
            } else {
                entity.setPreferredVendor(null);
            }
        }
        
        // Handle JSON fields
        if (dto.getAlternateUnits() != null) {
            entity.setAlternateUnits(convertListToJson(dto.getAlternateUnits()));
        }
        if (dto.getItemMetadata() != null) {
            entity.setItemMetadata(convertMapToJson(dto.getItemMetadata()));
        }
    }

    // JSON Conversion Helper Methods
    
    private String convertMapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            logger.error("Error converting map to JSON: {}", e.getMessage());
            throw new ServerErrorException("Error processing metadata: " + e.getMessage());
        }
    }
    
    private Map<String, Object> convertJsonToMap(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to map: {}", e.getMessage());
            return new HashMap<>();
        }
    }
    
    private String convertListToJson(List<Map<String, Object>> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            logger.error("Error converting list to JSON: {}", e.getMessage());
            throw new ServerErrorException("Error processing alternate units: " + e.getMessage());
        }
    }
    
    private List<Map<String, Object>> convertJsonToList(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to list: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
}