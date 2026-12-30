package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.ItemCategories;
import com.heptanesia.gorealla.repository.ItemCategoriesRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.ItemCategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ItemCategoryServiceImpl implements ItemCategoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(ItemCategoryServiceImpl.class);
    
    @Autowired
    private ItemCategoriesRepository itemCategoriesRepository;
    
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
    public ItemCategoryDTO createCategory(CreateItemCategoryRequest request) {
        logger.info("Creating new category: {}", request.getCategoryName());
        
        // Validate the request
        validateCategoryForCreation(request);
        
        ItemCategories category = new ItemCategories();
        category.setCategoryCode(request.getCategoryCode());
        category.setCategoryName(request.getCategoryName());
        category.setCategoryDescription(request.getCategoryDescription());
        category.setCategoryLevel(request.getCategoryLevel() != null ? request.getCategoryLevel() : 0);
        category.setIconName(request.getIconName());
        category.setColorCode(request.getColorCode());
        category.setIsTestingRequired(request.getIsTestingRequired() != null ? request.getIsTestingRequired() : false);
        category.setIsSampleRequired(request.getIsSampleRequired() != null ? request.getIsSampleRequired() : false);
        category.setIsQRTrackingRequired(request.getIsQRTrackingRequired() != null ? request.getIsQRTrackingRequired() : false);
        category.setDefaultUnit(request.getDefaultUnit());
        category.setComplianceStandards(request.getComplianceStandards());
        category.setQualityCheckPoints(request.getQualityCheckPoints());
        category.setStorageRequirements(request.getStorageRequirements());
        
        // Handle parent category
        if (request.getParentCategoryId() != null) {
            ItemCategories parentCategory = getCategoryEntityById(request.getParentCategoryId());
            category.setParentCategory(parentCategory);
            category.setCategoryLevel(parentCategory.getCategoryLevel() + 1);
        }
        
        // Set display order
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        } else {
            Integer nextOrder = itemCategoriesRepository.getNextDisplayOrder(request.getParentCategoryId());
            category.setDisplayOrder(nextOrder);
        }
        
        category.setInsertUser(getCurrentUserId());
        
        ItemCategories savedCategory = itemCategoriesRepository.save(category);
        
        logger.info("Created category with ID: {}", savedCategory.getRecCode());
        return mapEntityToDto(savedCategory);
    }
    
    @Override
    public ItemCategoryDTO updateCategory(String categoryId, ItemCategoryDTO categoryDTO) {
        logger.info("Updating category: {}", categoryId);
        
        // Validate the update
        validateCategoryForUpdate(categoryId, categoryDTO);
        
        ItemCategories category = getCategoryEntityById(categoryId);
        
        // Update fields
        mapDtoToEntity(categoryDTO, category);
        category.setUpdateUser(getCurrentUserId());
        
        ItemCategories updatedCategory = itemCategoriesRepository.save(category);
        
        logger.info("Updated category: {}", categoryId);
        return mapEntityToDto(updatedCategory);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ItemCategoryDTO getCategoryById(String categoryId) {
        ItemCategories category = itemCategoriesRepository.findByIdWithParent(categoryId, true)
                .orElseThrow(() -> new ResourceNotFoundException("ItemCategory", categoryId));
        return mapEntityToDto(category);
    }
    
    @Override
    public void deleteCategory(String categoryId) {
        logger.info("Deleting category: {}", categoryId);
        
        if (!canDeleteCategory(categoryId)) {
            throw new BusinessException("Cannot delete category with active subcategories or associated items");
        }
        
        ItemCategories category = getCategoryEntityById(categoryId);
        category.setActiveFlag(false);
        category.setUpdateUser(getCurrentUserId());
        
        itemCategoriesRepository.save(category);
        
        logger.info("Deleted category: {}", categoryId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ItemCategoryDTO> searchCategories(String searchTerm, ItemCategorySearchRequest request, Pageable pageable) {
        logger.info("Searching categories with term: '{}' and filters", searchTerm);
        
        Page<ItemCategories> categoriesPage = itemCategoriesRepository.searchCategoriesWithFilters(
                searchTerm != null && !searchTerm.trim().isEmpty() ? searchTerm.trim() : null,
                request.getParentCategoryId(),
                request.getCategoryLevel(),
                request.getIsTestingRequired(),
                request.getIsSampleRequired(),
                request.getIsQRTrackingRequired(),
                request.getDefaultUnit(),
                request.getIncludeInactive() != null ? request.getIncludeInactive() : false,
                pageable
        );
        
        return categoriesPage.map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ItemCategoryDTO> getAllCategories(Pageable pageable) {
        return itemCategoriesRepository.findAll(pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getCategoriesByRequirements(Boolean isTestingRequired, Boolean isSampleRequired, Boolean isQRTrackingRequired) {
        return itemCategoriesRepository.findByRequirementFlags(isTestingRequired, isSampleRequired, isQRTrackingRequired, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getCategoriesByLevel(Integer categoryLevel) {
        return itemCategoriesRepository.findByCategoryLevel(categoryLevel, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getRootCategories() {
        return itemCategoriesRepository.findRootCategories(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getSubCategories(String parentCategoryId) {
        return itemCategoriesRepository.findByParentCategoryId(parentCategoryId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getLeafCategories() {
        return itemCategoriesRepository.findLeafCategories(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getCategoryChildren(String categoryId) {
        return getSubCategories(categoryId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasChildren(String categoryId) {
        return getChildrenCount(categoryId) > 0;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long getChildrenCount(String categoryId) {
        return itemCategoriesRepository.countByParentCategoryId(categoryId, true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isCategoryCodeUnique(String categoryCode, String excludeId) {
        return !itemCategoriesRepository.existsByCategoryCodeIgnoreCase(categoryCode, 
                excludeId != null ? excludeId : "");
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isCategoryNameUniqueUnderParent(String categoryName, String parentCategoryId, String excludeId) {
        return !itemCategoriesRepository.existsByCategoryNameUnderParent(categoryName, parentCategoryId,
                excludeId != null ? excludeId : "");
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteCategory(String categoryId) {
        // Check if category has children
        Long childrenCount = getChildrenCount(categoryId);
        if (childrenCount > 0) {
            return false;
        }
        
        // TODO: Check if category is associated with any items
        // This would require ItemsRepository when implemented
        // For now, just check children
        
        return true;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getCategoriesByComplianceStandard(String standard) {
        return itemCategoriesRepository.findByComplianceStandard(standard, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getCategoriesByDefaultUnit(String unit) {
        return itemCategoriesRepository.findByDefaultUnitAndActiveFlag(unit, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCategoryStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        List<Object[]> stats = itemCategoriesRepository.getCategoryStatistics(true);
        
        Map<Integer, Map<String, Long>> levelStats = new HashMap<>();
        long totalCategories = 0;
        long totalTestingRequired = 0;
        long totalSampleRequired = 0;
        long totalQRRequired = 0;
        
        for (Object[] stat : stats) {
            Integer level = (Integer) stat[0];
            Long count = (Long) stat[1];
            Long testingCount = (Long) stat[2];
            Long sampleCount = (Long) stat[3];
            Long qrCount = (Long) stat[4];
            
            Map<String, Long> levelMap = new HashMap<>();
            levelMap.put("total", count);
            levelMap.put("testingRequired", testingCount);
            levelMap.put("sampleRequired", sampleCount);
            levelMap.put("qrRequired", qrCount);
            
            levelStats.put(level, levelMap);
            
            totalCategories += count;
            totalTestingRequired += testingCount;
            totalSampleRequired += sampleCount;
            totalQRRequired += qrCount;
        }
        
        statistics.put("totalCategories", totalCategories);
        statistics.put("totalTestingRequired", totalTestingRequired);
        statistics.put("totalSampleRequired", totalSampleRequired);
        statistics.put("totalQRRequired", totalQRRequired);
        statistics.put("levelStatistics", levelStats);
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getCategoriesRequiringTesting() {
        return getCategoriesByRequirements(true, null, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getCategoriesRequiringSamples() {
        return getCategoriesByRequirements(null, true, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ItemCategoryDTO> getCategoriesRequiringQRTracking() {
        return getCategoriesByRequirements(null, null, true);
    }
    
    @Override
    public void updateDisplayOrder(String categoryId, Integer displayOrder) {
        logger.info("Updating display order for category {} to {}", categoryId, displayOrder);
        
        itemCategoriesRepository.updateDisplayOrder(categoryId, displayOrder, getCurrentUserId());
        
        logger.info("Updated display order for category: {}", categoryId);
    }
    
    @Override
    public void batchDeleteCategories(List<String> categoryIds) {
        logger.info("Batch deleting {} categories", categoryIds.size());
        
        // Validate that all categories can be deleted
        for (String categoryId : categoryIds) {
            if (!canDeleteCategory(categoryId)) {
                ItemCategories category = getCategoryEntityById(categoryId);
                throw new BusinessException("Cannot delete category '" + category.getCategoryName() + "' - it has active subcategories or associated items");
            }
        }
        
        itemCategoriesRepository.batchSoftDelete(categoryIds, getCurrentUserId());
        
        logger.info("Batch deleted {} categories", categoryIds.size());
    }
    
    @Override
    public void validateCategoryForCreation(CreateItemCategoryRequest request) {
        // Check category code uniqueness
        if (!isCategoryCodeUnique(request.getCategoryCode(), null)) {
            throw new DuplicateResourceException("ItemCategory", "categoryCode", request.getCategoryCode());
        }
        
        // Check category name uniqueness under parent
        if (!isCategoryNameUniqueUnderParent(request.getCategoryName(), request.getParentCategoryId(), null)) {
            throw new DuplicateResourceException("ItemCategory", "categoryName", 
                    request.getCategoryName() + " under the same parent");
        }
        
        // Validate parent category exists if specified
        if (request.getParentCategoryId() != null) {
            ItemCategories parentCategory = getCategoryEntityById(request.getParentCategoryId());
            
            // Validate category level consistency
            if (request.getCategoryLevel() != null && 
                request.getCategoryLevel() != (parentCategory.getCategoryLevel() + 1)) {
                throw new ValidationException("Category level must be parent level + 1");
            }
        }
        
        // Validate category level for root categories
        if (request.getParentCategoryId() == null && request.getCategoryLevel() != null && request.getCategoryLevel() != 0) {
            throw new ValidationException("Root categories must have level 0");
        }
    }
    
    @Override
    public void validateCategoryForUpdate(String categoryId, ItemCategoryDTO categoryDTO) {
        // Check category code uniqueness if changed
        if (categoryDTO.getCategoryCode() != null) {
            if (!isCategoryCodeUnique(categoryDTO.getCategoryCode(), categoryId)) {
                throw new DuplicateResourceException("ItemCategory", "categoryCode", categoryDTO.getCategoryCode());
            }
        }
        
        // Check category name uniqueness if changed
        if (categoryDTO.getCategoryName() != null) {
            if (!isCategoryNameUniqueUnderParent(categoryDTO.getCategoryName(), 
                    categoryDTO.getParentCategoryId(), categoryId)) {
                throw new DuplicateResourceException("ItemCategory", "categoryName", 
                        categoryDTO.getCategoryName() + " under the same parent");
            }
        }
        
        // Validate parent category exists if specified
        if (categoryDTO.getParentCategoryId() != null) {
            getCategoryEntityById(categoryDTO.getParentCategoryId());
        }
    }
    
    // Helper methods
    
    private ItemCategories getCategoryEntityById(String categoryId) {
        return itemCategoriesRepository.findById(categoryId)
                .filter(ItemCategories::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("ItemCategory", categoryId));
    }
    
    private ItemCategoryDTO mapEntityToDto(ItemCategories entity) {
        ItemCategoryDTO dto = new ItemCategoryDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setCategoryCode(entity.getCategoryCode());
        dto.setCategoryName(entity.getCategoryName());
        dto.setParentCategoryId(entity.getParentCategory() != null ? entity.getParentCategory().getRecCode() : null);
        dto.setParentCategoryName(entity.getParentCategory() != null ? entity.getParentCategory().getCategoryName() : null);
        dto.setCategoryDescription(entity.getCategoryDescription());
        dto.setCategoryLevel(entity.getCategoryLevel());
        dto.setIconName(entity.getIconName());
        dto.setColorCode(entity.getColorCode());
        dto.setIsTestingRequired(entity.getIsTestingRequired());
        dto.setIsSampleRequired(entity.getIsSampleRequired());
        dto.setIsQRTrackingRequired(entity.getIsQRTrackingRequired());
        dto.setDefaultUnit(entity.getDefaultUnit());
        dto.setComplianceStandards(entity.getComplianceStandards());
        dto.setQualityCheckPoints(entity.getQualityCheckPoints());
        dto.setStorageRequirements(entity.getStorageRequirements());
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Set computed fields
        Long childCount = getChildrenCount(entity.getRecCode());
        dto.setChildCount(childCount.intValue());
        dto.setHasChildren(childCount > 0);
        
        return dto;
    }
    
    private void mapDtoToEntity(ItemCategoryDTO dto, ItemCategories entity) {
        if (dto.getCategoryCode() != null) entity.setCategoryCode(dto.getCategoryCode());
        if (dto.getCategoryName() != null) entity.setCategoryName(dto.getCategoryName());
        if (dto.getCategoryDescription() != null) entity.setCategoryDescription(dto.getCategoryDescription());
        if (dto.getCategoryLevel() != null) entity.setCategoryLevel(dto.getCategoryLevel());
        if (dto.getIconName() != null) entity.setIconName(dto.getIconName());
        if (dto.getColorCode() != null) entity.setColorCode(dto.getColorCode());
        if (dto.getIsTestingRequired() != null) entity.setIsTestingRequired(dto.getIsTestingRequired());
        if (dto.getIsSampleRequired() != null) entity.setIsSampleRequired(dto.getIsSampleRequired());
        if (dto.getIsQRTrackingRequired() != null) entity.setIsQRTrackingRequired(dto.getIsQRTrackingRequired());
        if (dto.getDefaultUnit() != null) entity.setDefaultUnit(dto.getDefaultUnit());
        if (dto.getComplianceStandards() != null) entity.setComplianceStandards(dto.getComplianceStandards());
        if (dto.getQualityCheckPoints() != null) entity.setQualityCheckPoints(dto.getQualityCheckPoints());
        if (dto.getStorageRequirements() != null) entity.setStorageRequirements(dto.getStorageRequirements());
        if (dto.getDisplayOrder() != null) entity.setDisplayOrder(dto.getDisplayOrder());
        
        // Handle parent category update
        if (dto.getParentCategoryId() != null) {
            ItemCategories parentCategory = getCategoryEntityById(dto.getParentCategoryId());
            entity.setParentCategory(parentCategory);
            // Update level based on parent
            entity.setCategoryLevel(parentCategory.getCategoryLevel() + 1);
        } else if (dto.getParentCategoryId() == null && dto.getCategoryLevel() != null) {
            // Explicitly setting to root level
            entity.setParentCategory(null);
            entity.setCategoryLevel(0);
        }
    }
}