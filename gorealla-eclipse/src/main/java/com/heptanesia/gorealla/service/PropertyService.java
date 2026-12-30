package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.property.*;
import java.util.List;
import java.util.Map;

public interface PropertyService {
    
    // Property Definition Management
    PropertyDefinitionDTO createPropertyDefinition(PropertyDefinitionDTO propertyDefinitionDTO);
    PropertyDefinitionDTO updatePropertyDefinition(String propertyDefId, PropertyDefinitionDTO propertyDefinitionDTO);
    PropertyDefinitionDTO getPropertyDefinitionById(String propertyDefId);
    void deletePropertyDefinition(String propertyDefId);
    
    // Property Definition Queries
    List<PropertyDefinitionDTO> getGlobalPropertyDefinitions();
    List<PropertyDefinitionDTO> getPropertyDefinitionsByNodeType(String nodeTypeId);
    List<PropertyDefinitionDTO> getPropertiesForNodeType(String nodeTypeId);
    List<PropertyGroupDTO> getGroupedPropertiesForNodeType(String nodeTypeId);
    
    // Node Property Management
    NodePropertyDTO setNodeProperty(String nodeId, String propertyDefId, Object value);
    void setNodeProperties(String nodeId, BulkPropertyUpdateRequest request);
    NodePropertyDTO getNodeProperty(String nodeId, String propertyDefId);
    List<NodePropertyDTO> getNodeProperties(String nodeId);
    void deleteNodeProperty(String nodeId, String propertyDefId);
    
    // Property Validation
    boolean validatePropertyValue(String propertyDefId, Object value);
    Map<String, List<String>> validateNodeProperties(String nodeId);
    boolean hasAllRequiredProperties(String nodeId);
    
    // Property Search
    List<NodePropertyDTO> searchPropertiesByValue(String propertyType, String value);
    Map<String, Object> getNodePropertiesAsMap(String nodeId);
    
    // Utility Methods
    boolean isPropertyNameUnique(String propertyName, String nodeTypeId);
}