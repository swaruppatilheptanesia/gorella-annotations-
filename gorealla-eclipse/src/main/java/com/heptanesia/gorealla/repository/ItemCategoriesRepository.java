package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.ItemCategories;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemCategoriesRepository extends JpaRepository<ItemCategories, String> {
    
    /**
     * Enhanced search with multiple filters
     */
    @Query("SELECT DISTINCT ic FROM ItemCategories ic " +
           "LEFT JOIN FETCH ic.parentCategory pc " +
           "WHERE (:includeInactive = true OR ic.activeFlag = true) " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(ic.categoryName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(ic.categoryDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(ic.categoryCode) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:parentCategoryId IS NULL OR ic.parentCategory.recCode = :parentCategoryId) " +
           "AND (:categoryLevel IS NULL OR ic.categoryLevel = :categoryLevel) " +
           "AND (:isTestingRequired IS NULL OR ic.isTestingRequired = :isTestingRequired) " +
           "AND (:isSampleRequired IS NULL OR ic.isSampleRequired = :isSampleRequired) " +
           "AND (:isQRTrackingRequired IS NULL OR ic.isQRTrackingRequired = :isQRTrackingRequired) " +
           "AND (:defaultUnit IS NULL OR ic.defaultUnit = :defaultUnit)")
    Page<ItemCategories> searchCategoriesWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("parentCategoryId") String parentCategoryId,
            @Param("categoryLevel") Integer categoryLevel,
            @Param("isTestingRequired") Boolean isTestingRequired,
            @Param("isSampleRequired") Boolean isSampleRequired,
            @Param("isQRTrackingRequired") Boolean isQRTrackingRequired,
            @Param("defaultUnit") String defaultUnit,
            @Param("includeInactive") Boolean includeInactive,
            Pageable pageable);
    
    /**
     * Find categories by requirement flags
     */
    @Query("SELECT ic FROM ItemCategories ic " +
           "WHERE ic.activeFlag = :activeFlag " +
           "AND (:isTestingRequired IS NULL OR ic.isTestingRequired = :isTestingRequired) " +
           "AND (:isSampleRequired IS NULL OR ic.isSampleRequired = :isSampleRequired) " +
           "AND (:isQRTrackingRequired IS NULL OR ic.isQRTrackingRequired = :isQRTrackingRequired) " +
           "ORDER BY ic.displayOrder ASC, ic.categoryName ASC")
    List<ItemCategories> findByRequirementFlags(
            @Param("isTestingRequired") Boolean isTestingRequired,
            @Param("isSampleRequired") Boolean isSampleRequired,
            @Param("isQRTrackingRequired") Boolean isQRTrackingRequired,
            @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find categories by level
     */
    @Query("SELECT ic FROM ItemCategories ic " +
           "WHERE ic.categoryLevel = :categoryLevel " +
           "AND ic.activeFlag = :activeFlag " +
           "ORDER BY ic.displayOrder ASC, ic.categoryName ASC")
    List<ItemCategories> findByCategoryLevel(@Param("categoryLevel") Integer categoryLevel, 
                                           @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find root categories (level 0)
     */
    @Query("SELECT ic FROM ItemCategories ic " +
           "WHERE ic.categoryLevel = 0 " +
           "AND ic.activeFlag = :activeFlag " +
           "ORDER BY ic.displayOrder ASC, ic.categoryName ASC")
    List<ItemCategories> findRootCategories(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find subcategories by parent
     */
    @Query("SELECT ic FROM ItemCategories ic " +
           "WHERE ic.parentCategory.recCode = :parentCategoryId " +
           "AND ic.activeFlag = :activeFlag " +
           "ORDER BY ic.displayOrder ASC, ic.categoryName ASC")
    List<ItemCategories> findByParentCategoryId(@Param("parentCategoryId") String parentCategoryId,
                                              @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Count subcategories by parent
     */
    @Query("SELECT COUNT(ic) FROM ItemCategories ic " +
           "WHERE ic.parentCategory.recCode = :parentCategoryId " +
           "AND ic.activeFlag = :activeFlag")
    Long countByParentCategoryId(@Param("parentCategoryId") String parentCategoryId,
                                @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Check if category code exists (excluding specific ID)
     */
    @Query("SELECT CASE WHEN COUNT(ic) > 0 THEN true ELSE false END FROM ItemCategories ic " +
           "WHERE LOWER(ic.categoryCode) = LOWER(:categoryCode) " +
           "AND ic.recCode != :excludeId " +
           "AND ic.activeFlag = true")
    boolean existsByCategoryCodeIgnoreCase(@Param("categoryCode") String categoryCode,
                                         @Param("excludeId") String excludeId);
    
    /**
     * Check if category name exists under same parent (excluding specific ID)
     */
    @Query("SELECT CASE WHEN COUNT(ic) > 0 THEN true ELSE false END FROM ItemCategories ic " +
           "WHERE LOWER(ic.categoryName) = LOWER(:categoryName) " +
           "AND (:parentCategoryId IS NULL AND ic.parentCategory IS NULL OR ic.parentCategory.recCode = :parentCategoryId) " +
           "AND ic.recCode != :excludeId " +
           "AND ic.activeFlag = true")
    boolean existsByCategoryNameUnderParent(@Param("categoryName") String categoryName,
                                          @Param("parentCategoryId") String parentCategoryId,
                                          @Param("excludeId") String excludeId);
    
    /**
     * Find category with parent details
     */
    @Query("SELECT ic FROM ItemCategories ic " +
           "LEFT JOIN FETCH ic.parentCategory " +
           "WHERE ic.recCode = :categoryId " +
           "AND ic.activeFlag = :activeFlag")
    Optional<ItemCategories> findByIdWithParent(@Param("categoryId") String categoryId,
                                              @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Search categories by name or code
     */
    @Query("SELECT ic FROM ItemCategories ic " +
           "WHERE (LOWER(ic.categoryName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "       LOWER(ic.categoryCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "       LOWER(ic.categoryDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND ic.activeFlag = :activeFlag " +
           "ORDER BY ic.displayOrder ASC, ic.categoryName ASC")
    Page<ItemCategories> searchByNameOrCodeOrDescription(@Param("searchTerm") String searchTerm,
                                                        @Param("activeFlag") Boolean activeFlag,
                                                        Pageable pageable);
    
    /**
     * Find categories with specific compliance standards
     */
    @Query("SELECT ic FROM ItemCategories ic " +
           "WHERE ic.complianceStandards IS NOT NULL " +
           "AND LOWER(ic.complianceStandards) LIKE LOWER(CONCAT('%', :standard, '%')) " +
           "AND ic.activeFlag = :activeFlag " +
           "ORDER BY ic.categoryName ASC")
    List<ItemCategories> findByComplianceStandard(@Param("standard") String standard,
                                                 @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get category statistics
     */
    @Query("SELECT ic.categoryLevel, COUNT(ic), " +
           "SUM(CASE WHEN ic.isTestingRequired = true THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN ic.isSampleRequired = true THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN ic.isQRTrackingRequired = true THEN 1 ELSE 0 END) " +
           "FROM ItemCategories ic " +
           "WHERE ic.activeFlag = :activeFlag " +
           "GROUP BY ic.categoryLevel " +
           "ORDER BY ic.categoryLevel")
    List<Object[]> getCategoryStatistics(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Batch update display order
     */
    @Modifying
    @Query("UPDATE ItemCategories ic SET ic.displayOrder = :displayOrder, ic.updateUser = :userId " +
           "WHERE ic.recCode = :categoryId")
    void updateDisplayOrder(@Param("categoryId") String categoryId,
                          @Param("displayOrder") Integer displayOrder,
                          @Param("userId") String userId);
    
    /**
     * Batch soft delete
     */
    @Modifying
    @Query("UPDATE ItemCategories ic SET ic.activeFlag = false, ic.updateUser = :userId " +
           "WHERE ic.recCode IN :categoryIds")
    void batchSoftDelete(@Param("categoryIds") List<String> categoryIds,
                        @Param("userId") String userId);
    
    /**
     * Find categories with no children (leaf categories)
     */
    @Query("SELECT ic FROM ItemCategories ic " +
           "WHERE ic.activeFlag = :activeFlag " +
           "AND NOT EXISTS (SELECT 1 FROM ItemCategories child WHERE child.parentCategory.recCode = ic.recCode AND child.activeFlag = true) " +
           "ORDER BY ic.categoryName ASC")
    List<ItemCategories> findLeafCategories(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find categories by default unit
     */
    List<ItemCategories> findByDefaultUnitAndActiveFlag(String defaultUnit, Boolean activeFlag);
    
    /**
     * Find by category code (case insensitive)
     */
    @Query("SELECT ic FROM ItemCategories ic " +
           "WHERE LOWER(ic.categoryCode) = LOWER(:categoryCode) " +
           "AND ic.activeFlag = :activeFlag")
    Optional<ItemCategories> findByCategoryCodeIgnoreCase(@Param("categoryCode") String categoryCode,
                                                         @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get next display order for a parent category
     */
    @Query("SELECT COALESCE(MAX(ic.displayOrder), 0) + 1 FROM ItemCategories ic " +
           "WHERE (:parentCategoryId IS NULL AND ic.parentCategory IS NULL OR ic.parentCategory.recCode = :parentCategoryId) " +
           "AND ic.activeFlag = true")
    Integer getNextDisplayOrder(@Param("parentCategoryId") String parentCategoryId);
}