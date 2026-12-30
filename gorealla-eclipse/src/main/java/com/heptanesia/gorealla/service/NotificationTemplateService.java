package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.notification.NotificationTemplateDTO;
import com.heptanesia.gorealla.model.NotificationEnums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface NotificationTemplateService {
    
    // CRUD Operations
    NotificationTemplateDTO createTemplate(NotificationTemplateDTO templateDTO);
    NotificationTemplateDTO updateTemplate(String templateId, NotificationTemplateDTO templateDTO);
    NotificationTemplateDTO getTemplateById(String templateId);
    void deleteTemplate(String templateId);
    
    // Template Retrieval Methods
    NotificationTemplateDTO getTemplateByNameAndChannel(String templateName, NotificationEnums.NotificationChannel channel);
    Page<NotificationTemplateDTO> getAllTemplates(Pageable pageable);
    List<NotificationTemplateDTO> getTemplatesByType(String templateType);
    List<NotificationTemplateDTO> getTemplatesByChannel(NotificationEnums.NotificationChannel channel);
    Page<NotificationTemplateDTO> getTemplatesByTypeAndChannel(String templateType, NotificationEnums.NotificationChannel channel, Pageable pageable);
    List<NotificationTemplateDTO> getActiveTemplates();
    List<NotificationTemplateDTO> getSystemTemplates();
    
    // Search and Filter Methods
    Page<NotificationTemplateDTO> searchTemplates(String searchTerm, Pageable pageable);
    List<NotificationTemplateDTO> getMostUsedTemplates(int limit);
    
    // Template Management
    void toggleTemplateStatus(String templateId, boolean isActive);
    NotificationTemplateDTO duplicateTemplate(String templateId, String newName, NotificationEnums.NotificationChannel newChannel);
    
    // Template Processing
    String processTemplate(String templateName, NotificationEnums.NotificationChannel channel, Map<String, Object> variables);
    
    // Template Validation and Analysis
    boolean validateTemplate(String templateContent);
    List<String> getTemplateVariables(String templateContent);
    
    // Statistics and Analytics
    Map<String, Object> getTemplateStatistics();
}