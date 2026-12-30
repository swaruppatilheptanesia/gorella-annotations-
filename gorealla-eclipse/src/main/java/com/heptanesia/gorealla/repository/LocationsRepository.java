package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.Locations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationsRepository extends JpaRepository<Locations, String> {
    
    // Basic queries
    Optional<Locations> findByLocationCodeAndActiveFlag(String locationCode, Boolean activeFlag);
    
    List<Locations> findByLocationTypeAndActiveFlag(String locationType, Boolean activeFlag);
    
    List<Locations> findByLocationStatusAndActiveFlag(String locationStatus, Boolean activeFlag);
    
    List<Locations> findByParentLocationRecCodeAndActiveFlag(String parentLocationId, Boolean activeFlag);
    
    List<Locations> findByTreeNodeRecCodeAndActiveFlag(String projectNodeId, Boolean activeFlag);
    
    // Count queries
    long countByParentLocationRecCodeAndActiveFlag(String parentLocationId, Boolean activeFlag);
    
    long countByLocationTypeAndActiveFlag(String locationType, Boolean activeFlag);
    
    // Search queries
    @Query("SELECT l FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND (:searchTerm IS NULL OR " +
           "    LOWER(l.locationName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "    LOWER(l.locationCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "    LOWER(l.city) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "    LOWER(l.state) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "    l.pinCode LIKE CONCAT('%', :searchTerm, '%'))")
    Page<Locations> searchLocations(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query("SELECT l FROM Locations l " +
           "LEFT JOIN FETCH l.parentLocation " +
           "LEFT JOIN FETCH l.projectNode " +
           "WHERE l.activeFlag = :activeFlag " +
           "AND (:searchTerm IS NULL OR " +
           "    LOWER(l.locationName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "    LOWER(l.locationCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "    LOWER(l.city) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "    LOWER(l.state) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "    l.pinCode LIKE CONCAT('%', :searchTerm, '%')) " +
           "AND (:locationType IS NULL OR l.locationType = :locationType) " +
           "AND (:locationStatus IS NULL OR l.locationStatus = :locationStatus) " +
           "AND (:parentLocationId IS NULL OR l.parentLocation.recCode = :parentLocationId) " +
           "AND (:projectNodeId IS NULL OR l.projectNode.recCode = :projectNodeId) " +
           "AND (:city IS NULL OR LOWER(l.city) = LOWER(:city)) " +
           "AND (:state IS NULL OR LOWER(l.state) = LOWER(:state)) " +
           "AND (:pinCode IS NULL OR l.pinCode = :pinCode) " +
           "AND (:securityLevel IS NULL OR l.securityLevel = :securityLevel) " +
           "AND (:isInventoryLocation IS NULL OR l.isInventoryLocation = :isInventoryLocation) " +
           "AND (:isReceivingLocation IS NULL OR l.isReceivingLocation = :isReceivingLocation) " +
           "AND (:isIssuingLocation IS NULL OR l.isIssuingLocation = :isIssuingLocation)")
    Page<Locations> searchLocationsWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("locationType") String locationType,
            @Param("locationStatus") String locationStatus,
            @Param("parentLocationId") String parentLocationId,
            @Param("projectNodeId") String projectNodeId,
            @Param("city") String city,
            @Param("state") String state,
            @Param("pinCode") String pinCode,
            @Param("securityLevel") String securityLevel,
            @Param("isInventoryLocation") Boolean isInventoryLocation,
            @Param("isReceivingLocation") Boolean isReceivingLocation,
            @Param("isIssuingLocation") Boolean isIssuingLocation,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Specific queries for operational capabilities
    @Query("SELECT l FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND l.isInventoryLocation = true " +
           "AND l.locationStatus = 'Active'")
    List<Locations> findInventoryLocations();
    
    @Query("SELECT l FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND l.isReceivingLocation = true " +
           "AND l.locationStatus = 'Active'")
    List<Locations> findReceivingLocations();
    
    @Query("SELECT l FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND l.isIssuingLocation = true " +
           "AND l.locationStatus = 'Active'")
    List<Locations> findIssuingLocations();
    
    // Hierarchy queries
    @Query("SELECT l FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND l.parentLocation IS NULL " +
           "ORDER BY l.locationName")
    List<Locations> findRootLocations();
    
    @Query("SELECT l FROM Locations l " +
           "LEFT JOIN FETCH l.parentLocation " +
           "LEFT JOIN FETCH l.projectNode " +
           "WHERE l.recCode = :locationId " +
           "AND l.activeFlag = :activeFlag")
    Optional<Locations> findByIdWithDetails(@Param("locationId") String locationId, @Param("activeFlag") Boolean activeFlag);
    
    // Geographic queries
    @Query("SELECT l FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND l.city = :city " +
           "ORDER BY l.locationName")
    List<Locations> findByCity(@Param("city") String city);
    
    @Query("SELECT l FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND l.state = :state " +
           "ORDER BY l.city, l.locationName")
    List<Locations> findByState(@Param("state") String state);
    
    @Query("SELECT l FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND l.pinCode = :pinCode " +
           "ORDER BY l.locationName")
    List<Locations> findByPinCode(@Param("pinCode") String pinCode);
    
    // Validation queries
    @Query("SELECT COUNT(l) > 0 FROM Locations l " +
           "WHERE l.locationCode = :locationCode " +
           "AND l.activeFlag = true " +
           "AND (:excludeId IS NULL OR l.recCode != :excludeId)")
    boolean existsByLocationCodeAndActiveFlag(@Param("locationCode") String locationCode, @Param("excludeId") String excludeId);
    
    // Statistics queries
    @Query("SELECT COUNT(l) FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND l.locationType = :locationType")
    long countByLocationType(@Param("locationType") String locationType);
    
    @Query("SELECT COUNT(l) FROM Locations l " +
           "WHERE l.activeFlag = true " +
           "AND l.locationStatus = :locationStatus")
    long countByLocationStatus(@Param("locationStatus") String locationStatus);
}