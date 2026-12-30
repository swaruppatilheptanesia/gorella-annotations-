package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.TagDefinitions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagDefinitionsRepository extends JpaRepository<TagDefinitions, String> {
    
    // Find by tag value and category
    Optional<TagDefinitions> findByTagValueAndTagCategoryRecCodeAndActiveFlag(String tagValue, String tagCategoryId, Boolean activeFlag);
    
    // Find by category
    List<TagDefinitions> findByTagCategoryRecCodeAndActiveFlagOrderByDisplayOrder(String tagCategoryId, Boolean activeFlag);
    
    // Find default tags
    List<TagDefinitions> findByIsDefaultAndActiveFlagOrderByDisplayOrder(Boolean isDefault, Boolean activeFlag);
    
    // Find by tag name
    List<TagDefinitions> findByTagNameContainingIgnoreCaseAndActiveFlag(String tagName, Boolean activeFlag);
    
    // Check if tag value exists in category
    boolean existsByTagValueAndTagCategoryRecCodeAndActiveFlag(String tagValue, String tagCategoryId, Boolean activeFlag);
    
    // Find tags with usage count
    @Query("SELECT td, COUNT(nt) FROM TagDefinitions td " +
           "LEFT JOIN NodeTags nt ON nt.tagDefinition.recCode = td.recCode AND nt.activeFlag = true " +
           "WHERE td.tagCategory.recCode = :categoryId AND td.activeFlag = :activeFlag " +
           "GROUP BY td " +
           "ORDER BY COUNT(nt) DESC, td.displayOrder")
    List<Object[]> findTagsWithUsageCount(@Param("categoryId") String categoryId,
                                         @Param("activeFlag") Boolean activeFlag);
    
    // Get popular tags
    @Query("SELECT td FROM TagDefinitions td " +
           "WHERE td.recCode IN (" +
           "SELECT nt.tagDefinition.recCode FROM NodeTags nt " +
           "WHERE nt.activeFlag = true " +
           "GROUP BY nt.tagDefinition.recCode " +
           "ORDER BY COUNT(nt) DESC) " +
           "AND td.activeFlag = true")
    List<TagDefinitions> findPopularTags(org.springframework.data.domain.Pageable pageable);
}