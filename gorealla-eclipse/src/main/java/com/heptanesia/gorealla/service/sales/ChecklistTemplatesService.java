package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.ChecklistTemplatesDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ChecklistTemplatesService {
    
    // Basic CRUD operations
    ChecklistTemplatesDTO createChecklistTemplate(ChecklistTemplatesDTO checklistTemplatesDTO);
    ChecklistTemplatesDTO updateChecklistTemplate(String recCode, ChecklistTemplatesDTO checklistTemplatesDTO);
    ChecklistTemplatesDTO getChecklistTemplateById(String recCode);
    ChecklistTemplatesDTO getChecklistTemplateByName(String templateName);
    Page<ChecklistTemplatesDTO> getAllChecklistTemplates(Pageable pageable);
    List<ChecklistTemplatesDTO> getAllChecklistTemplates();
    void deleteChecklistTemplate(String recCode, String userId);
    
    // System vs User templates
    List<ChecklistTemplatesDTO> getSystemTemplates();
    List<ChecklistTemplatesDTO> getUserTemplates();
    Page<ChecklistTemplatesDTO> getTemplatesByType(Boolean isSystemTemplate, Pageable pageable);
    
    // Industry-based queries
    List<ChecklistTemplatesDTO> getTemplatesByIndustry(String industry);
    Page<ChecklistTemplatesDTO> getTemplatesByIndustry(String industry, Pageable pageable);
    List<String> getDistinctIndustries();
    
    // Event type queries
    List<ChecklistTemplatesDTO> getTemplatesByEventType(String eventTypeTarget);
    
    // Search queries
    Page<ChecklistTemplatesDTO> searchTemplates(String searchTerm, Pageable pageable);
    Page<ChecklistTemplatesDTO> searchTemplatesWithFilters(
            String searchTerm,
            String industry,
            String eventTypeTarget,
            Boolean isSystemTemplate,
            Pageable pageable
    );
    
    // Popular templates
    List<ChecklistTemplatesDTO> getMostUsedTemplates(Pageable pageable);
    List<ChecklistTemplatesDTO> getTemplatesByUsageRange(Integer minUsage, Integer maxUsage);
    
    // Template operations
    void incrementUsageCount(String recCode);
    void updateAverageCompletionTime(String recCode, Integer avgTime);
    
    // Validation
    boolean isTemplateNameExists(String templateName, String excludeId);
    
    // Statistics
    Object[] getTemplateSummary();
    List<Object[]> getCountByIndustry();
}
