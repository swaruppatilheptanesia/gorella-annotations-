package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.UnitsMaster;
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
public interface UnitsMasterRepository extends JpaRepository<UnitsMaster, String> {
    
    /**
     * Enhanced search with multiple filters
     */
    @Query("SELECT DISTINCT um FROM UnitsMaster um " +
           "LEFT JOIN FETCH um.baseUnit bu " +
           "WHERE (:includeInactive = true OR um.activeFlag = true) " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(um.unitName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(um.unitCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(um.unitSymbol) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(um.unitDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:unitType IS NULL OR um.unitType = :unitType) " +
           "AND (:unitCategory IS NULL OR um.unitCategory = :unitCategory) " +
           "AND (:baseUnitId IS NULL OR um.baseUnit.recCode = :baseUnitId) " +
           "AND (:isSystemUnit IS NULL OR um.isSystemUnit = :isSystemUnit) " +
           "AND (:isBaseUnit IS NULL OR " +
           "     (:isBaseUnit = true AND um.baseUnit IS NULL) OR " +
           "     (:isBaseUnit = false AND um.baseUnit IS NOT NULL)) " +
           "AND (:minConversionFactor IS NULL OR um.conversionFactor >= :minConversionFactor) " +
           "AND (:maxConversionFactor IS NULL OR um.conversionFactor <= :maxConversionFactor)")
    Page<UnitsMaster> searchUnitsWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("unitType") String unitType,
            @Param("unitCategory") String unitCategory,
            @Param("baseUnitId") String baseUnitId,
            @Param("isSystemUnit") Boolean isSystemUnit,
            @Param("isBaseUnit") Boolean isBaseUnit,
            @Param("minConversionFactor") BigDecimal minConversionFactor,
            @Param("maxConversionFactor") BigDecimal maxConversionFactor,
            @Param("includeInactive") Boolean includeInactive,
            Pageable pageable);
    
    /**
     * Find unit with details
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "LEFT JOIN FETCH um.baseUnit " +
           "WHERE um.recCode = :unitId " +
           "AND um.activeFlag = :activeFlag")
    Optional<UnitsMaster> findByIdWithDetails(@Param("unitId") String unitId,
                                             @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Check if unit code exists (excluding specific ID)
     */
    @Query("SELECT CASE WHEN COUNT(um) > 0 THEN true ELSE false END FROM UnitsMaster um " +
           "WHERE LOWER(um.unitCode) = LOWER(:unitCode) " +
           "AND um.recCode != :excludeId " +
           "AND um.activeFlag = true")
    boolean existsByUnitCodeIgnoreCase(@Param("unitCode") String unitCode,
                                      @Param("excludeId") String excludeId);
    
    /**
     * Check if unit name exists (excluding specific ID)
     */
    @Query("SELECT CASE WHEN COUNT(um) > 0 THEN true ELSE false END FROM UnitsMaster um " +
           "WHERE LOWER(um.unitName) = LOWER(:unitName) " +
           "AND um.recCode != :excludeId " +
           "AND um.activeFlag = true")
    boolean existsByUnitNameIgnoreCase(@Param("unitName") String unitName,
                                      @Param("excludeId") String excludeId);
    
    /**
     * Find units by type
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.unitType = :unitType " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.displayOrder ASC, um.unitName ASC")
    List<UnitsMaster> findByUnitType(@Param("unitType") String unitType,
                                    @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find units by category
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.unitCategory = :unitCategory " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.unitType ASC, um.displayOrder ASC")
    List<UnitsMaster> findByUnitCategory(@Param("unitCategory") String unitCategory,
                                        @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find base units (units that have no base unit)
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.baseUnit IS NULL " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.unitType ASC, um.displayOrder ASC")
    List<UnitsMaster> findBaseUnits(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find derived units by base unit
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.baseUnit.recCode = :baseUnitId " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.conversionFactor ASC, um.unitName ASC")
    List<UnitsMaster> findDerivedUnitsByBaseUnit(@Param("baseUnitId") String baseUnitId,
                                                @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find units by type and category
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.unitType = :unitType " +
           "AND (:unitCategory IS NULL OR um.unitCategory = :unitCategory) " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.displayOrder ASC, um.unitName ASC")
    List<UnitsMaster> findByUnitTypeAndCategory(@Param("unitType") String unitType,
                                               @Param("unitCategory") String unitCategory,
                                               @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find system units
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.isSystemUnit = :isSystemUnit " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.unitType ASC, um.displayOrder ASC")
    List<UnitsMaster> findByIsSystemUnit(@Param("isSystemUnit") Boolean isSystemUnit,
                                        @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find units by conversion factor range
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE (:minFactor IS NULL OR um.conversionFactor >= :minFactor) " +
           "AND (:maxFactor IS NULL OR um.conversionFactor <= :maxFactor) " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.conversionFactor ASC")
    List<UnitsMaster> findByConversionFactorRange(@Param("minFactor") BigDecimal minFactor,
                                                 @Param("maxFactor") BigDecimal maxFactor,
                                                 @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find by unit code (case insensitive)
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE LOWER(um.unitCode) = LOWER(:unitCode) " +
           "AND um.activeFlag = :activeFlag")
    Optional<UnitsMaster> findByUnitCodeIgnoreCase(@Param("unitCode") String unitCode,
                                                  @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find by unit name (case insensitive)
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE LOWER(um.unitName) = LOWER(:unitName) " +
           "AND um.activeFlag = :activeFlag")
    Optional<UnitsMaster> findByUnitNameIgnoreCase(@Param("unitName") String unitName,
                                                  @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find by unit symbol
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE LOWER(um.unitSymbol) = LOWER(:unitSymbol) " +
           "AND um.activeFlag = :activeFlag")
    List<UnitsMaster> findByUnitSymbol(@Param("unitSymbol") String unitSymbol,
                                      @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get all unit types
     */
    @Query("SELECT DISTINCT um.unitType FROM UnitsMaster um " +
           "WHERE um.activeFlag = :activeFlag " +
           "ORDER BY um.unitType ASC")
    List<String> findAllUnitTypes(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get all unit categories
     */
    @Query("SELECT DISTINCT um.unitCategory FROM UnitsMaster um " +
           "WHERE um.unitCategory IS NOT NULL " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.unitCategory ASC")
    List<String> findAllUnitCategories(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get all unit symbols
     */
    @Query("SELECT DISTINCT um.unitSymbol FROM UnitsMaster um " +
           "WHERE um.unitSymbol IS NOT NULL " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.unitSymbol ASC")
    List<String> findAllUnitSymbols(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Count derived units for a base unit
     */
    @Query("SELECT COUNT(um) FROM UnitsMaster um " +
           "WHERE um.baseUnit.recCode = :baseUnitId " +
           "AND um.activeFlag = :activeFlag")
    Long countDerivedUnits(@Param("baseUnitId") String baseUnitId,
                          @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Check if unit can be deleted (no derived units)
     */
    @Query("SELECT CASE WHEN COUNT(um) = 0 THEN true ELSE false END FROM UnitsMaster um " +
           "WHERE um.baseUnit.recCode = :unitId " +
           "AND um.activeFlag = true")
    boolean canDeleteUnit(@Param("unitId") String unitId);
    
    /**
     * Find units that use this unit as base unit
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.baseUnit.recCode = :baseUnitId " +
           "AND um.activeFlag = :activeFlag")
    List<UnitsMaster> findUnitsThatUseAsBaseUnit(@Param("baseUnitId") String baseUnitId,
                                                @Param("activeFlag") Boolean activeFlag);
    
    // Bulk Operations
    
    /**
     * Batch update display order
     */
    @Modifying
    @Query("UPDATE UnitsMaster um SET um.displayOrder = :displayOrder, " +
           "um.updateUser = :userId, um.updateDate = CURRENT_TIMESTAMP " +
           "WHERE um.recCode = :unitId")
    void updateDisplayOrder(@Param("unitId") String unitId,
                           @Param("displayOrder") Integer displayOrder,
                           @Param("userId") String userId);
    
    /**
     * Batch update conversion factors
     */
    @Modifying
    @Query("UPDATE UnitsMaster um SET " +
           "um.baseUnit.recCode = COALESCE(:baseUnitId, um.baseUnit.recCode), " +
           "um.conversionFactor = COALESCE(:conversionFactor, um.conversionFactor), " +
           "um.conversionFormula = COALESCE(:conversionFormula, um.conversionFormula), " +
           "um.updateUser = :userId, um.updateDate = CURRENT_TIMESTAMP " +
           "WHERE um.recCode IN :unitIds")
    void batchUpdateConversionProperties(@Param("unitIds") List<String> unitIds,
                                       @Param("baseUnitId") String baseUnitId,
                                       @Param("conversionFactor") BigDecimal conversionFactor,
                                       @Param("conversionFormula") String conversionFormula,
                                       @Param("userId") String userId);
    
    /**
     * Batch soft delete
     */
    @Modifying
    @Query("UPDATE UnitsMaster um SET um.activeFlag = false, " +
           "um.updateUser = :userId, um.updateDate = CURRENT_TIMESTAMP " +
           "WHERE um.recCode IN :unitIds")
    void batchSoftDelete(@Param("unitIds") List<String> unitIds,
                        @Param("userId") String userId);
    
    // Statistics and Analytics
    
    /**
     * Get unit statistics by type
     */
    @Query("SELECT um.unitType, COUNT(um), " +
           "SUM(CASE WHEN um.baseUnit IS NULL THEN 1 ELSE 0 END) as baseUnits, " +
           "SUM(CASE WHEN um.baseUnit IS NOT NULL THEN 1 ELSE 0 END) as derivedUnits, " +
           "SUM(CASE WHEN um.isSystemUnit = true THEN 1 ELSE 0 END) as systemUnits " +
           "FROM UnitsMaster um " +
           "WHERE um.activeFlag = :activeFlag " +
           "GROUP BY um.unitType " +
           "ORDER BY COUNT(um) DESC")
    List<Object[]> getUnitStatisticsByType(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get unit statistics by category
     */
    @Query("SELECT um.unitCategory, COUNT(um), AVG(um.conversionFactor) " +
           "FROM UnitsMaster um " +
           "WHERE um.unitCategory IS NOT NULL " +
           "AND um.activeFlag = :activeFlag " +
           "GROUP BY um.unitCategory " +
           "ORDER BY COUNT(um) DESC")
    List<Object[]> getUnitStatisticsByCategory(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get conversion factor distribution
     */
    @Query("SELECT " +
           "SUM(CASE WHEN um.conversionFactor = 1.0 THEN 1 ELSE 0 END) as baseUnits, " +
           "SUM(CASE WHEN um.conversionFactor < 1.0 THEN 1 ELSE 0 END) as smallerUnits, " +
           "SUM(CASE WHEN um.conversionFactor > 1.0 THEN 1 ELSE 0 END) as largerUnits, " +
           "COUNT(um) as totalUnits, " +
           "AVG(um.conversionFactor) as avgConversionFactor, " +
           "MIN(um.conversionFactor) as minConversionFactor, " +
           "MAX(um.conversionFactor) as maxConversionFactor " +
           "FROM UnitsMaster um " +
           "WHERE um.activeFlag = :activeFlag")
    Object[] getConversionFactorStatistics(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find recently added units
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.activeFlag = :activeFlag " +
           "ORDER BY um.insertDate DESC")
    List<UnitsMaster> findRecentlyAddedUnits(@Param("activeFlag") Boolean activeFlag,
                                            Pageable pageable);
    
    /**
     * Find units with missing information
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.activeFlag = :activeFlag " +
           "AND (um.unitSymbol IS NULL OR " +
           "     um.unitSymbol = '' OR " +
           "     um.unitDescription IS NULL OR " +
           "     um.unitDescription = '' OR " +
           "     um.unitCategory IS NULL) " +
           "ORDER BY um.unitName ASC")
    List<UnitsMaster> findUnitsWithMissingInformation(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Search units by name, code, or symbol
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE (LOWER(um.unitName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "       LOWER(um.unitCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "       LOWER(um.unitSymbol) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.displayOrder ASC, um.unitName ASC")
    Page<UnitsMaster> searchByNameCodeOrSymbol(@Param("searchTerm") String searchTerm,
                                              @Param("activeFlag") Boolean activeFlag,
                                              Pageable pageable);
    
    /**
     * Find all units ordered by display order
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.activeFlag = :activeFlag " +
           "ORDER BY um.unitType ASC, um.displayOrder ASC, um.unitName ASC")
    List<UnitsMaster> findAllByDisplayOrder(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Get max display order for a unit type
     */
    @Query("SELECT COALESCE(MAX(um.displayOrder), 0) FROM UnitsMaster um " +
           "WHERE um.unitType = :unitType " +
           "AND um.activeFlag = true")
    Integer getMaxDisplayOrderForType(@Param("unitType") String unitType);
    
    /**
     * Find units that can be converted to each other (same type)
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.unitType = :unitType " +
           "AND um.recCode != :excludeUnitId " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.displayOrder ASC, um.unitName ASC")
    List<UnitsMaster> findConvertibleUnits(@Param("unitType") String unitType,
                                          @Param("excludeUnitId") String excludeUnitId,
                                          @Param("activeFlag") Boolean activeFlag);
    
    /**
     * Find units with complex conversion formulas
     */
    @Query("SELECT um FROM UnitsMaster um " +
           "WHERE um.conversionFormula IS NOT NULL " +
           "AND um.conversionFormula != '' " +
           "AND um.activeFlag = :activeFlag " +
           "ORDER BY um.unitType ASC, um.unitName ASC")
    List<UnitsMaster> findUnitsWithComplexConversions(@Param("activeFlag") Boolean activeFlag);
    
    /**
     * Check circular dependency in base unit chain
     */
    @Query(value = "WITH RECURSIVE unit_hierarchy AS ( " +
           "  SELECT RecCode, BaseUnitId, UnitName, 1 as level " +
           "  FROM UnitsMaster WHERE RecCode = :unitId " +
           "  UNION ALL " +
           "  SELECT u.RecCode, u.BaseUnitId, u.UnitName, uh.level + 1 " +
           "  FROM UnitsMaster u " +
           "  INNER JOIN unit_hierarchy uh ON u.RecCode = uh.BaseUnitId " +
           "  WHERE uh.level < 10 " +
           ") " +
           "SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END " +
           "FROM unit_hierarchy " +
           "WHERE BaseUnitId = :unitId", nativeQuery = true)
    Integer checkCircularDependency(@Param("unitId") String unitId);
}