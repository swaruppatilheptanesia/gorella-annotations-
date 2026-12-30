package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.property.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.service.PropertyService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class PropertyServiceImpl implements PropertyService {
    
    private static final Logger logger = LoggerFactory.getLogger(PropertyServiceImpl.class);
    
    @Autowired
    private PropertyDefinitionsRepository propertyDefinitionsRepository;
    
    @Autowired
    private NodePropertiesRepository nodePropertiesRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private NodeTypesRepository nodeTypesRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    public PropertyDefinitionDTO createPropertyDefinition(PropertyDefinitionDTO propertyDefinitionDTO) {
        logger.info("Creating property definition: {}", propertyDefinitionDTO.getPropertyName());
        
        // Validate uniqueness
        if (propertyDefinitionsRepository.existsByPropertyNameAndNodeType(
                propertyDefinitionDTO.getPropertyName(), 
                propertyDefinitionDTO.getNodeTypeId())) {
            throw new DuplicateResourceException("PropertyDefinition", "propertyName", 
                    propertyDefinitionDTO.getPropertyName());
        }
        
        PropertyDefinitions propertyDef = new PropertyDefinitions();
        mapDtoToEntity(propertyDefinitionDTO, propertyDef);
        
        // Set node type if provided
        if (propertyDefinitionDTO.getNodeTypeId() != null) {
            NodeTypes nodeType = nodeTypesRepository.findById(propertyDefinitionDTO.getNodeTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("NodeType", 
                            propertyDefinitionDTO.getNodeTypeId()));
            propertyDef.setNodeType(nodeType);
        }
        
        PropertyDefinitions savedDef = propertyDefinitionsRepository.save(propertyDef);
        return mapEntityToDto(savedDef);
    }
    
    @Override
    public PropertyDefinitionDTO updatePropertyDefinition(String propertyDefId, 
            PropertyDefinitionDTO propertyDefinitionDTO) {
        logger.info("Updating property definition: {}", propertyDefId);
        
        PropertyDefinitions propertyDef = getPropertyDefinitionEntityById(propertyDefId);
        
        // Check name uniqueness if changed
        if (!propertyDef.getPropertyName().equals(propertyDefinitionDTO.getPropertyName())) {
            if (propertyDefinitionsRepository.existsByPropertyNameAndNodeType(
                    propertyDefinitionDTO.getPropertyName(), 
                    propertyDef.getNodeType() != null ? propertyDef.getNodeType().getRecCode() : null)) {
                throw new DuplicateResourceException("PropertyDefinition", "propertyName", 
                        propertyDefinitionDTO.getPropertyName());
            }
        }
        
        mapDtoToEntity(propertyDefinitionDTO, propertyDef);
        PropertyDefinitions updatedDef = propertyDefinitionsRepository.save(propertyDef);
        return mapEntityToDto(updatedDef);
    }
    
    @Override
    public PropertyDefinitionDTO getPropertyDefinitionById(String propertyDefId) {
        PropertyDefinitions propertyDef = getPropertyDefinitionEntityById(propertyDefId);
        return mapEntityToDto(propertyDef);
    }
    
    @Override
    public void deletePropertyDefinition(String propertyDefId) {
        logger.info("Deleting property definition: {}", propertyDefId);
        
        PropertyDefinitions propertyDef = getPropertyDefinitionEntityById(propertyDefId);
        
        // Check if property is in use
        long usageCount = nodePropertiesRepository.countByPropertyDefinitionRecCodeAndActiveFlag(
                propertyDefId, true);
        if (usageCount > 0) {
            throw new BusinessException("Cannot delete property definition that is in use");
        }
        
        propertyDef.setActiveFlag(false);
        propertyDefinitionsRepository.save(propertyDef);
    }
    
    @Override
    public List<PropertyDefinitionDTO> getGlobalPropertyDefinitions() {
        return propertyDefinitionsRepository.findByNodeTypeIsNullAndActiveFlag(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<PropertyDefinitionDTO> getPropertyDefinitionsByNodeType(String nodeTypeId) {
        return propertyDefinitionsRepository.findByNodeTypeRecCodeAndActiveFlagOrderByDisplayOrder(
                nodeTypeId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<PropertyDefinitionDTO> getPropertiesForNodeType(String nodeTypeId) {
        return propertyDefinitionsRepository.findPropertiesForNodeType(nodeTypeId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<PropertyGroupDTO> getGroupedPropertiesForNodeType(String nodeTypeId) {
        List<PropertyDefinitions> properties = propertyDefinitionsRepository
                .findPropertiesForNodeType(nodeTypeId, true);
        
        // Group by property group
        Map<String, List<PropertyDefinitions>> groupedProps = properties.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getPropertyGroup() != null ? p.getPropertyGroup() : "General",
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
        
        // Convert to DTOs
        List<PropertyGroupDTO> groups = new ArrayList<>();
        int displayOrder = 0;
        
        for (Map.Entry<String, List<PropertyDefinitions>> entry : groupedProps.entrySet()) {
            PropertyGroupDTO group = new PropertyGroupDTO();
            group.setGroupName(entry.getKey());
            group.setDisplayOrder(displayOrder++);
            group.setProperties(entry.getValue().stream()
                    .map(this::mapEntityToDto)
                    .collect(Collectors.toList()));
            groups.add(group);
        }
        
        return groups;
    }
    
    @Override
    public NodePropertyDTO setNodeProperty(String nodeId, String propertyDefId, Object value) {
        logger.info("Setting property {} for node {}", propertyDefId, nodeId);
        
        // Validate node exists
        TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        
        // Get property definition as DTO for validation
        PropertyDefinitionDTO propertyDefDto = getPropertyDefinitionById(propertyDefId);
        
        // Validate value
        if (!validatePropertyValue(propertyDefId, value)) {
            throw new ValidationException("Invalid value for property: " + propertyDefDto.getPropertyName());
        }
        
        // Get property definition entity for persistence
        PropertyDefinitions propertyDef = getPropertyDefinitionEntityById(propertyDefId);
        
        // Find or create property
        NodeProperties nodeProperty = nodePropertiesRepository
                .findByNodeRecCodeAndPropertyDefinitionRecCodeAndActiveFlag(nodeId, propertyDefId, true)
                .orElseGet(() -> {
                    NodeProperties np = new NodeProperties();
                    np.setNode(node);
                    np.setPropertyDefinition(propertyDef);
                    return np;
                });
        
        // Set value based on property type
        nodeProperty.setValue(value);
        nodeProperty.setLastValidatedDate(LocalDateTime.now());
        nodeProperty.setValidationStatus("Valid");
        
        NodeProperties savedProperty = nodePropertiesRepository.save(nodeProperty);
        return mapNodePropertyToDto(savedProperty);
    }
    
    @Override
    public void setNodeProperties(String nodeId, BulkPropertyUpdateRequest request) {
        logger.info("Bulk updating properties for node: {}", nodeId);
        
        // Validate node exists
        @SuppressWarnings("unused")
		TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        
        List<String> errors = new ArrayList<>();
        
        for (BulkPropertyUpdateRequest.PropertyValueRequest propValue : request.getProperties()) {
            try {
                setNodeProperty(nodeId, propValue.getPropertyDefinitionId(), propValue.getValue());
            } catch (Exception e) {
                errors.add(String.format("Property %s: %s", 
                        propValue.getPropertyDefinitionId(), e.getMessage()));
            }
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException("Errors updating properties: " + String.join(", ", errors));
        }
    }
    
    @Override
    public NodePropertyDTO getNodeProperty(String nodeId, String propertyDefId) {
        NodeProperties nodeProperty = nodePropertiesRepository
                .findByNodeRecCodeAndPropertyDefinitionRecCodeAndActiveFlag(nodeId, propertyDefId, true)
                .orElseThrow(() -> new ResourceNotFoundException("NodeProperty", 
                        "nodeId=" + nodeId + ",propertyDefId=" + propertyDefId));
        
        return mapNodePropertyToDto(nodeProperty);
    }
    
    @Override
    public List<NodePropertyDTO> getNodeProperties(String nodeId) {
        return nodePropertiesRepository.findByNodeIdWithDefinitions(nodeId, true)
                .stream()
                .map(this::mapNodePropertyToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void deleteNodeProperty(String nodeId, String propertyDefId) {
        logger.info("Deleting property {} for node {}", propertyDefId, nodeId);
        
        NodeProperties nodeProperty = nodePropertiesRepository
                .findByNodeRecCodeAndPropertyDefinitionRecCodeAndActiveFlag(nodeId, propertyDefId, true)
                .orElseThrow(() -> new ResourceNotFoundException("NodeProperty", 
                        "nodeId=" + nodeId + ",propertyDefId=" + propertyDefId));
        
        // Check if property is required
        if (nodeProperty.getPropertyDefinition().getIsRequired()) {
            throw new BusinessException("Cannot delete required property");
        }
        
        nodeProperty.setActiveFlag(false);
        nodePropertiesRepository.save(nodeProperty);
    }
    
    @Override
    public boolean validatePropertyValue(String propertyDefId, Object value) {
        PropertyDefinitionDTO propertyDef = getPropertyDefinitionById(propertyDefId);
        
        // Null check for required properties
        if (propertyDef.getIsRequired() && value == null) {
            return false;
        }
        
        // Skip validation for null values on optional properties
        if (value == null) {
            return true;
        }
        
        // Type-specific validation
        switch (propertyDef.getPropertyType()) {
            case "Text":
                return validateTextValue(value, propertyDef);
            case "Number":
            case "Currency":
                return validateNumericValue(value, propertyDef);
            case "Date":
                return validateDateValue(value, propertyDef);
            case "Boolean":
                return value instanceof Boolean;
            case "Email":
                return validateEmailValue(value);
            case "Phone":
                return validatePhoneValue(value);
            default:
                return true;
        }
    }
    
    @Override
    public Map<String, List<String>> validateNodeProperties(String nodeId) {
        TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        
        Map<String, List<String>> validationErrors = new HashMap<>();
        
        // Get all properties for the node
        List<NodeProperties> nodeProperties = nodePropertiesRepository
                .findByNodeRecCodeAndActiveFlag(nodeId, true);
        
        // Create a map of property definition DTOs for validation
        Map<String, PropertyDefinitionDTO> propertyDefMap = new HashMap<>();
        for (NodeProperties prop : nodeProperties) {
            String propDefId = prop.getPropertyDefinition().getRecCode();
            if (!propertyDefMap.containsKey(propDefId)) {
                propertyDefMap.put(propDefId, getPropertyDefinitionById(propDefId));
            }
        }
        
        // Validate each property
        for (NodeProperties prop : nodeProperties) {
            List<String> errors = new ArrayList<>();
            Object value = prop.getValue();
            String propDefId = prop.getPropertyDefinition().getRecCode();
            
            if (!validatePropertyValue(propDefId, value)) {
                errors.add("Invalid value");
            }
            
            if (!errors.isEmpty()) {
                PropertyDefinitionDTO propDef = propertyDefMap.get(propDefId);
                validationErrors.put(propDef.getPropertyName(), errors);
                prop.setValidationStatus("Invalid");
                prop.setValidationErrors(convertListToJson(errors));
            } else {
                prop.setValidationStatus("Valid");
                prop.setValidationErrors(null);
            }
            
            prop.setLastValidatedDate(LocalDateTime.now());
            nodePropertiesRepository.save(prop);
        }
        
        // Check for missing required properties
        List<PropertyDefinitions> requiredProps = propertyDefinitionsRepository
                .findPropertiesForNodeType(node.getNodeType().getRecCode(), true)
                .stream()
                .filter(PropertyDefinitions::getIsRequired)
                .collect(Collectors.toList());
        
        Set<String> existingPropIds = nodeProperties.stream()
                .map(np -> np.getPropertyDefinition().getRecCode())
                .collect(Collectors.toSet());
        
        for (PropertyDefinitions reqProp : requiredProps) {
            if (!existingPropIds.contains(reqProp.getRecCode())) {
                validationErrors.put(reqProp.getPropertyName(), 
                        Arrays.asList("Required property is missing"));
            }
        }
        
        return validationErrors;
    }
    
    @Override
    public boolean hasAllRequiredProperties(String nodeId) {
        TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        
        return nodePropertiesRepository.hasAllRequiredProperties(
                nodeId, node.getNodeType().getRecCode());
    }
    
    @Override
    public List<NodePropertyDTO> searchPropertiesByValue(String propertyType, String value) {
        return nodePropertiesRepository.findByPropertyTypeAndTextValue(propertyType, value, true)
                .stream()
                .map(this::mapNodePropertyToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getNodePropertiesAsMap(String nodeId) {
        List<NodeProperties> properties = nodePropertiesRepository
                .findByNodeIdWithDefinitions(nodeId, true);
        
        Map<String, Object> propertyMap = new HashMap<>();
        
        for (NodeProperties prop : properties) {
            String key = prop.getPropertyDefinition().getPropertyName();
            Object value = prop.getValue();
            propertyMap.put(key, value);
        }
        
        return propertyMap;
    }
    
    @Override
    public boolean isPropertyNameUnique(String propertyName, String nodeTypeId) {
        return !propertyDefinitionsRepository.existsByPropertyNameAndNodeType(
                propertyName, nodeTypeId);
    }
    
    // Helper methods
    private PropertyDefinitions getPropertyDefinitionEntityById(String propertyDefId) {
        return propertyDefinitionsRepository.findById(propertyDefId)
                .filter(PropertyDefinitions::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("PropertyDefinition", propertyDefId));
    }
    
    private boolean validateTextValue(Object value, PropertyDefinitionDTO propertyDef) {
        if (!(value instanceof String)) {
            return false;
        }
        
        String textValue = (String) value;
        Map<String, Object> rules = propertyDef.getValidationRules();
        
        if (rules != null) {
            // Check min length
            if (rules.containsKey("minLength")) {
                int minLength = ((Number) rules.get("minLength")).intValue();
                if (textValue.length() < minLength) {
                    return false;
                }
            }
            
            // Check max length
            if (rules.containsKey("maxLength")) {
                int maxLength = ((Number) rules.get("maxLength")).intValue();
                if (textValue.length() > maxLength) {
                    return false;
                }
            }
            
            // Check pattern
            if (rules.containsKey("pattern")) {
                String pattern = (String) rules.get("pattern");
                if (!Pattern.matches(pattern, textValue)) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private boolean validateNumericValue(Object value, PropertyDefinitionDTO propertyDef) {
        BigDecimal numValue;
        
        try {
            if (value instanceof BigDecimal) {
                numValue = (BigDecimal) value;
            } else if (value instanceof Number) {
                numValue = new BigDecimal(value.toString());
            } else if (value instanceof String) {
                numValue = new BigDecimal((String) value);
            } else {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        
        Map<String, Object> rules = propertyDef.getValidationRules();
        
        if (rules != null) {
            // Check min value
            if (rules.containsKey("min")) {
                BigDecimal min = new BigDecimal(rules.get("min").toString());
                if (numValue.compareTo(min) < 0) {
                    return false;
                }
            }
            
            // Check max value
            if (rules.containsKey("max")) {
                BigDecimal max = new BigDecimal(rules.get("max").toString());
                if (numValue.compareTo(max) > 0) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private boolean validateDateValue(Object value, PropertyDefinitionDTO propertyDef) {
        LocalDate dateValue;
        
        try {
            if (value instanceof LocalDate) {
                dateValue = (LocalDate) value;
            } else if (value instanceof String) {
                dateValue = LocalDate.parse((String) value);
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
        
        Map<String, Object> rules = propertyDef.getValidationRules();
        
        if (rules != null) {
            // Check min date
            if (rules.containsKey("minDate")) {
                LocalDate minDate = LocalDate.parse(rules.get("minDate").toString());
                if (dateValue.isBefore(minDate)) {
                    return false;
                }
            }
            
            // Check max date
            if (rules.containsKey("maxDate")) {
                LocalDate maxDate = LocalDate.parse(rules.get("maxDate").toString());
                if (dateValue.isAfter(maxDate)) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private boolean validateEmailValue(Object value) {
        if (!(value instanceof String)) {
            return false;
        }
        
        String email = (String) value;
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return Pattern.matches(emailRegex, email);
    }
    
    private boolean validatePhoneValue(Object value) {
        if (!(value instanceof String)) {
            return false;
        }
        
        String phone = (String) value;
        String phoneRegex = "^[0-9]{10}$";
        return Pattern.matches(phoneRegex, phone);
    }
    
    private PropertyDefinitionDTO mapEntityToDto(PropertyDefinitions entity) {
        PropertyDefinitionDTO dto = new PropertyDefinitionDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setNodeTypeId(entity.getNodeType() != null ? entity.getNodeType().getRecCode() : null);
        dto.setNodeTypeName(entity.getNodeType() != null ? entity.getNodeType().getTypeName() : null);
        dto.setPropertyName(entity.getPropertyName());
        dto.setPropertyDisplayName(entity.getPropertyDisplayName());
        dto.setPropertyType(entity.getPropertyType());
        dto.setIsRequired(entity.getIsRequired());
        dto.setIsSearchable(entity.getIsSearchable());
        dto.setIsSystemProperty(entity.getIsSystemProperty());
        dto.setDefaultValue(entity.getDefaultValue());
        dto.setValidationRules(convertJsonToMap(entity.getValidationRules()));
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setPropertyGroup(entity.getPropertyGroup());
        dto.setHelpText(entity.getHelpText());
        dto.setPropertyUnit(entity.getPropertyUnit());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        return dto;
    }
    
    private void mapDtoToEntity(PropertyDefinitionDTO dto, PropertyDefinitions entity) {
        if (dto.getPropertyName() != null) entity.setPropertyName(dto.getPropertyName());
        if (dto.getPropertyDisplayName() != null) entity.setPropertyDisplayName(dto.getPropertyDisplayName());
        if (dto.getPropertyType() != null) entity.setPropertyType(dto.getPropertyType());
        if (dto.getIsRequired() != null) entity.setIsRequired(dto.getIsRequired());
        if (dto.getIsSearchable() != null) entity.setIsSearchable(dto.getIsSearchable());
        if (dto.getIsSystemProperty() != null) entity.setIsSystemProperty(dto.getIsSystemProperty());
        if (dto.getDefaultValue() != null) entity.setDefaultValue(dto.getDefaultValue());
        if (dto.getValidationRules() != null) entity.setValidationRules(convertMapToJson(dto.getValidationRules()));
        if (dto.getDisplayOrder() != null) entity.setDisplayOrder(dto.getDisplayOrder());
        if (dto.getPropertyGroup() != null) entity.setPropertyGroup(dto.getPropertyGroup());
        if (dto.getHelpText() != null) entity.setHelpText(dto.getHelpText());
        if (dto.getPropertyUnit() != null) entity.setPropertyUnit(dto.getPropertyUnit());
    }
    
    private NodePropertyDTO mapNodePropertyToDto(NodeProperties entity) {
        NodePropertyDTO dto = new NodePropertyDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setNodeId(entity.getNode().getRecCode());
        dto.setPropertyDefinitionId(entity.getPropertyDefinition().getRecCode());
        dto.setPropertyName(entity.getPropertyDefinition().getPropertyName());
        dto.setPropertyDisplayName(entity.getPropertyDefinition().getPropertyDisplayName());
        dto.setPropertyType(entity.getPropertyDefinition().getPropertyType());
        dto.setValue(entity.getValue());
        dto.setLastValidatedDate(entity.getLastValidatedDate());
        dto.setValidationStatus(entity.getValidationStatus());
        dto.setValidationErrors(convertJsonToList(entity.getValidationErrors()));
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        return dto;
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
    
    private String convertListToJson(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            logger.error("Error converting list to JSON", e);
            return null;
        }
    }
    
    private List<String> convertJsonToList(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to list", e);
            return new ArrayList<>();
        }
    }
}