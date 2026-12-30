package com.heptanesia.gorealla.service.impl.sales;

import com.heptanesia.gorealla.dto.sales.ChecklistTemplatesDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.sales.ChecklistTemplates;
import com.heptanesia.gorealla.repository.ChecklistTemplatesRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.ChecklistTemplatesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChecklistTemplatesServiceImpl implements ChecklistTemplatesService {
    
    private static final Logger logger = LoggerFactory.getLogger(ChecklistTemplatesServiceImpl.class);
    
    @Autowired
    private ChecklistTemplatesRepository checklistTemplatesRepository;
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    // ===== BASIC CRUD OPERATIONS =====
    
    @Override
    public ChecklistTemplatesDTO createChecklistTemplate(ChecklistTemplatesDTO checklistTemplatesDTO) {
        logger.info("Creating new checklist template: {}", checklistTemplatesDTO.getTemplateName());
        
        validateChecklistTemplate(checklistTemplatesDTO, null);
        
        ChecklistTemplates template = new ChecklistTemplates();
        mapDtoToEntity(checklistTemplatesDTO, template);
        template.setInsertUser(getCurrentUserId());
        
        ChecklistTemplates savedTemplate = checklistTemplatesRepository.save(template);
        
        return mapEntityToDto(savedTemplate);
    }
    
    @Override
    public ChecklistTemplatesDTO updateChecklistTemplate(String recCode, ChecklistTemplatesDTO checklistTemplatesDTO) {
        logger.info("Updating checklist template: {}", recCode);
        
        ChecklistTemplates template = getChecklistTemplateEntityById(recCode);
        
        validateChecklistTemplate(checklistTemplatesDTO, recCode);
        
        mapDtoToEntity(checklistTemplatesDTO, template);
        template.setUpdateUser(getCurrentUserId());
        
        ChecklistTemplates updatedTemplate = checklistTemplatesRepository.save(template);
        
        return mapEntityToDto(updatedTemplate);
    }
    
    @Override
    public ChecklistTemplatesDTO getChecklistTemplateById(String recCode) {
        ChecklistTemplates template = getChecklistTemplateEntityById(recCode);
        return mapEntityToDto(template);
    }
    
    @Override
    public ChecklistTemplatesDTO getChecklistTemplateByName(String templateName) {
        ChecklistTemplates template = checklistTemplatesRepository.findByTemplateNameAndActiveFlag(templateName, true)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistTemplate with name", templateName));
        return mapEntityToDto(template);
    }
    
    @Override
    public Page<ChecklistTemplatesDTO> getAllChecklistTemplates(Pageable pageable) {
        return checklistTemplatesRepository.findByActiveFlag(true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<ChecklistTemplatesDTO> getAllChecklistTemplates() {
        return checklistTemplatesRepository.findByActiveFlag(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void deleteChecklistTemplate(String recCode, String userId) {
        logger.info("Deleting checklist template: {}", recCode);
        
        ChecklistTemplates template = getChecklistTemplateEntityById(recCode);
        template.setActiveFlag(false);
        template.setUpdateUser(userId);
        checklistTemplatesRepository.save(template);
    }
    
    // ===== SYSTEM VS USER TEMPLATES =====
    
    @Override
    public List<ChecklistTemplatesDTO> getSystemTemplates() {
        return checklistTemplatesRepository.findSystemTemplates(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ChecklistTemplatesDTO> getUserTemplates() {
        return checklistTemplatesRepository.findUserTemplates(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<ChecklistTemplatesDTO> getTemplatesByType(Boolean isSystemTemplate, Pageable pageable) {
        return checklistTemplatesRepository.findByIsSystemTemplateAndActiveFlag(isSystemTemplate, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    // ===== INDUSTRY-BASED QUERIES =====
    
    @Override
    public List<ChecklistTemplatesDTO> getTemplatesByIndustry(String industry) {
        return checklistTemplatesRepository.findByIndustryAndActiveFlag(industry, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<ChecklistTemplatesDTO> getTemplatesByIndustry(String industry, Pageable pageable) {
        return checklistTemplatesRepository.findByIndustryAndActiveFlag(industry, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<String> getDistinctIndustries() {
        return checklistTemplatesRepository.findDistinctIndustries(true);
    }
    
    // ===== EVENT TYPE QUERIES =====
    
    @Override
    public List<ChecklistTemplatesDTO> getTemplatesByEventType(String eventTypeTarget) {
        return checklistTemplatesRepository.findByEventTypeTargetAndActiveFlag(eventTypeTarget, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // ===== SEARCH QUERIES =====
    
    @Override
    public Page<ChecklistTemplatesDTO> searchTemplates(String searchTerm, Pageable pageable) {
        return checklistTemplatesRepository.searchTemplates(searchTerm, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<ChecklistTemplatesDTO> searchTemplatesWithFilters(
            String searchTerm,
            String industry,
            String eventTypeTarget,
            Boolean isSystemTemplate,
            Pageable pageable) {
        return checklistTemplatesRepository.searchWithFilters(
                searchTerm, industry, eventTypeTarget, isSystemTemplate, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    // ===== POPULAR TEMPLATES =====
    
    @Override
    public List<ChecklistTemplatesDTO> getMostUsedTemplates(Pageable pageable) {
        return checklistTemplatesRepository.findMostUsed(true, pageable)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ChecklistTemplatesDTO> getTemplatesByUsageRange(Integer minUsage, Integer maxUsage) {
        return checklistTemplatesRepository.findByUsageRange(minUsage, maxUsage, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // ===== TEMPLATE OPERATIONS =====
    
    @Override
    public void incrementUsageCount(String recCode) {
        checklistTemplatesRepository.incrementUsageCount(recCode);
    }
    
    @Override
    public void updateAverageCompletionTime(String recCode, Integer avgTime) {
        checklistTemplatesRepository.updateAverageCompletionTime(recCode, avgTime);
    }
    
    // ===== VALIDATION =====
    
    @Override
    public boolean isTemplateNameExists(String templateName, String excludeId) {
        return checklistTemplatesRepository.existsByTemplateName(templateName, excludeId != null ? excludeId : "");
    }
    
    // ===== STATISTICS =====
    
    @Override
    public Object[] getTemplateSummary() {
        return checklistTemplatesRepository.getTemplateSummary(true);
    }
    
    @Override
    public List<Object[]> getCountByIndustry() {
        return checklistTemplatesRepository.countByIndustry(true);
    }
    
    // ===== HELPER METHODS =====
    
    private ChecklistTemplates getChecklistTemplateEntityById(String recCode) {
        return checklistTemplatesRepository.findByRecCodeAndActiveFlag(recCode, true)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistTemplate", recCode));
    }
    
    private void validateChecklistTemplate(ChecklistTemplatesDTO dto, String excludeId) {
        if (dto.getTemplateName() != null) {
            boolean exists = checklistTemplatesRepository.existsByTemplateName(
                    dto.getTemplateName(), 
                    excludeId != null ? excludeId : ""
            );
            
            if (exists) {
                throw new DuplicateResourceException("ChecklistTemplate", "templateName", dto.getTemplateName());
            }
        }
    }
    
    private ChecklistTemplatesDTO mapEntityToDto(ChecklistTemplates entity) {
        ChecklistTemplatesDTO dto = new ChecklistTemplatesDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setTemplateName(entity.getTemplateName());
        dto.setTemplateDescription(entity.getTemplateDescription());
        dto.setIndustry(entity.getIndustry());
        dto.setEventTypeTarget(entity.getEventTypeTarget());
        dto.setIsSystemTemplate(entity.getIsSystemTemplate());
        dto.setUsageCount(entity.getUsageCount());
        dto.setAverageCompletionTime(entity.getAverageCompletionTime());
        dto.setTemplateVersion(entity.getTemplateVersion());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private void mapDtoToEntity(ChecklistTemplatesDTO dto, ChecklistTemplates entity) {
        if (dto.getTemplateName() != null) entity.setTemplateName(dto.getTemplateName());
        if (dto.getTemplateDescription() != null) entity.setTemplateDescription(dto.getTemplateDescription());
        if (dto.getIndustry() != null) entity.setIndustry(dto.getIndustry());
        if (dto.getEventTypeTarget() != null) entity.setEventTypeTarget(dto.getEventTypeTarget());
        if (dto.getIsSystemTemplate() != null) entity.setIsSystemTemplate(dto.getIsSystemTemplate());
        if (dto.getUsageCount() != null) entity.setUsageCount(dto.getUsageCount());
        if (dto.getAverageCompletionTime() != null) entity.setAverageCompletionTime(dto.getAverageCompletionTime());
        if (dto.getTemplateVersion() != null) entity.setTemplateVersion(dto.getTemplateVersion());
    }
}