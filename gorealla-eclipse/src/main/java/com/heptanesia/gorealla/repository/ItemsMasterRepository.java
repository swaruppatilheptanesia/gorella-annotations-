package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.ItemsMaster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItemsMasterRepository extends JpaRepository<ItemsMaster, String> {
    
    /**
     * Enhanced search with multiple filters
     */
    @Query("SELECT DISTINCT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.itemCategory ic " +
           "LEFT JOIN FETCH im.preferredVendor pv " +
           "LEFT JOIN FETCH im.baseUnit bu " +
           "WHERE (:includeInactive = true OR im.activeFlag = true) " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(im.itemName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(im.itemDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(im.technicalSpecifications) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(im.itemCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(im.hsnCode) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:itemCategoryId IS NULL OR im.itemCategory.recCode = :itemCategoryId) " +
           "AND (:baseUnitId IS NULL OR im.baseUnit.recCode = :baseUnitId) " +
           "AND (:material IS NULL OR LOWER(im.material) = LOWER(:material)) " +
           "AND (:grade IS NULL OR LOWER(im.grade) = LOWER(:grade)) " +
           "AND (:itemStatus IS NULL OR im.itemStatus = :itemStatus) " +
           "AND (:isiStandard IS NULL OR LOWER(im.isiStandard) = LOWER(:isiStandard)) " +
           "AND (:bisStandard IS NULL OR LOWER(im.bisStandard) = LOWER(:bisStandard)) " +
           "AND (:hsnCode IS NULL OR im.hsnCode = :hsnCode) " +
           "AND (:isTestingRequired IS NULL OR im.isTestingRequired = :isTestingRequired) " +
           "AND (:isSampleRequired IS NULL OR im.isSampleRequired = :isSampleRequired) " +
           "AND (:isQRTrackingRequired IS NULL OR im.isQRTrackingRequired = :isQRTrackingRequired) " +
           "AND (:isSerialNumberRequired IS NULL OR im.isSerialNumberRequired = :isSerialNumberRequired) " +
           "AND (:preferredVendorId IS NULL OR im.preferredVendor.recCode = :preferredVendorId) " +
           "AND (:minCost IS NULL OR im.estimatedCost >= :minCost) " +
           "AND (:maxCost IS NULL OR im.estimatedCost <= :maxCost) " +
           "AND (:minWeight IS NULL OR im.weight >= :minWeight) " +
           "AND (:maxWeight IS NULL OR im.weight <= :maxWeight) " +
           "AND (:color IS NULL OR LOWER(im.color) = LOWER(:color)) " +
           "AND (:minReorderLevel IS NULL OR im.reorderLevel >= :minReorderLevel) " +
           "AND (:maxReorderLevel IS NULL OR im.reorderLevel <= :maxReorderLevel) " +
           "AND (:isSystemItem IS NULL OR im.isSystemItem = :isSystemItem)")
    Page<ItemsMaster> searchItemsWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("itemCategoryId") String itemCategoryId,
            @Param("baseUnitId") String baseUnitId,
            @Param("material") String material,
            @Param("grade") String grade,
            @Param("itemStatus") String itemStatus,
            @Param("isiStandard") String isiStandard,
            @Param("bisStandard") String bisStandard,
            @Param("hsnCode") String hsnCode,
            @Param("isTestingRequired") Boolean isTestingRequired,
            @Param("isSampleRequired") Boolean isSampleRequired,
            @Param("isQRTrackingRequired") Boolean isQRTrackingRequired,
            @Param("isSerialNumberRequired") Boolean isSerialNumberRequired,
            @Param("preferredVendorId") String preferredVendorId,
            @Param("minCost") BigDecimal minCost,
            @Param("maxCost") BigDecimal maxCost,
            @Param("minWeight") BigDecimal minWeight,
            @Param("maxWeight") BigDecimal maxWeight,
            @Param("color") String color,
            @Param("minReorderLevel") BigDecimal minReorderLevel,
            @Param("maxReorderLevel") BigDecimal maxReorderLevel,
            @Param("isSystemItem") Boolean isSystemItem,
            @Param("includeInactive") Boolean includeInactive,
            Pageable pageable);
    
    /**
     * Find item with details
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.itemCategory " +
           "LEFT JOIN FETCH im.preferredVendor " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE im.recCode = :itemId " +
           "AND im.activeFlag = :activeFlag")
    Optional<ItemsMaster> findByIdWithDetails(@Param("itemId") String itemId,
                                             @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Check if item code exists (excluding specific ID)
     */
    @Query("SELECT CASE WHEN COUNT(im) > 0 THEN true ELSE false END FROM ItemsMaster im " +
           "WHERE LOWER(im.itemCode) = LOWER(:itemCode) " +
           "AND im.recCode != :excludeId " +
           "AND im.activeFlag = true")
    boolean existsByItemCodeIgnoreCase(@Param("itemCode") String itemCode,
                                      @Param("excludeId") String excludeId);
    
    /**
     * Check if item name exists in same category (excluding specific ID)
     */
    @Query("SELECT CASE WHEN COUNT(im) > 0 THEN true ELSE false END FROM ItemsMaster im " +
           "WHERE LOWER(im.itemName) = LOWER(:itemName) " +
           "AND im.itemCategory.recCode = :categoryId " +
           "AND im.recCode != :excludeId " +
           "AND im.activeFlag = true")
    boolean existsByItemNameInCategory(@Param("itemName") String itemName,
                                      @Param("categoryId") String categoryId,
                                      @Param("excludeId") String excludeId);
    
    /**
     * Find items by category
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE im.itemCategory.recCode = :categoryId " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.itemName ASC")
    List<ItemsMaster> findByItemCategoryId(@Param("categoryId") String categoryId,
                                          @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find items by base unit
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.itemCategory " +
           "LEFT JOIN FETCH im.preferredVendor " +
           "WHERE im.baseUnit.recCode = :baseUnitId " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.itemName ASC")
    List<ItemsMaster> findByBaseUnitId(@Param("baseUnitId") String baseUnitId,
                                      @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find items by status
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE im.itemStatus = :status " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.itemName ASC")
    List<ItemsMaster> findByItemStatus(@Param("status") String status,
                                      @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find items requiring reorder
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE im.reorderLevel > 0 " +
           "AND im.itemStatus = 'Active' " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.reorderLevel DESC")
    List<ItemsMaster> findItemsRequiringReorder(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find items by material and grade
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE (:material IS NULL OR LOWER(im.material) = LOWER(:material)) " +
           "AND (:grade IS NULL OR LOWER(im.grade) = LOWER(:grade)) " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.itemName ASC")
    List<ItemsMaster> findByMaterialAndGrade(@Param("material") String material,
                                            @Param("grade") String grade,
                                            @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find items by HSN code
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE im.hsnCode = :hsnCode " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.itemName ASC")
    List<ItemsMaster> findByHsnCode(@Param("hsnCode") String hsnCode,
                                   @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find items by preferred vendor
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE im.preferredVendor.recCode = :vendorId " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.itemName ASC")
    List<ItemsMaster> findByPreferredVendorId(@Param("vendorId") String vendorId,
                                             @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find items with testing requirements
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE (:isTestingRequired IS NULL OR im.isTestingRequired = :isTestingRequired) " +
           "AND (:isSampleRequired IS NULL OR im.isSampleRequired = :isSampleRequired) " +
           "AND (:isQRTrackingRequired IS NULL OR im.isQRTrackingRequired = :isQRTrackingRequired) " +
           "AND (:isSerialNumberRequired IS NULL OR im.isSerialNumberRequired = :isSerialNumberRequired) " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.itemName ASC")
    List<ItemsMaster> findByTestingRequirements(
            @Param("isTestingRequired") Boolean isTestingRequired,
            @Param("isSampleRequired") Boolean isSampleRequired,
            @Param("isQRTrackingRequired") Boolean isQRTrackingRequired,
            @Param("isSerialNumberRequired") Boolean isSerialNumberRequired,
            @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find items by cost range
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE (:minCost IS NULL OR im.estimatedCost >= :minCost) " +
           "AND (:maxCost IS NULL OR im.estimatedCost <= :maxCost) " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.estimatedCost ASC")
    List<ItemsMaster> findByCostRange(@Param("minCost") BigDecimal minCost,
                                     @Param("maxCost") BigDecimal maxCost,
                                     @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get next item code sequence
     */
    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(im.itemCode, 4) AS INTEGER)), 0) + 1 " +
           "FROM ItemsMaster im " +
           "WHERE im.itemCode LIKE 'ITM%' " +
           "AND LENGTH(im.itemCode) > 3 " +
           "AND SUBSTRING(im.itemCode, 4) NOT LIKE '%[^0-9]%'")
    Integer getNextItemCodeSequence();
    
    /**
     * Count items by base unit
     */
    @Query("SELECT COUNT(im) FROM ItemsMaster im " +
           "WHERE im.baseUnit.recCode = :baseUnitId " +
           "AND im.activeFlag = :activeFlag")
    Long countByBaseUnitId(@Param("baseUnitId") String baseUnitId,
                          @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Check if base unit can be deleted (no items using it)
     */
    @Query("SELECT CASE WHEN COUNT(im) = 0 THEN true ELSE false END FROM ItemsMaster im " +
           "WHERE im.baseUnit.recCode = :baseUnitId " +
           "AND im.activeFlag = true")
    boolean canDeleteBaseUnit(@Param("baseUnitId") String baseUnitId);
    
    /**
     * Find items by unit type through base unit
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.itemCategory " +
           "LEFT JOIN FETCH im.preferredVendor " +
           "LEFT JOIN FETCH im.baseUnit bu " +
           "WHERE bu.unitType = :unitType " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.itemName ASC")
    List<ItemsMaster> findByUnitType(@Param("unitType") String unitType,
                                    @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Batch update base unit
     */
    @Modifying
    @Query("UPDATE ItemsMaster im SET im.baseUnit.recCode = :baseUnitId, " +
           "im.updateUser = :userId, im.updateDate = CURRENT_TIMESTAMP " +
           "WHERE im.recCode IN :itemIds")
    void batchUpdateBaseUnit(@Param("itemIds") List<String> itemIds,
                            @Param("baseUnitId") String baseUnitId,
                            @Param("userId") String userId);
    
    // Bulk Operations
    
    /**
     * Batch update item status
     */
    @Modifying
    @Query("UPDATE ItemsMaster im SET im.itemStatus = :status, " +
           "im.updateUser = :userId, im.updateDate = CURRENT_TIMESTAMP " +
           "WHERE im.recCode IN :itemIds")
    void batchUpdateItemStatus(@Param("itemIds") List<String> itemIds,
                              @Param("status") String status,
                              @Param("userId") String userId);
    
    /**
     * Batch update item category
     */
    @Modifying
    @Query("UPDATE ItemsMaster im SET im.itemCategory.recCode = :categoryId, " +
           "im.updateUser = :userId, im.updateDate = CURRENT_TIMESTAMP " +
           "WHERE im.recCode IN :itemIds")
    void batchUpdateItemCategory(@Param("itemIds") List<String> itemIds,
                                @Param("categoryId") String categoryId,
                                @Param("userId") String userId);
    
    /**
     * Batch update testing requirements
     */
    @Modifying
    @Query("UPDATE ItemsMaster im SET " +
           "im.isTestingRequired = COALESCE(:isTestingRequired, im.isTestingRequired), " +
           "im.isSampleRequired = COALESCE(:isSampleRequired, im.isSampleRequired), " +
           "im.isQRTrackingRequired = COALESCE(:isQRTrackingRequired, im.isQRTrackingRequired), " +
           "im.isSerialNumberRequired = COALESCE(:isSerialNumberRequired, im.isSerialNumberRequired), " +
           "im.updateUser = :userId, im.updateDate = CURRENT_TIMESTAMP " +
           "WHERE im.recCode IN :itemIds")
    void batchUpdateTestingRequirements(@Param("itemIds") List<String> itemIds,
                                       @Param("isTestingRequired") Boolean isTestingRequired,
                                       @Param("isSampleRequired") Boolean isSampleRequired,
                                       @Param("isQRTrackingRequired") Boolean isQRTrackingRequired,
                                       @Param("isSerialNumberRequired") Boolean isSerialNumberRequired,
                                       @Param("userId") String userId);
    
    /**
     * Batch update inventory properties
     */
    @Modifying
    @Query("UPDATE ItemsMaster im SET " +
           "im.reorderLevel = COALESCE(:reorderLevel, im.reorderLevel), " +
           "im.maxStockLevel = COALESCE(:maxStockLevel, im.maxStockLevel), " +
           "im.safetyStock = COALESCE(:safetyStock, im.safetyStock), " +
           "im.minOrderQuantity = COALESCE(:minOrderQuantity, im.minOrderQuantity), " +
           "im.updateUser = :userId, im.updateDate = CURRENT_TIMESTAMP " +
           "WHERE im.recCode IN :itemIds")
    void batchUpdateInventoryProperties(@Param("itemIds") List<String> itemIds,
                                       @Param("reorderLevel") BigDecimal reorderLevel,
                                       @Param("maxStockLevel") BigDecimal maxStockLevel,
                                       @Param("safetyStock") BigDecimal safetyStock,
                                       @Param("minOrderQuantity") BigDecimal minOrderQuantity,
                                       @Param("userId") String userId);
    
    /**
     * Batch update preferred vendor
     */
    @Modifying
    @Query("UPDATE ItemsMaster im SET im.preferredVendor.recCode = :vendorId, " +
           "im.updateUser = :userId, im.updateDate = CURRENT_TIMESTAMP " +
           "WHERE im.recCode IN :itemIds")
    void batchUpdatePreferredVendor(@Param("itemIds") List<String> itemIds,
                                   @Param("vendorId") String vendorId,
                                   @Param("userId") String userId);
    
    /**
     * Batch soft delete
     */
    @Modifying
    @Query("UPDATE ItemsMaster im SET im.activeFlag = false, " +
           "im.updateUser = :userId, im.updateDate = CURRENT_TIMESTAMP " +
           "WHERE im.recCode IN :itemIds")
    void batchSoftDelete(@Param("itemIds") List<String> itemIds,
                        @Param("userId") String userId);
    
    // Statistics and Analytics
    
    /**
     * Get item statistics by category
     */
    @Query("SELECT ic.categoryName, COUNT(im), " +
           "AVG(im.estimatedCost), " +
           "SUM(CASE WHEN im.isTestingRequired = true THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN im.itemStatus = 'Active' THEN 1 ELSE 0 END) " +
           "FROM ItemsMaster im " +
           "JOIN im.itemCategory ic " +
           "WHERE im.activeFlag = :activeFlag " +
           "GROUP BY ic.categoryName " +
           "ORDER BY COUNT(im) DESC")
    List<Object[]> getItemStatisticsByCategory(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get item statistics by base unit
     */
    @Query("SELECT bu.unitName, bu.unitSymbol, COUNT(im), " +
           "AVG(im.estimatedCost) " +
           "FROM ItemsMaster im " +
           "JOIN im.baseUnit bu " +
           "WHERE im.activeFlag = :activeFlag " +
           "GROUP BY bu.unitName, bu.unitSymbol " +
           "ORDER BY COUNT(im) DESC")
    List<Object[]> getItemStatisticsByUnit(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get item statistics by status
     */
    @Query("SELECT im.itemStatus, COUNT(im) " +
           "FROM ItemsMaster im " +
           "WHERE im.activeFlag = :activeFlag " +
           "GROUP BY im.itemStatus " +
           "ORDER BY COUNT(im) DESC")
    List<Object[]> getItemStatisticsByStatus(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get item statistics by material
     */
    @Query("SELECT im.material, COUNT(im), AVG(im.estimatedCost) " +
           "FROM ItemsMaster im " +
           "WHERE im.material IS NOT NULL " +
           "AND im.activeFlag = :activeFlag " +
           "GROUP BY im.material " +
           "ORDER BY COUNT(im) DESC")
    List<Object[]> getItemStatisticsByMaterial(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get testing requirement statistics
     */
    @Query("SELECT " +
           "SUM(CASE WHEN im.isTestingRequired = true THEN 1 ELSE 0 END) as testingRequired, " +
           "SUM(CASE WHEN im.isSampleRequired = true THEN 1 ELSE 0 END) as sampleRequired, " +
           "SUM(CASE WHEN im.isQRTrackingRequired = true THEN 1 ELSE 0 END) as qrRequired, " +
           "SUM(CASE WHEN im.isSerialNumberRequired = true THEN 1 ELSE 0 END) as serialRequired, " +
           "COUNT(im) as totalItems " +
           "FROM ItemsMaster im " +
           "WHERE im.activeFlag = :activeFlag")
    Object[] getTestingRequirementStatistics(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find items that can be deleted (no dependencies)
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "WHERE im.recCode IN :itemIds " +
           "AND im.activeFlag = :activeFlag " +
           "AND NOT EXISTS (SELECT 1 FROM ItemsMaster im2 WHERE im2.preferredVendor.recCode = im.recCode)")
    List<ItemsMaster> findDeletableItems(@Param("itemIds") List<String> itemIds,
                                        @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Count items by category
     */
    @Query("SELECT COUNT(im) FROM ItemsMaster im " +
           "WHERE im.itemCategory.recCode = :categoryId " +
           "AND im.activeFlag = :activeFlag")
    Long countByItemCategoryId(@Param("categoryId") String categoryId,
                              @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Count items by vendor
     */
    @Query("SELECT COUNT(im) FROM ItemsMaster im " +
           "WHERE im.preferredVendor.recCode = :vendorId " +
           "AND im.activeFlag = :activeFlag")
    Long countByPreferredVendorId(@Param("vendorId") String vendorId,
                                 @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find by item code (case insensitive)
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE LOWER(im.itemCode) = LOWER(:itemCode) " +
           "AND im.activeFlag = :activeFlag")
    Optional<ItemsMaster> findByItemCodeIgnoreCase(@Param("itemCode") String itemCode,
                                                  @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Search items by name, description or specifications
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE (LOWER(im.itemName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "       LOWER(im.itemDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "       LOWER(im.technicalSpecifications) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "       LOWER(im.itemCode) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND im.activeFlag = :activeFlag " +
           "ORDER BY im.itemName ASC")
    Page<ItemsMaster> searchByNameOrDescriptionOrCode(@Param("searchTerm") String searchTerm,
                                                     @Param("activeFlag") Boolean activeFlag,
                                                     Pageable pageable);
    
    /**
     * Find recently added items
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE im.activeFlag = :activeFlag " +
           "ORDER BY im.insertDate DESC")
    List<ItemsMaster> findRecentlyAddedItems(@Param("activeFlag") Boolean activeFlag,
                                            Pageable pageable);
    
    /**
     * Find items with missing information
     */
    @Query("SELECT im FROM ItemsMaster im " +
           "LEFT JOIN FETCH im.baseUnit " +
           "WHERE im.activeFlag = :activeFlag " +
           "AND (im.estimatedCost IS NULL OR " +
           "     im.preferredVendor IS NULL OR " +
           "     im.hsnCode IS NULL OR " +
           "     im.technicalSpecifications IS NULL OR " +
           "     im.technicalSpecifications = '') " +
           "ORDER BY im.itemName ASC")
    List<ItemsMaster> findItemsWithMissingInformation(@Param("activeFlag") Boolean activeFlag);
}