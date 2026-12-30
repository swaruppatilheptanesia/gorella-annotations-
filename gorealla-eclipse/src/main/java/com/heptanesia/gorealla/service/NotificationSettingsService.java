package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.notification.NotificationSettingsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface NotificationSettingsService {
    
    // ===== BASIC CRUD OPERATIONS =====
    
    /**
     * Create notification settings for a user
     */
    NotificationSettingsDTO createSettings(NotificationSettingsDTO settingsDTO);
    
    /**
     * Update existing notification settings
     */
    NotificationSettingsDTO updateSettings(String settingsId, NotificationSettingsDTO settingsDTO);
    
    /**
     * Get notification settings by ID
     */
    NotificationSettingsDTO getSettingsById(String settingsId);
    
    /**
     * Delete notification settings (soft delete)
     */
    void deleteSettings(String settingsId);
    
    // ===== USER-SPECIFIC OPERATIONS =====
    
    /**
     * Get all notification settings for a user
     */
    List<NotificationSettingsDTO> getUserSettings(String userId);
    
    /**
     * Get user settings with pagination
     */
    Page<NotificationSettingsDTO> getUserSettings(String userId, Pageable pageable);
    
    /**
     * Get or create settings for user and notification type
     */
    NotificationSettingsDTO getOrCreateUserSettings(String userId, String notificationType);
    
    /**
     * Update specific setting for user and notification type
     */
    NotificationSettingsDTO updateUserNotificationSetting(String userId, String notificationType, 
                                                          NotificationSettingsDTO settingsDTO);
    
    // ===== BULK OPERATIONS =====
    
    /**
     * Enable/disable all notifications for a user
     */
    void updateAllUserNotifications(String userId, boolean enabled);
    
    /**
     * Update email notifications for all types for a user
     */
    void updateUserEmailNotifications(String userId, boolean enabled);
    
    /**
     * Update SMS notifications for all types for a user
     */
    void updateUserSmsNotifications(String userId, boolean enabled);
    
    /**
     * Update push notifications for all types for a user
     */
    void updateUserPushNotifications(String userId, boolean enabled);
    
    /**
     * Create default notification settings for a new user
     */
    void createDefaultSettingsForUser(String userId);
    
    // ===== QUERY OPERATIONS =====
    
    /**
     * Check if user has notifications enabled for a specific type
     */
    boolean isNotificationEnabled(String userId, String notificationType);
    
    /**
     * Check if user has email notifications enabled for a type
     */
    boolean isEmailNotificationEnabled(String userId, String notificationType);
    
    /**
     * Check if user has SMS notifications enabled for a type
     */
    boolean isSmsNotificationEnabled(String userId, String notificationType);
    
    /**
     * Check if user has push notifications enabled for a type
     */
    boolean isPushNotificationEnabled(String userId, String notificationType);
    
    /**
     * Get users who have a specific notification type enabled
     */
    List<String> getUsersWithNotificationTypeEnabled(String notificationType);
    
    /**
     * Get users who have email enabled for a notification type
     */
    List<String> getUsersWithEmailEnabledForType(String notificationType);
    
    /**
     * Get users who have SMS enabled for a notification type
     */
    List<String> getUsersWithSmsEnabledForType(String notificationType);
    
    /**
     * Get users who have push enabled for a notification type
     */
    List<String> getUsersWithPushEnabledForType(String notificationType);
    
    // ===== ADMINISTRATIVE OPERATIONS =====
    
    /**
     * Get all notification settings with pagination
     */
    Page<NotificationSettingsDTO> getAllSettings(Pageable pageable);
    
    /**
     * Get settings by notification type with pagination
     */
    Page<NotificationSettingsDTO> getSettingsByType(String notificationType, Pageable pageable);
    
    /**
     * Get distinct notification types
     */
    List<String> getAvailableNotificationTypes();
    
    /**
     * Get notification settings statistics
     */
    Map<String, Object> getNotificationStatistics();
    
    /**
     * Import/export operations for bulk management
     */
    void importUserSettings(String userId, List<NotificationSettingsDTO> settings);
    List<NotificationSettingsDTO> exportUserSettings(String userId);
}