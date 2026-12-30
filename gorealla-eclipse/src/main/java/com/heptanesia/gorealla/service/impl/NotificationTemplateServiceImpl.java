package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.notification.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.NotificationTemplatesRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.NotificationTemplateService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationTemplateServiceImpl implements NotificationTemplateService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationTemplateServiceImpl.class);
    
    @Autowired
    private NotificationTemplatesRepository templatesRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // Pattern to find template variables like {{variableName}}
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");
    
    @Override
    public NotificationTemplateDTO createTemplate(NotificationTemplateDTO templateDTO) {
        logger.info("Creating notification template: {}", templateDTO.getTemplateName());
        
        // Check if template name and channel combination already exists
        if (templatesRepository.existsByTemplateNameAndNotificationChannelAndActiveFlag(
                templateDTO.getTemplateName(), templateDTO.getNotificationChannel(), true)) {
            throw new BusinessException("Template with name '" + templateDTO.getTemplateName() + 
                    "' and channel '" + templateDTO.getNotificationChannel() + "' already exists");
        }
        
        // Validate template syntax
        if (!validateTemplate(templateDTO.getContentTemplate())) {
            throw new ValidationException("Invalid template syntax");
        }
        
        NotificationTemplates template = new NotificationTemplates();
        template.setRecCode(UUID.randomUUID().toString());
        template.setTemplateName(templateDTO.getTemplateName());
        template.setTemplateType(templateDTO.getTemplateType());
        template.setNotificationChannel(templateDTO.getNotificationChannel());
        template.setSubjectTemplate(templateDTO.getSubjectTemplate());
        template.setContentTemplate(templateDTO.getContentTemplate());
        template.setIsHTML(templateDTO.getIsHTML() != null ? templateDTO.getIsHTML() : false);
        template.setIsSystemTemplate(templateDTO.getIsSystemTemplate() != null ? templateDTO.getIsSystemTemplate() : false);
        template.setIsActive(templateDTO.getIsActive() != null ? templateDTO.getIsActive() : true);
        template.setUsageCount(0);
        
        // Handle supported variables (convert List to JSON string)
        if (templateDTO.getSupportedVariables() != null && !templateDTO.getSupportedVariables().isEmpty()) {
            try {
                template.setSupportedVariables(objectMapper.writeValueAsString(templateDTO.getSupportedVariables()));
            } catch (JsonProcessingException e) {
                logger.warn("Failed to serialize supported variables: {}", e.getMessage());
                template.setSupportedVariables(null);
            }
        }
        
        // Handle style configuration (convert Map to JSON string)
        if (templateDTO.getStyleConfiguration() != null && !templateDTO.getStyleConfiguration().isEmpty()) {
            try {
                template.setStyleConfiguration(objectMapper.writeValueAsString(templateDTO.getStyleConfiguration()));
            } catch (JsonProcessingException e) {
                logger.warn("Failed to serialize style configuration: {}", e.getMessage());
                template.setStyleConfiguration(null);
            }
        }
        
        template.setActiveFlag(true);
        
        // Set audit fields
        String currentUser = getCurrentUser();
        LocalDateTime now = LocalDateTime.now();
        template.setInsertUser(currentUser);
        template.setInsertDate(now);
        
        template = templatesRepository.save(template);
        
        logger.info("Notification template created successfully: {}", template.getRecCode());
        return convertToDTO(template);
    }
    
    @Override
    public NotificationTemplateDTO updateTemplate(String templateId, NotificationTemplateDTO templateDTO) {
        logger.info("Updating template: {}", templateId);
        
        NotificationTemplates template = getTemplateEntityById(templateId);
        
        // Check if template name and channel combination is being changed and if new combination already exists
        if (templateDTO.getTemplateName() != null && templateDTO.getNotificationChannel() != null &&
            (!template.getTemplateName().equals(templateDTO.getTemplateName()) ||
             !template.getNotificationChannel().equals(templateDTO.getNotificationChannel()))) {
            
            if (templatesRepository.existsByTemplateNameAndNotificationChannelAndActiveFlag(
                    templateDTO.getTemplateName(), templateDTO.getNotificationChannel(), true)) {
                throw new BusinessException("Template with name '" + templateDTO.getTemplateName() + 
                        "' and channel '" + templateDTO.getNotificationChannel() + "' already exists");
            }
        }
        
        // Validate template syntax if content is being changed
        if (templateDTO.getContentTemplate() != null && 
            !templateDTO.getContentTemplate().equals(template.getContentTemplate())) {
            if (!validateTemplate(templateDTO.getContentTemplate())) {
                throw new ValidationException("Invalid template syntax");
            }
        }
        
        // Update fields
        if (templateDTO.getTemplateName() != null) {
            template.setTemplateName(templateDTO.getTemplateName());
        }
        if (templateDTO.getTemplateType() != null) {
            template.setTemplateType(templateDTO.getTemplateType());
        }
        if (templateDTO.getNotificationChannel() != null) {
            template.setNotificationChannel(templateDTO.getNotificationChannel());
        }
        if (templateDTO.getSubjectTemplate() != null) {
            template.setSubjectTemplate(templateDTO.getSubjectTemplate());
        }
        if (templateDTO.getContentTemplate() != null) {
            template.setContentTemplate(templateDTO.getContentTemplate());
        }
        if (templateDTO.getIsHTML() != null) {
            template.setIsHTML(templateDTO.getIsHTML());
        }
        if (templateDTO.getIsSystemTemplate() != null) {
            template.setIsSystemTemplate(templateDTO.getIsSystemTemplate());
        }
        if (templateDTO.getIsActive() != null) {
            template.setIsActive(templateDTO.getIsActive());
        }
        
        // Handle supported variables update
        if (templateDTO.getSupportedVariables() != null) {
            try {
                template.setSupportedVariables(objectMapper.writeValueAsString(templateDTO.getSupportedVariables()));
            } catch (JsonProcessingException e) {
                logger.warn("Failed to serialize supported variables: {}", e.getMessage());
            }
        }
        
        // Handle style configuration update
        if (templateDTO.getStyleConfiguration() != null) {
            try {
                template.setStyleConfiguration(objectMapper.writeValueAsString(templateDTO.getStyleConfiguration()));
            } catch (JsonProcessingException e) {
                logger.warn("Failed to serialize style configuration: {}", e.getMessage());
            }
        }
        
        // Set update audit fields
        template.setUpdateUser(getCurrentUser());
        template.setUpdateDate(LocalDateTime.now());
        
        template = templatesRepository.save(template);
        
        logger.info("Template updated successfully: {}", templateId);
        return convertToDTO(template);
    }
    
    @Override
    @Transactional(readOnly = true)
    public NotificationTemplateDTO getTemplateById(String templateId) {
        NotificationTemplates template = getTemplateEntityById(templateId);
        return convertToDTO(template);
    }
    
    @Override
    @Transactional(readOnly = true)
    public NotificationTemplateDTO getTemplateByNameAndChannel(String templateName, 
                                                              NotificationEnums.NotificationChannel channel) {
        NotificationTemplates template = templatesRepository
                .findByTemplateNameAndNotificationChannelAndActiveFlag(templateName, channel, true)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with name: " + templateName + 
                           " and channel: " + channel, ""));
        
        return convertToDTO(template);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationTemplateDTO> getAllTemplates(Pageable pageable) {
        Page<NotificationTemplates> templates = templatesRepository
                .findByActiveFlagOrderByTemplateName(true, pageable);
        
        return templates.map(this::convertToDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationTemplateDTO> getTemplatesByType(String templateType) {
        List<NotificationTemplates> templates = templatesRepository
                .findByTemplateTypeAndActiveFlagOrderByTemplateName(templateType, true);
        
        return templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationTemplateDTO> getTemplatesByChannel(NotificationEnums.NotificationChannel channel) {
        List<NotificationTemplates> templates = templatesRepository
                .findByNotificationChannelAndActiveFlagOrderByTemplateName(channel, true);
        
        return templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationTemplateDTO> getTemplatesByTypeAndChannel(String templateType, 
                                                                     NotificationEnums.NotificationChannel channel,
                                                                     Pageable pageable) {
        Page<NotificationTemplates> templates = templatesRepository
                .findByTemplateTypeAndNotificationChannelAndActiveFlagOrderByTemplateName(
                        templateType, channel, true, pageable);
        
        return templates.map(this::convertToDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationTemplateDTO> getActiveTemplates() {
        List<NotificationTemplates> templates = templatesRepository
                .findByIsActiveAndActiveFlagOrderByTemplateName(true, true);
        
        return templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationTemplateDTO> getSystemTemplates() {
        List<NotificationTemplates> templates = templatesRepository
                .findByIsSystemTemplateAndActiveFlagOrderByTemplateName(true, true);
        
        return templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationTemplateDTO> searchTemplates(String searchTerm, Pageable pageable) {
        Page<NotificationTemplates> templates = templatesRepository
                .searchByNameOrType(searchTerm, true, pageable);
        
        return templates.map(this::convertToDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationTemplateDTO> getMostUsedTemplates(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<NotificationTemplates> templates = templatesRepository.findMostUsedTemplates(pageable);
        
        return templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public void deleteTemplate(String templateId) {
        logger.info("Deleting template: {}", templateId);
        
        NotificationTemplates template = getTemplateEntityById(templateId);
        
        // Soft delete
        template.setActiveFlag(false);
        template.setUpdateDate(LocalDateTime.now());
        template.setUpdateUser(getCurrentUser());
        
        templatesRepository.save(template);
        
        logger.info("Template deleted successfully: {}", templateId);
    }
    
    @Override
    public void toggleTemplateStatus(String templateId, boolean isActive) {
        logger.info("Toggling template {} status to {}", templateId, isActive);
        
        NotificationTemplates template = getTemplateEntityById(templateId);
        template.setIsActive(isActive);
        template.setUpdateDate(LocalDateTime.now());
        template.setUpdateUser(getCurrentUser());
        
        templatesRepository.save(template);
        
        logger.info("Template status updated successfully: {}", templateId);
    }
    
    @Override
    public String processTemplate(String templateName, NotificationEnums.NotificationChannel channel, 
                                 Map<String, Object> variables) {
        logger.info("Processing template: {} for channel: {}", templateName, channel);
        
        NotificationTemplates template = templatesRepository
                .findByTemplateNameAndNotificationChannelAndActiveFlag(templateName, channel, true)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with name: " + templateName + 
                           " and channel: " + channel, ""));
        
        if (!template.getIsActive()) {
            throw new BusinessException("Template is not active: " + templateName);
        }
        
        // Increment usage count
        templatesRepository.incrementUsageCount(template.getRecCode(), getCurrentUser());
        
        return processTemplateContent(template.getContentTemplate(), variables);
    }
    
    @Override
    public boolean validateTemplate(String templateContent) {
        if (templateContent == null || templateContent.trim().isEmpty()) {
            return false;
        }
        
        try {
            // Basic validation: check for balanced braces
            int openBraces = 0;
            int closeBraces = 0;
            
            for (int i = 0; i < templateContent.length() - 1; i++) {
                if (templateContent.charAt(i) == '{' && templateContent.charAt(i + 1) == '{') {
                    openBraces++;
                    i++; // Skip next character
                } else if (templateContent.charAt(i) == '}' && templateContent.charAt(i + 1) == '}') {
                    closeBraces++;
                    i++; // Skip next character
                }
            }
            
            if (openBraces != closeBraces) {
                logger.warn("Template validation failed: unbalanced braces");
                return false;
            }
            
            // Check for valid variable names
            List<String> variables = getTemplateVariables(templateContent);
            for (String variable : variables) {
                if (!isValidVariableName(variable)) {
                    logger.warn("Template validation failed: invalid variable name '{}'", variable);
                    return false;
                }
            }
            
            return true;
            
        } catch (Exception e) {
            logger.error("Template validation error: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public List<String> getTemplateVariables(String templateContent) {
        List<String> variables = new ArrayList<>();
        
        if (templateContent == null) {
            return variables;
        }
        
        Matcher matcher = VARIABLE_PATTERN.matcher(templateContent);
        while (matcher.find()) {
            String variable = matcher.group(1).trim();
            if (!variables.contains(variable)) {
                variables.add(variable);
            }
        }
        
        return variables;
    }
    
    @Override
    public NotificationTemplateDTO duplicateTemplate(String templateId, String newName, 
                                                    NotificationEnums.NotificationChannel newChannel) {
        logger.info("Duplicating template: {}", templateId);
        
        NotificationTemplates originalTemplate = getTemplateEntityById(templateId);
        
        // Check if new template name and channel combination already exists
        if (templatesRepository.existsByTemplateNameAndNotificationChannelAndActiveFlag(newName, newChannel, true)) {
            throw new BusinessException("Template with name '" + newName + "' and channel '" + newChannel + "' already exists");
        }
        
        NotificationTemplates newTemplate = new NotificationTemplates();
        newTemplate.setRecCode(UUID.randomUUID().toString());
        newTemplate.setTemplateName(newName);
        newTemplate.setTemplateType(originalTemplate.getTemplateType());
        newTemplate.setNotificationChannel(newChannel);
        newTemplate.setSubjectTemplate(originalTemplate.getSubjectTemplate());
        newTemplate.setContentTemplate(originalTemplate.getContentTemplate());
        newTemplate.setSupportedVariables(originalTemplate.getSupportedVariables());
        newTemplate.setIsHTML(originalTemplate.getIsHTML());
        newTemplate.setStyleConfiguration(originalTemplate.getStyleConfiguration());
        newTemplate.setIsSystemTemplate(false); // Duplicated templates are not system templates
        newTemplate.setIsActive(true);
        newTemplate.setUsageCount(0);
        newTemplate.setActiveFlag(true);
        
        // Set audit fields
        String currentUser = getCurrentUser();
        LocalDateTime now = LocalDateTime.now();
        newTemplate.setInsertUser(currentUser);
        newTemplate.setInsertDate(now);
        
        newTemplate = templatesRepository.save(newTemplate);
        
        logger.info("Template duplicated successfully: {}", newTemplate.getRecCode());
        return convertToDTO(newTemplate);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTemplateStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // Total templates count
        long totalTemplates = templatesRepository.countByActiveFlag(true);
        statistics.put("totalTemplates", totalTemplates);
        
        // Active templates count
        long activeTemplates = templatesRepository.countByIsActiveAndActiveFlag(true, true);
        statistics.put("activeTemplates", activeTemplates);
        
        // System templates count
        long systemTemplates = templatesRepository.countByIsSystemTemplateAndActiveFlag(true, true);
        statistics.put("systemTemplates", systemTemplates);
        
        // Templates by type
        List<Object[]> templatesByType = templatesRepository.countTemplatesByType();
        Map<String, Long> typeDistribution = templatesByType.stream()
                .collect(Collectors.toMap(
                    arr -> (String) arr[0],
                    arr -> (Long) arr[1]
                ));
        statistics.put("templatesByType", typeDistribution);
        
        // Templates by channel
        List<Object[]> templatesByChannel = templatesRepository.countTemplatesByChannel();
        Map<String, Long> channelDistribution = templatesByChannel.stream()
                .collect(Collectors.toMap(
                    arr -> arr[0].toString(),
                    arr -> (Long) arr[1]
                ));
        statistics.put("templatesByChannel", channelDistribution);
        
        return statistics;
    }
    
    // Helper methods
    
    private String processTemplateContent(String templateContent, Map<String, Object> variables) {
        if (templateContent == null) {
            return "";
        }
        
        if (variables == null) {
            variables = new HashMap<>();
        }
        
        String processed = templateContent;
        
        // Replace all variables in the template
        Matcher matcher = VARIABLE_PATTERN.matcher(templateContent);
        while (matcher.find()) {
            String variableName = matcher.group(1).trim();
            String placeholder = matcher.group(0); // Full match including {{}}
            
            Object value = variables.get(variableName);
            String replacement = value != null ? value.toString() : "";
            
            processed = processed.replace(placeholder, replacement);
        }
        
        return processed;
    }
    
    private boolean isValidVariableName(String variableName) {
        if (variableName == null || variableName.trim().isEmpty()) {
            return false;
        }
        
        // Variable name should contain only letters, numbers, and underscores
        // and should start with a letter or underscore
        return variableName.matches("^[a-zA-Z_][a-zA-Z0-9_]*$");
    }
    
    private NotificationTemplates getTemplateEntityById(String templateId) {
        return templatesRepository.findByRecCodeAndActiveFlag(templateId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with ID: " + templateId, ""));
    }
    
    private NotificationTemplateDTO convertToDTO(NotificationTemplates template) {
        NotificationTemplateDTO dto = new NotificationTemplateDTO();
        dto.setRecCode(template.getRecCode());
        dto.setTemplateName(template.getTemplateName());
        dto.setTemplateType(template.getTemplateType());
        dto.setNotificationChannel(template.getNotificationChannel());
        dto.setSubjectTemplate(template.getSubjectTemplate());
        dto.setContentTemplate(template.getContentTemplate());
        dto.setIsHTML(template.getIsHTML());
        dto.setIsSystemTemplate(template.getIsSystemTemplate());
        dto.setIsActive(template.getIsActive());
        dto.setUsageCount(template.getUsageCount());
        
        // Convert JSON strings back to objects
        if (template.getSupportedVariables() != null && !template.getSupportedVariables().trim().isEmpty()) {
            try {
                List<String> variables = objectMapper.readValue(template.getSupportedVariables(), 
                        new TypeReference<List<String>>() {});
                dto.setSupportedVariables(variables);
            } catch (JsonProcessingException e) {
                logger.warn("Failed to deserialize supported variables: {}", e.getMessage());
            }
        }
        
        if (template.getStyleConfiguration() != null && !template.getStyleConfiguration().trim().isEmpty()) {
            try {
                Map<String, Object> styleConfig = objectMapper.readValue(template.getStyleConfiguration(), 
                        new TypeReference<Map<String, Object>>() {});
                dto.setStyleConfiguration(styleConfig);
            } catch (JsonProcessingException e) {
                logger.warn("Failed to deserialize style configuration: {}", e.getMessage());
            }
        }
        
        // Set base fields
        dto.setInsertDate(template.getInsertDate());
        dto.setInsertUser(template.getInsertUser());
        dto.setUpdateDate(template.getUpdateDate());
        dto.setUpdateUser(template.getUpdateUser());
        
        return dto;
    }
    
    private String getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
            	CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
                // HITS 20250827
                // return authentication.getName();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
}