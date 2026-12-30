package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.TagCategories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagCategoriesRepository extends JpaRepository<TagCategories, String> {
    
    // Find by category name
    Optional<TagCategories> findByCategoryNameAndActiveFlag(String categoryName, Boolean activeFlag);
    
    // Check existence
    boolean existsByCategoryNameAndActiveFlag(String categoryName, Boolean activeFlag);
    
    // Find by category type
    List<TagCategories> findByCategoryTypeAndActiveFlagOrderByDisplayOrder(String categoryType, Boolean activeFlag);
    
    // Find system categories
    List<TagCategories> findByIsSystemCategoryAndActiveFlagOrderByDisplayOrder(Boolean isSystemCategory, Boolean activeFlag);
    
    // Find multi-select categories
    List<TagCategories> findByIsMultiSelectAndActiveFlag(Boolean isMultiSelect, Boolean activeFlag);
    
    // Find all ordered
    @Query("SELECT tc FROM TagCategories tc WHERE tc.activeFlag = :activeFlag " +
           "ORDER BY tc.displayOrder, tc.categoryName")
    List<TagCategories> findAllOrdered(@Param("activeFlag") Boolean activeFlag);
    
    // Find categories with tag count
    @Query("SELECT tc, COUNT(td) FROM TagCategories tc " +
           "LEFT JOIN TagDefinitions td ON td.tagCategory.recCode = tc.recCode AND td.activeFlag = true " +
           "WHERE tc.activeFlag = :activeFlag " +
           "GROUP BY tc " +
           "ORDER BY tc.displayOrder")
    List<Object[]> findCategoriesWithTagCount(@Param("activeFlag") Boolean activeFlag);
}