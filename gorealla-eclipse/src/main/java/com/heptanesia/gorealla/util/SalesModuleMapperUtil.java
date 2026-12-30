package com.heptanesia.gorealla.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralized mapper utility for Sales/Exhibition module
 * Provides common conversion methods used across service implementations
 */
@Component
public class SalesModuleMapperUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(SalesModuleMapperUtil.class);
    
    private final ObjectMapper objectMapper;
    
    public SalesModuleMapperUtil(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    /**
     * Convert Map to JSON string
     * @param map Map to convert
     * @return JSON string or null if error/empty
     */
    public String convertMapToJson(Map<String, Object> map) {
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
    
    /**
     * Convert JSON string to Map
     * @param json JSON string to convert
     * @return Map or empty map if error/null
     */
    public Map<String, Object> convertJsonToMap(String json) {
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
    
    /**
     * Convert List to JSON string
     * @param list List to convert
     * @return JSON string or null if error/empty
     */
    public String convertListToJson(List<?> list) {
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
    
    /**
     * Convert JSON string to List
     * @param json JSON string to convert
     * @param typeReference Type reference for deserialization
     * @return List or empty list if error/null
     */
    public <T> List<T> convertJsonToList(String json, TypeReference<List<T>> typeReference) {
        if (json == null || json.isEmpty()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to list", e);
            return List.of();
        }
    }
    
    /**
     * Convert object to JSON string
     * @param object Object to convert
     * @return JSON string or null if error/null
     */
    public String convertObjectToJson(Object object) {
        if (object == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            logger.error("Error converting object to JSON", e);
            return null;
        }
    }
    
    /**
     * Convert JSON string to specified class
     * @param json JSON string to convert
     * @param clazz Target class
     * @return Deserialized object or null if error
     */
    public <T> T convertJsonToObject(String json, Class<T> clazz) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to object of type: " + clazz.getName(), e);
            return null;
        }
    }
    
    /**
     * Safely copy non-null values from source to target
     * Used in update operations to preserve existing values
     */
    public void copyNonNullProperties(Object source, Object target) {
        // Implementation would use reflection or manual mapping
        // This is a placeholder for the pattern
        logger.debug("Copying non-null properties from {} to {}", 
                    source.getClass().getSimpleName(), 
                    target.getClass().getSimpleName());
    }
}