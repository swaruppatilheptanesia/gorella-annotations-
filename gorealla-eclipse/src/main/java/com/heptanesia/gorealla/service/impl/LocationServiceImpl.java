package com.heptanesia.gorealla.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.heptanesia.gorealla.dto.master.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.Locations;
import com.heptanesia.gorealla.model.TreeNodes;
import com.heptanesia.gorealla.repository.LocationsRepository;
import com.heptanesia.gorealla.repository.TreeNodesRepository;
import com.heptanesia.gorealla.service.LocationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class LocationServiceImpl implements LocationService {
    
    private static final Logger logger = LoggerFactory.getLogger(LocationServiceImpl.class);
    
    private final LocationsRepository locationsRepository;
    private final TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public LocationServiceImpl(LocationsRepository locationsRepository,
                              TreeNodesRepository projectNodesRepository) {
        this.locationsRepository = locationsRepository;
        this.projectNodesRepository = projectNodesRepository;
    }
    
    @Override
    public LocationDTO createLocation(CreateLocationRequest request) {
        logger.info("Creating new location: {}", request.getLocationName());
        
        // Validate the request
        validateLocationForCreation(request);
        
        Locations location = new Locations();
        
        // Set basic fields
        if (request.getLocationCode() != null && !request.getLocationCode().trim().isEmpty()) {
            location.setLocationCode(request.getLocationCode().trim());
        } else {
            location.setLocationCode(generateLocationCode(request.getLocationType()));
        }
        
        location.setLocationName(request.getLocationName());
        location.setLocationType(request.getLocationType());
        
        // Set hierarchy relationships
        if (request.getParentLocationId() != null) {
            Locations parentLocation = getLocationEntityById(request.getParentLocationId());
            location.setParentLocation(parentLocation);
        }
        
        if (request.getTreeNodeId() != null) {
            TreeNodes projectNode = projectNodesRepository.findById(request.getTreeNodeId())
                    .filter(pn -> pn.getActiveFlag())
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getTreeNodeId()));
            location.setTreeNode(projectNode);
        }
        
        // Set address fields
        location.setAddress(request.getAddress());
        location.setCity(request.getCity());
        location.setState(request.getState());
        location.setCountry(request.getCountry());
        location.setPinCode(request.getPinCode());
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        
        // Set contact fields
        location.setContactPersonName(request.getContactPersonName());
        location.setContactPhone(request.getContactPhone());
        location.setContactEmail(request.getContactEmail());
        
        // Set operational fields
        location.setIsInventoryLocation(request.getIsInventoryLocation());
        location.setIsReceivingLocation(request.getIsReceivingLocation());
        location.setIsIssuingLocation(request.getIsIssuingLocation());
        location.setStorageCapacity(request.getStorageCapacity());
        location.setSecurityLevel(request.getSecurityLevel());
        location.setTimezoneId(request.getTimezoneId());
        location.setLocationStatus(request.getLocationStatus());
        
        // Set metadata fields
        location.setLocationNotes(request.getLocationNotes());
        location.setFacilitiesAvailable(request.getFacilitiesAvailable());
        location.setAccessRestrictions(request.getAccessRestrictions());
        
        // Handle working hours JSON
        if (request.getWorkingHours() != null) {
            location.setWorkingHours(convertMapToJson(request.getWorkingHours()));
        }
        
        location.setInsertUser(getCurrentUserId());
        
        Locations savedLocation = locationsRepository.save(location);
        
        logger.info("Created location: {}", savedLocation.getRecCode());
        return mapEntityToDto(savedLocation);
    }
    
    @Override
    public LocationDTO updateLocation(String locationId, LocationDTO locationDTO) {
        logger.info("Updating location: {}", locationId);
        
        // Validate the update
        validateLocationForUpdate(locationId, locationDTO);
        
        Locations location = getLocationEntityById(locationId);
        
        // Update fields
        mapDtoToEntity(locationDTO, location);
        location.setUpdateUser(getCurrentUserId());
        
        Locations updatedLocation = locationsRepository.save(location);
        
        logger.info("Updated location: {}", locationId);
        return mapEntityToDto(updatedLocation);
    }
    
    @Override
    @Transactional(readOnly = true)
    public LocationDTO getLocationById(String locationId) {
        Locations location = locationsRepository.findByIdWithDetails(locationId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Location", locationId));
        return mapEntityToDto(location);
    }
    
    @Override
    public void deleteLocation(String locationId) {
        logger.info("Deleting location: {}", locationId);
        
        if (!canDeleteLocation(locationId)) {
            throw new BusinessException("Cannot delete location - it may have child locations or other dependencies");
        }
        
        Locations location = getLocationEntityById(locationId);
        location.setActiveFlag(false);
        location.setUpdateUser(getCurrentUserId());
        
        locationsRepository.save(location);
        
        logger.info("Deleted location: {}", locationId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LocationDTO> searchLocations(String searchTerm, LocationSearchRequest request, Pageable pageable) {
        logger.info("Searching locations with term: '{}' and filters", searchTerm);
        
        Page<Locations> locationsPage = locationsRepository.searchLocationsWithFilters(
                searchTerm != null && !searchTerm.trim().isEmpty() ? searchTerm.trim() : null,
                request.getLocationType(),
                request.getLocationStatus(),
                request.getParentLocationId(),
                request.getTreeNodeId(),
                request.getCity(),
                request.getState(),
                request.getPinCode(),
                request.getSecurityLevel(),
                request.getIsInventoryLocation(),
                request.getIsReceivingLocation(),
                request.getIsIssuingLocation(),
                request.getIncludeInactive() != null ? request.getIncludeInactive() : false,
                pageable);
        
        return locationsPage.map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LocationDTO> getAllLocations(Pageable pageable) {
        Page<Locations> locationsPage = locationsRepository.findAll(pageable);
        return locationsPage.map(this::mapEntityToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getLocationsByType(String locationType) {
        List<Locations> locations = locationsRepository.findByLocationTypeAndActiveFlag(locationType, true);
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getLocationsByStatus(String locationStatus) {
        List<Locations> locations = locationsRepository.findByLocationStatusAndActiveFlag(locationStatus, true);
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getLocationsByParent(String parentLocationId) {
        List<Locations> locations = locationsRepository.findByParentLocationRecCodeAndActiveFlag(parentLocationId, true);
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getLocationsByProject(String projectNodeId) {
        List<Locations> locations = locationsRepository.findByTreeNodeRecCodeAndActiveFlag(projectNodeId, true);
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getLocationsByCity(String city) {
        List<Locations> locations = locationsRepository.findByCity(city);
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getLocationsByState(String state) {
        List<Locations> locations = locationsRepository.findByState(state);
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getLocationsByPinCode(String pinCode) {
        List<Locations> locations = locationsRepository.findByPinCode(pinCode);
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getInventoryLocations() {
        List<Locations> locations = locationsRepository.findInventoryLocations();
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getReceivingLocations() {
        List<Locations> locations = locationsRepository.findReceivingLocations();
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getIssuingLocations() {
        List<Locations> locations = locationsRepository.findIssuingLocations();
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getLocationsByCapabilities(Boolean isInventoryLocation, 
                                                       Boolean isReceivingLocation, 
                                                       Boolean isIssuingLocation) {
        Page<Locations> locationsPage = locationsRepository.searchLocationsWithFilters(
                null, null, null, null, null, null, null, null, null,
                isInventoryLocation, isReceivingLocation, isIssuingLocation, true,
                Pageable.unpaged());
        
        return locationsPage.getContent().stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getRootLocations() {
        List<Locations> locations = locationsRepository.findRootLocations();
        return locations.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LocationDTO> getLocationChildren(String parentLocationId) {
        return getLocationsByParent(parentLocationId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasChildren(String locationId) {
        return getChildrenCount(locationId) > 0;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long getChildrenCount(String locationId) {
        return locationsRepository.countByParentLocationRecCodeAndActiveFlag(locationId, true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isLocationCodeUnique(String locationCode, String excludeId) {
        return !locationsRepository.existsByLocationCodeAndActiveFlag(locationCode, excludeId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteLocation(String locationId) {
        // Check if location has children
        long childCount = getChildrenCount(locationId);
        if (childCount > 0) {
            return false;
        }
        
        // Add additional business logic checks here
        // For example, check if location is referenced by inventory, orders, etc.
        
        return true;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getLocationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalLocations", locationsRepository.countByLocationTypeAndActiveFlag(null, true));
        stats.put("countByType", getLocationCountByType());
        stats.put("countByStatus", getLocationCountByStatus());
        stats.put("countByState", getLocationCountByState());
        stats.put("inventoryLocations", locationsRepository.findInventoryLocations().size());
        stats.put("receivingLocations", locationsRepository.findReceivingLocations().size());
        stats.put("issuingLocations", locationsRepository.findIssuingLocations().size());
        
        return stats;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getLocationCountByType() {
        Map<String, Long> counts = new HashMap<>();
        
        List<String> types = List.of("Project", "Office", "Department", "Warehouse");
        for (String type : types) {
            counts.put(type, locationsRepository.countByLocationType(type));
        }
        
        return counts;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getLocationCountByStatus() {
        Map<String, Long> counts = new HashMap<>();
        
        List<String> statuses = List.of("Active", "Inactive", "UnderConstruction");
        for (String status : statuses) {
            counts.put(status, locationsRepository.countByLocationStatus(status));
        }
        
        return counts;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getLocationCountByState() {
        // This would require a custom query to group by state
        // For now, returning empty map - can be implemented based on specific requirements
        return new HashMap<>();
    }
    
    @Override
    public void validateLocationForCreation(CreateLocationRequest request) {
        // Validate location code uniqueness if provided
        if (request.getLocationCode() != null && !request.getLocationCode().trim().isEmpty()) {
            if (!isLocationCodeUnique(request.getLocationCode().trim(), null)) {
                throw new DuplicateResourceException("Location", "locationCode", request.getLocationCode());
            }
        }
        
        // Validate parent location exists if specified
        if (request.getParentLocationId() != null) {
            getLocationEntityById(request.getParentLocationId());
        }
        
        // Validate project node exists if specified
        if (request.getTreeNodeId() != null) {
            projectNodesRepository.findById(request.getTreeNodeId())
                    .filter(TreeNodes::getActiveFlag)
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getTreeNodeId()));
        }
    }
    
    @Override
    public void validateLocationForUpdate(String locationId, LocationDTO locationDTO) {
        // Check location code uniqueness if changed
        if (locationDTO.getLocationCode() != null) {
            if (!isLocationCodeUnique(locationDTO.getLocationCode(), locationId)) {
                throw new DuplicateResourceException("Location", "locationCode", locationDTO.getLocationCode());
            }
        }
        
        // Validate parent location exists if specified
        if (locationDTO.getParentLocationId() != null) {
            getLocationEntityById(locationDTO.getParentLocationId());
            
            // Prevent circular reference
            if (locationDTO.getParentLocationId().equals(locationId)) {
                throw new ValidationException("Location cannot be its own parent");
            }
        }
        
        // Validate project node exists if specified
        if (locationDTO.getTreeNodeId() != null) {
            projectNodesRepository.findById(locationDTO.getTreeNodeId())
                    .filter(TreeNodes::getActiveFlag)
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", locationDTO.getTreeNodeId()));
        }
    }
    
    // Helper methods
    
    private Locations getLocationEntityById(String locationId) {
        return locationsRepository.findById(locationId)
                .filter(Locations::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Location", locationId));
    }
    
    private LocationDTO mapEntityToDto(Locations entity) {
        LocationDTO dto = new LocationDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setLocationCode(entity.getLocationCode());
        dto.setLocationName(entity.getLocationName());
        dto.setLocationType(entity.getLocationType());
        dto.setParentLocationId(entity.getParentLocation() != null ? entity.getParentLocation().getRecCode() : null);
        dto.setParentLocationName(entity.getParentLocation() != null ? entity.getParentLocation().getLocationName() : null);
        dto.setTreeNodeId(entity.getTreeNode() != null ? entity.getTreeNode().getRecCode() : null);
        dto.setTreeNodeName(entity.getTreeNode() != null ? entity.getTreeNode().getNodeName() : null);
        dto.setAddress(entity.getAddress());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setCountry(entity.getCountry());
        dto.setPinCode(entity.getPinCode());
        dto.setLatitude(entity.getLatitude());
        dto.setLongitude(entity.getLongitude());
        dto.setContactPersonName(entity.getContactPersonName());
        dto.setContactPhone(entity.getContactPhone());
        dto.setContactEmail(entity.getContactEmail());
        dto.setIsInventoryLocation(entity.getIsInventoryLocation());
        dto.setIsReceivingLocation(entity.getIsReceivingLocation());
        dto.setIsIssuingLocation(entity.getIsIssuingLocation());
        dto.setStorageCapacity(entity.getStorageCapacity());
        dto.setSecurityLevel(entity.getSecurityLevel());
        dto.setWorkingHours(convertJsonToMap(entity.getWorkingHours()));
        dto.setTimezoneId(entity.getTimezoneId());
        dto.setLocationStatus(entity.getLocationStatus());
        dto.setLocationNotes(entity.getLocationNotes());
        dto.setFacilitiesAvailable(entity.getFacilitiesAvailable());
        dto.setAccessRestrictions(entity.getAccessRestrictions());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Set computed fields
        Long childCount = getChildrenCount(entity.getRecCode());
        dto.setChildCount(childCount.intValue());
        dto.setHasChildren(childCount > 0);
        
        return dto;
    }
    
    private void mapDtoToEntity(LocationDTO dto, Locations entity) {
        if (dto.getLocationCode() != null) entity.setLocationCode(dto.getLocationCode());
        if (dto.getLocationName() != null) entity.setLocationName(dto.getLocationName());
        if (dto.getLocationType() != null) entity.setLocationType(dto.getLocationType());
        
        // Handle parent location
        if (dto.getParentLocationId() != null) {
            Locations parentLocation = getLocationEntityById(dto.getParentLocationId());
            entity.setParentLocation(parentLocation);
        } else if (dto.getParentLocationId() == null && entity.getParentLocation() != null) {
            entity.setParentLocation(null);
        }
        
        // Handle project node
        if (dto.getTreeNodeId() != null) {
            TreeNodes projectNode = projectNodesRepository.findById(dto.getTreeNodeId())
                    .filter(TreeNodes::getActiveFlag)
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", dto.getTreeNodeId()));
            entity.setTreeNode(projectNode);
        } else if (dto.getTreeNodeId() == null && entity.getTreeNode() != null) {
            entity.setTreeNode(null);
        }
        
        if (dto.getAddress() != null) entity.setAddress(dto.getAddress());
        if (dto.getCity() != null) entity.setCity(dto.getCity());
        if (dto.getState() != null) entity.setState(dto.getState());
        if (dto.getCountry() != null) entity.setCountry(dto.getCountry());
        if (dto.getPinCode() != null) entity.setPinCode(dto.getPinCode());
        if (dto.getLatitude() != null) entity.setLatitude(dto.getLatitude());
        if (dto.getLongitude() != null) entity.setLongitude(dto.getLongitude());
        if (dto.getContactPersonName() != null) entity.setContactPersonName(dto.getContactPersonName());
        if (dto.getContactPhone() != null) entity.setContactPhone(dto.getContactPhone());
        if (dto.getContactEmail() != null) entity.setContactEmail(dto.getContactEmail());
        if (dto.getIsInventoryLocation() != null) entity.setIsInventoryLocation(dto.getIsInventoryLocation());
        if (dto.getIsReceivingLocation() != null) entity.setIsReceivingLocation(dto.getIsReceivingLocation());
        if (dto.getIsIssuingLocation() != null) entity.setIsIssuingLocation(dto.getIsIssuingLocation());
        if (dto.getStorageCapacity() != null) entity.setStorageCapacity(dto.getStorageCapacity());
        if (dto.getSecurityLevel() != null) entity.setSecurityLevel(dto.getSecurityLevel());
        if (dto.getWorkingHours() != null) entity.setWorkingHours(convertMapToJson(dto.getWorkingHours()));
        if (dto.getTimezoneId() != null) entity.setTimezoneId(dto.getTimezoneId());
        if (dto.getLocationStatus() != null) entity.setLocationStatus(dto.getLocationStatus());
        if (dto.getLocationNotes() != null) entity.setLocationNotes(dto.getLocationNotes());
        if (dto.getFacilitiesAvailable() != null) entity.setFacilitiesAvailable(dto.getFacilitiesAvailable());
        if (dto.getAccessRestrictions() != null) entity.setAccessRestrictions(dto.getAccessRestrictions());
    }
    
    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "system";
    }
    
    private String convertMapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            logger.error("Error converting map to JSON", e);
            return null;
        }
    }
    
    private Map<String, Object> convertJsonToMap(String json) {
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to map", e);
            return new HashMap<>();
        }
    }
    
    private String generateLocationCode(String locationType) {
        // Generate location code based on type
        String prefix = switch (locationType.toLowerCase()) {
            case "project" -> "PRJ";
            case "office" -> "OFF";
            case "department" -> "DEPT";
            case "warehouse" -> "WH";
            default -> "LOC";
        };
        
        // Get count of existing locations of this type
        long count = locationsRepository.countByLocationType(locationType);
        
        return String.format("%s%04d", prefix, count + 1);
    }
}