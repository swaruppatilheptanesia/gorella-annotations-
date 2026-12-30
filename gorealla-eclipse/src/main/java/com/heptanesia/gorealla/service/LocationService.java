package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.master.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface LocationService {
    
    // CRUD Operations
    LocationDTO createLocation(CreateLocationRequest request);
    LocationDTO updateLocation(String locationId, LocationDTO locationDTO);
    LocationDTO getLocationById(String locationId);
    void deleteLocation(String locationId);
    
    // Search and Filtering
    Page<LocationDTO> searchLocations(String searchTerm, LocationSearchRequest request, Pageable pageable);
    Page<LocationDTO> getAllLocations(Pageable pageable);
    List<LocationDTO> getLocationsByType(String locationType);
    List<LocationDTO> getLocationsByStatus(String locationStatus);
    List<LocationDTO> getLocationsByParent(String parentLocationId);
    List<LocationDTO> getLocationsByProject(String projectNodeId);
    
    // Geographic Queries
    List<LocationDTO> getLocationsByCity(String city);
    List<LocationDTO> getLocationsByState(String state);
    List<LocationDTO> getLocationsByPinCode(String pinCode);
    
    // Operational Capabilities
    List<LocationDTO> getInventoryLocations();
    List<LocationDTO> getReceivingLocations();
    List<LocationDTO> getIssuingLocations();
    List<LocationDTO> getLocationsByCapabilities(Boolean isInventoryLocation, 
                                                Boolean isReceivingLocation, 
                                                Boolean isIssuingLocation);
    
    // Hierarchy Operations
    List<LocationDTO> getRootLocations();
    List<LocationDTO> getLocationChildren(String parentLocationId);
    boolean hasChildren(String locationId);
    Long getChildrenCount(String locationId);
    
    // Validation Methods
    boolean isLocationCodeUnique(String locationCode, String excludeId);
    boolean canDeleteLocation(String locationId);
    
    // Statistics and Reporting
    Map<String, Object> getLocationStatistics();
    Map<String, Long> getLocationCountByType();
    Map<String, Long> getLocationCountByStatus();
    Map<String, Long> getLocationCountByState();
    
    // Validation
    void validateLocationForCreation(CreateLocationRequest request);
    void validateLocationForUpdate(String locationId, LocationDTO locationDTO);
}