package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.master.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface ItemCategoryService {
    
    // CRUD operations
    ItemCategoryDTO createCategory(CreateItemCategoryRequest request);
    ItemCategoryDTO updateCategory(String categoryId, ItemCategoryDTO categoryDTO);
    ItemCategoryDTO getCategoryById(String categoryId);
    void deleteCategory(String categoryId);
    
    // Search and filtering
    Page<ItemCategoryDTO> searchCategories(String searchTerm, ItemCategorySearchRequest request, Pageable pageable);
    Page<ItemCategoryDTO> getAllCategories(Pageable pageable);
    List<ItemCategoryDTO> getCategoriesByRequirements(Boolean isTestingRequired, Boolean isSampleRequired, Boolean isQRTrackingRequired);
    List<ItemCategoryDTO> getCategoriesByLevel(Integer categoryLevel);
    List<ItemCategoryDTO> getRootCategories();
    List<ItemCategoryDTO> getSubCategories(String parentCategoryId);
    List<ItemCategoryDTO> getLeafCategories();
    
    // Hierarchy operations
    List<ItemCategoryDTO> getCategoryChildren(String categoryId);
    boolean hasChildren(String categoryId);
    Long getChildrenCount(String categoryId);
    
    // Utility methods
    boolean isCategoryCodeUnique(String categoryCode, String excludeId);
    boolean isCategoryNameUniqueUnderParent(String categoryName, String parentCategoryId, String excludeId);
    boolean canDeleteCategory(String categoryId);
    
    // Compliance and standards
    List<ItemCategoryDTO> getCategoriesByComplianceStandard(String standard);
    List<ItemCategoryDTO> getCategoriesByDefaultUnit(String unit);
    
    // Statistics and reporting
    Map<String, Object> getCategoryStatistics();
    List<ItemCategoryDTO> getCategoriesRequiringTesting();
    List<ItemCategoryDTO> getCategoriesRequiringSamples();
    List<ItemCategoryDTO> getCategoriesRequiringQRTracking();
    
    // Batch operations
    void updateDisplayOrder(String categoryId, Integer displayOrder);
    void batchDeleteCategories(List<String> categoryIds);
    
    // Validation
    void validateCategoryForCreation(CreateItemCategoryRequest request);
    void validateCategoryForUpdate(String categoryId, ItemCategoryDTO categoryDTO);
}