package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.notification.NotificationSettingsDTO;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.NotificationSettingsService;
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
@RequestMapping("/api/v1/notifications/settings")
public class NotificationSettingsController {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationSettingsController.class);
    
    @Autowired
    private NotificationSettingsService notificationSettingsService;
    
    // ===== BASIC CRUD OPERATIONS =====
    
    /**
     * Create new notification settings
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createSettings(@Valid @RequestBody NotificationSettingsDTO settingsDTO) {
        logger.info("Creating notification settings for user: {} and type: {}", 
                   settingsDTO.getUserId(), settingsDTO.getNotificationType());
        
        try {
            NotificationSettingsDTO createdSettings = notificationSettingsService.createSettings(settingsDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification settings created successfully");
            response.put("data", createdSettings);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            logger.error("Error creating notification settings: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create notification settings: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Update existing notification settings
     */
    @PutMapping("/{settingsId}")
    public ResponseEntity<Map<String, Object>> updateSettings(@PathVariable String settingsId,
                                                             @Valid @RequestBody NotificationSettingsDTO settingsDTO) {
        logger.info("Updating notification settings: {}", settingsId);
        
        try {
            NotificationSettingsDTO updatedSettings = notificationSettingsService.updateSettings(settingsId, settingsDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification settings updated successfully");
            response.put("data", updatedSettings);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error updating notification settings {}: {}", settingsId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update notification settings: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Get notification settings by ID
     */
    @GetMapping("/{settingsId}")
    public ResponseEntity<Map<String, Object>> getSettingsById(@PathVariable String settingsId) {
        logger.info("Getting notification settings by ID: {}", settingsId);
        
        try {
            NotificationSettingsDTO settings = notificationSettingsService.getSettingsById(settingsId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", settings);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notification settings {}: {}", settingsId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Notification settings not found: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Delete notification settings
     */
    @DeleteMapping("/{settingsId}")
    public ResponseEntity<Map<String, Object>> deleteSettings(@PathVariable String settingsId) {
        logger.info("Deleting notification settings: {}", settingsId);
        
        try {
            notificationSettingsService.deleteSettings(settingsId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification settings deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error deleting notification settings {}: {}", settingsId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to delete notification settings: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ===== USER-SPECIFIC ENDPOINTS =====
    
    /**
     * Get current user's notification settings
     */
    @GetMapping("/my-settings")
    public ResponseEntity<Map<String, Object>> getMySettings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        String currentUserId = getCurrentUserId();
        logger.info("Getting notification settings for current user: {}", currentUserId);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("notificationType"));
            Page<NotificationSettingsDTO> settings = notificationSettingsService.getUserSettings(currentUserId, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", settings.getContent());
            response.put("totalPages", settings.getTotalPages());
            response.put("totalElements", settings.getTotalElements());
            response.put("currentPage", settings.getNumber());
            response.put("size", settings.getSize());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting settings for user {}: {}", currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notification settings: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get user settings by user ID (Admin only)
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserSettings(@PathVariable String userId) {
        logger.info("Getting notification settings for user: {}", userId);
        
        try {
            List<NotificationSettingsDTO> settings = notificationSettingsService.getUserSettings(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", settings);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting settings for user {}: {}", userId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get user settings: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get or create settings for current user and notification type
     */
    @GetMapping("/my-settings/{notificationType}")
    public ResponseEntity<Map<String, Object>> getOrCreateMySettings(@PathVariable String notificationType) {
        String currentUserId = getCurrentUserId();
        logger.info("Getting or creating settings for user: {} and type: {}", currentUserId, notificationType);
        
        try {
            NotificationSettingsDTO settings = notificationSettingsService
                    .getOrCreateUserSettings(currentUserId, notificationType);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", settings);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting/creating settings for user {} and type {}: {}", 
                        currentUserId, notificationType, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get or create settings: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Update current user's notification setting for specific type
     */
    @PutMapping("/my-settings/{notificationType}")
    public ResponseEntity<Map<String, Object>> updateMyNotificationSetting(@PathVariable String notificationType,
                                                                           @Valid @RequestBody NotificationSettingsDTO settingsDTO) {
        String currentUserId = getCurrentUserId();
        logger.info("Updating notification setting for user: {} and type: {}", currentUserId, notificationType);
        
        try {
            NotificationSettingsDTO updatedSettings = notificationSettingsService
                    .updateUserNotificationSetting(currentUserId, notificationType, settingsDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification setting updated successfully");
            response.put("data", updatedSettings);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error updating setting for user {} and type {}: {}", 
                        currentUserId, notificationType, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update notification setting: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ===== BULK OPERATIONS =====
    
    /**
     * Enable/disable all notifications for current user
     */
    @PutMapping("/my-settings/toggle-all")
    public ResponseEntity<Map<String, Object>> toggleAllMyNotifications(@RequestParam boolean enabled) {
        String currentUserId = getCurrentUserId();
        logger.info("Toggling all notifications for user: {} to enabled: {}", currentUserId, enabled);
        
        try {
            notificationSettingsService.updateAllUserNotifications(currentUserId, enabled);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "All notifications " + (enabled ? "enabled" : "disabled") + " successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error toggling all notifications for user {}: {}", currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to toggle all notifications: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Enable/disable email notifications for current user
     */
    @PutMapping("/my-settings/toggle-email")
    public ResponseEntity<Map<String, Object>> toggleMyEmailNotifications(@RequestParam boolean enabled) {
        String currentUserId = getCurrentUserId();
        logger.info("Toggling email notifications for user: {} to enabled: {}", currentUserId, enabled);
        
        try {
            notificationSettingsService.updateUserEmailNotifications(currentUserId, enabled);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Email notifications " + (enabled ? "enabled" : "disabled") + " successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error toggling email notifications for user {}: {}", currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to toggle email notifications: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Enable/disable SMS notifications for current user
     */
    @PutMapping("/my-settings/toggle-sms")
    public ResponseEntity<Map<String, Object>> toggleMySmsNotifications(@RequestParam boolean enabled) {
        String currentUserId = getCurrentUserId();
        logger.info("Toggling SMS notifications for user: {} to enabled: {}", currentUserId, enabled);
        
        try {
            notificationSettingsService.updateUserSmsNotifications(currentUserId, enabled);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "SMS notifications " + (enabled ? "enabled" : "disabled") + " successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error toggling SMS notifications for user {}: {}", currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to toggle SMS notifications: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Enable/disable push notifications for current user
     */
    @PutMapping("/my-settings/toggle-push")
    public ResponseEntity<Map<String, Object>> toggleMyPushNotifications(@RequestParam boolean enabled) {
        String currentUserId = getCurrentUserId();
        logger.info("Toggling push notifications for user: {} to enabled: {}", currentUserId, enabled);
        
        try {
            notificationSettingsService.updateUserPushNotifications(currentUserId, enabled);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Push notifications " + (enabled ? "enabled" : "disabled") + " successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error toggling push notifications for user {}: {}", currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to toggle push notifications: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Create default settings for current user
     */
    @PostMapping("/my-settings/create-defaults")
    public ResponseEntity<Map<String, Object>> createMyDefaultSettings() {
        String currentUserId = getCurrentUserId();
        logger.info("Creating default notification settings for user: {}", currentUserId);
        
        try {
            notificationSettingsService.createDefaultSettingsForUser(currentUserId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Default notification settings created successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error creating default settings for user {}: {}", currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create default settings: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // ===== ADMINISTRATIVE ENDPOINTS =====
    
    /**
     * Get all notification settings (Admin only)
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllSettings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Getting all notification settings - page: {}, size: {}", page, size);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("userId", "notificationType"));
            Page<NotificationSettingsDTO> settings = notificationSettingsService.getAllSettings(pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", settings.getContent());
            response.put("totalPages", settings.getTotalPages());
            response.put("totalElements", settings.getTotalElements());
            response.put("currentPage", settings.getNumber());
            response.put("size", settings.getSize());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting all notification settings: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notification settings: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get notification settings by type (Admin only)
     */
    @GetMapping("/type/{notificationType}")
    public ResponseEntity<Map<String, Object>> getSettingsByType(@PathVariable String notificationType,
                                                                @RequestParam(defaultValue = "0") int page,
                                                                @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Getting notification settings by type: {} - page: {}, size: {}", notificationType, page, size);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("userId"));
            Page<NotificationSettingsDTO> settings = notificationSettingsService.getSettingsByType(notificationType, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", settings.getContent());
            response.put("totalPages", settings.getTotalPages());
            response.put("totalElements", settings.getTotalElements());
            response.put("currentPage", settings.getNumber());
            response.put("size", settings.getSize());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting settings by type {}: {}", notificationType, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get settings by type: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get notification statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getNotificationStatistics() {
        logger.info("Getting notification statistics");
        
        try {
            Map<String, Object> statistics = notificationSettingsService.getNotificationStatistics();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", statistics);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notification statistics: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get statistics: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get available notification types
     */
    @GetMapping("/types")
    public ResponseEntity<Map<String, Object>> getAvailableNotificationTypes() {
        logger.info("Getting available notification types");
        
        try {
            List<String> types = notificationSettingsService.getAvailableNotificationTypes();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", types);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notification types: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notification types: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // ===== HELPER METHODS =====
    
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