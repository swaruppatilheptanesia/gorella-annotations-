package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.notification.NotificationTemplateDTO;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.NotificationTemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications/templates")
public class NotificationTemplatesController {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationTemplatesController.class);
    
    @Autowired
    private NotificationTemplateService notificationTemplateService;
    
    // ===== BASIC CRUD OPERATIONS =====
    
    /**
     * Create new notification template
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createTemplate(@Valid @RequestBody NotificationTemplateDTO templateDTO) {
        logger.info("Creating notification template: {}", templateDTO.getTemplateName());
        
        try {
            NotificationTemplateDTO createdTemplate = notificationTemplateService.createTemplate(templateDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification template created successfully");
            response.put("data", createdTemplate);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            logger.error("Error creating notification template: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create notification template: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Update existing notification template
     */
    @PutMapping("/{templateId}")
    public ResponseEntity<Map<String, Object>> updateTemplate(@PathVariable String templateId,
                                                             @Valid @RequestBody NotificationTemplateDTO templateDTO) {
        logger.info("Updating notification template: {}", templateId);
        
        try {
            NotificationTemplateDTO updatedTemplate = notificationTemplateService.updateTemplate(templateId, templateDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification template updated successfully");
            response.put("data", updatedTemplate);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error updating notification template {}: {}", templateId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update notification template: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Get notification template by ID
     */
    @GetMapping("/{templateId}")
    public ResponseEntity<Map<String, Object>> getTemplateById(@PathVariable String templateId) {
        logger.info("Getting notification template by ID: {}", templateId);
        
        try {
            NotificationTemplateDTO template = notificationTemplateService.getTemplateById(templateId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", template);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notification template {}: {}", templateId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Notification template not found: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Delete notification template
     */
    @DeleteMapping("/{templateId}")
    public ResponseEntity<Map<String, Object>> deleteTemplate(@PathVariable String templateId) {
        logger.info("Deleting notification template: {}", templateId);
        
        try {
            notificationTemplateService.deleteTemplate(templateId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification template deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error deleting notification template {}: {}", templateId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to delete notification template: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ===== TEMPLATE QUERIES =====
    
    /**
     * Get all notification templates with pagination
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllTemplates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "templateName") String sortBy) {
        
        logger.info("Getting all notification templates - page: {}, size: {}, sortBy: {}", page, size, sortBy);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
            Page<NotificationTemplateDTO> templates = notificationTemplateService.getAllTemplates(pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templates.getContent());
            response.put("totalPages", templates.getTotalPages());
            response.put("totalElements", templates.getTotalElements());
            response.put("currentPage", templates.getNumber());
            response.put("size", templates.getSize());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting all notification templates: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notification templates: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get template by name and channel
     */
    @GetMapping("/by-name-channel")
    public ResponseEntity<Map<String, Object>> getTemplateByNameAndChannel(
            @RequestParam String templateName,
            @RequestParam NotificationEnums.NotificationChannel channel) {
        
        logger.info("Getting template by name: {} and channel: {}", templateName, channel);
        
        try {
            NotificationTemplateDTO template = notificationTemplateService.getTemplateByNameAndChannel(templateName, channel);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", template);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting template by name {} and channel {}: {}", templateName, channel, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Template not found: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Get templates by type
     */
    @GetMapping("/type/{templateType}")
    public ResponseEntity<Map<String, Object>> getTemplatesByType(@PathVariable String templateType) {
        logger.info("Getting templates by type: {}", templateType);
        
        try {
            List<NotificationTemplateDTO> templates = notificationTemplateService.getTemplatesByType(templateType);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templates);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting templates by type {}: {}", templateType, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get templates by type: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get templates by channel
     */
    @GetMapping("/channel/{channel}")
    public ResponseEntity<Map<String, Object>> getTemplatesByChannel(@PathVariable NotificationEnums.NotificationChannel channel) {
        logger.info("Getting templates by channel: {}", channel);
        
        try {
            List<NotificationTemplateDTO> templates = notificationTemplateService.getTemplatesByChannel(channel);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templates);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting templates by channel {}: {}", channel, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get templates by channel: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get templates by type and channel with pagination
     */
    @GetMapping("/type/{templateType}/channel/{channel}")
    public ResponseEntity<Map<String, Object>> getTemplatesByTypeAndChannel(
            @PathVariable String templateType,
            @PathVariable NotificationEnums.NotificationChannel channel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Getting templates by type: {} and channel: {} - page: {}, size: {}", 
                   templateType, channel, page, size);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("templateName"));
            Page<NotificationTemplateDTO> templates = notificationTemplateService
                    .getTemplatesByTypeAndChannel(templateType, channel, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templates.getContent());
            response.put("totalPages", templates.getTotalPages());
            response.put("totalElements", templates.getTotalElements());
            response.put("currentPage", templates.getNumber());
            response.put("size", templates.getSize());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting templates by type {} and channel {}: {}", 
                        templateType, channel, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get templates: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get active templates only
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getActiveTemplates() {
        logger.info("Getting active templates");
        
        try {
            List<NotificationTemplateDTO> templates = notificationTemplateService.getActiveTemplates();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templates);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting active templates: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get active templates: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get system templates only
     */
    @GetMapping("/system")
    public ResponseEntity<Map<String, Object>> getSystemTemplates() {
        logger.info("Getting system templates");
        
        try {
            List<NotificationTemplateDTO> templates = notificationTemplateService.getSystemTemplates();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templates);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting system templates: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get system templates: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Search templates by name or type
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchTemplates(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Searching templates with term: {} - page: {}, size: {}", searchTerm, page, size);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("templateName"));
            Page<NotificationTemplateDTO> templates = notificationTemplateService.searchTemplates(searchTerm, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templates.getContent());
            response.put("totalPages", templates.getTotalPages());
            response.put("totalElements", templates.getTotalElements());
            response.put("currentPage", templates.getNumber());
            response.put("size", templates.getSize());
            response.put("searchTerm", searchTerm);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error searching templates with term {}: {}", searchTerm, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to search templates: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get most used templates
     */
    @GetMapping("/most-used")
    public ResponseEntity<Map<String, Object>> getMostUsedTemplates(
            @RequestParam(defaultValue = "10") int limit) {
        
        logger.info("Getting most used templates with limit: {}", limit);
        
        try {
            List<NotificationTemplateDTO> templates = notificationTemplateService.getMostUsedTemplates(limit);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templates);
            response.put("limit", limit);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting most used templates: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get most used templates: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // ===== TEMPLATE MANAGEMENT =====
    
    /**
     * Toggle template status (active/inactive)
     */
    @PutMapping("/{templateId}/toggle-status")
    public ResponseEntity<Map<String, Object>> toggleTemplateStatus(@PathVariable String templateId,
                                                                   @RequestParam boolean isActive) {
        logger.info("Toggling template {} status to: {}", templateId, isActive);
        
        try {
            notificationTemplateService.toggleTemplateStatus(templateId, isActive);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Template status updated to " + (isActive ? "active" : "inactive"));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error toggling template {} status: {}", templateId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to toggle template status: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Process template with variables (preview/test)
     */
    @PostMapping("/{templateName}/channel/{channel}/process")
    public ResponseEntity<Map<String, Object>> processTemplate(
            @PathVariable String templateName,
            @PathVariable NotificationEnums.NotificationChannel channel,
            @RequestBody Map<String, Object> variables) {
        
        logger.info("Processing template: {} for channel: {} with variables", templateName, channel);
        
        try {
            String processedContent = notificationTemplateService.processTemplate(templateName, channel, variables);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", processedContent);
            response.put("templateName", templateName);
            response.put("channel", channel);
            response.put("variables", variables);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error processing template {} for channel {}: {}", templateName, channel, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to process template: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Validate template syntax
     */
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateTemplate(@RequestBody NotificationTemplateDTO templateDTO) {
        logger.info("Validating template: {}", templateDTO.getTemplateName());
        
        try {
            boolean isValid = notificationTemplateService.validateTemplate(templateDTO.getContentTemplate());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("valid", isValid);
            response.put("message", isValid ? "Template syntax is valid" : "Template syntax is invalid");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error validating template: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("valid", false);
            response.put("message", "Template validation failed: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Extract variables from template content
     */
    @PostMapping("/extract-variables")
    public ResponseEntity<Map<String, Object>> extractVariablesFromTemplate(@RequestBody Map<String, String> request) {
        String templateContent = request.get("templateContent");
        logger.info("Extracting variables from template content");
        
        try {
            List<String> variables = notificationTemplateService.getTemplateVariables(templateContent);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("variables", variables);
            response.put("count", variables.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error extracting variables from template: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to extract variables: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ===== STATISTICS AND UTILITIES =====
    
    /**
     * Get template statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getTemplateStatistics() {
        logger.info("Getting template statistics");
        
        try {
            // This would be implemented if you have a statistics method in the service
            // For now, return basic counts
            Map<String, Object> statistics = new HashMap<>();
            // You can add more statistics as needed
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", statistics);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting template statistics: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get template statistics: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get available template types
     */
    @GetMapping("/types")
    public ResponseEntity<Map<String, Object>> getAvailableTemplateTypes() {
        logger.info("Getting available template types");
        
        try {
            // Return TemplateType enum values
            String[] templateTypes = {
                "NODE_PROGRESS", "NODE_STATUS_CHANGE", "NODE_CREATION", "NODE_COMPLETION",
                "TASK_ASSIGNMENT", "TASK_STATUS_CHANGE", "TASK_COMPLETION", "TASK_OVERDUE",
                "ASSIGNMENT_CREATED", "ASSIGNMENT_CHANGED", "ASSIGNMENT_ENDED",
                "NOTE_CREATED", "NOTE_IMPORTANT", "NOTE_MENTION",
                "MEDIA_UPLOADED", "MEDIA_UPDATED",
                "CHAT_MESSAGE", "CHAT_MENTION",
                "SYSTEM_ALERT", "SYSTEM_MAINTENANCE", "WELCOME_MESSAGE",
                "CUSTOM"
            };
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templateTypes);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting template types: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get template types: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get available notification channels
     */
    @GetMapping("/channels")
    public ResponseEntity<Map<String, Object>> getAvailableChannels() {
        logger.info("Getting available notification channels");
        
        try {
            NotificationEnums.NotificationChannel[] channels = NotificationEnums.NotificationChannel.values();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", channels);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notification channels: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notification channels: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // ===== HELPER METHODS =====
    
    @SuppressWarnings("unused")
	private String getCurrentUserId() {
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