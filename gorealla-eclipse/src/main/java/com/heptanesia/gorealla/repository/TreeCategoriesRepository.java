package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.TreeCategories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TreeCategoriesRepository extends JpaRepository<TreeCategories, String> {
    
    // Find by category name
    Optional<TreeCategories> findByCategoryNameAndActiveFlag(String categoryName, Boolean activeFlag);
    
    // Check existence
    boolean existsByCategoryNameAndActiveFlag(String categoryName, Boolean activeFlag);
    
    // Find all active categories ordered
    @Query("SELECT tc FROM TreeCategories tc WHERE tc.activeFlag = :activeFlag ORDER BY tc.displayOrder, tc.categoryName")
    List<TreeCategories> findAllActive(@Param("activeFlag") Boolean activeFlag);
    
    // Find system categories
    List<TreeCategories> findByIsSystemCategoryAndActiveFlag(Boolean isSystemCategory, Boolean activeFlag);
    
    // Find by category type (if needed for future enhancements)
    @Query("SELECT tc FROM TreeCategories tc WHERE tc.activeFlag = :activeFlag " +
           "AND (:isSystem IS NULL OR tc.isSystemCategory = :isSystem) " +
           "ORDER BY tc.displayOrder, tc.categoryName")
    List<TreeCategories> findByFilters(@Param("isSystem") Boolean isSystem, 
                                      @Param("activeFlag") Boolean activeFlag);
    
    // Get categories for dropdown
    @Query("SELECT tc FROM TreeCategories tc WHERE tc.activeFlag = true ORDER BY tc.displayOrder, tc.categoryName")
    List<TreeCategories> findAllForDropdown();
}