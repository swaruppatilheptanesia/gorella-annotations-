package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.notification.NotificationSettingsDTO;
import com.heptanesia.gorealla.exception.BusinessException;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.model.NotificationSettings;
import com.heptanesia.gorealla.repository.NotificationSettingsRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.NotificationSettingsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationSettingsServiceImpl implements NotificationSettingsService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationSettingsServiceImpl.class);
    
    @Autowired
    private NotificationSettingsRepository settingsRepository;
    
    // Default notification types to create for new users
    private static final String[] DEFAULT_NOTIFICATION_TYPES = {
        "NODE_PROGRESS", "TASK_ASSIGNMENT", "TASK_STATUS_CHANGE", "NOTE_CREATED",
        "MEDIA_UPLOADED", "CHAT_MESSAGE", "SYSTEM_ALERT", "ASSIGNMENT_CREATED"
    };
    
    // ===== BASIC CRUD OPERATIONS =====
    
    @Override
    public NotificationSettingsDTO createSettings(NotificationSettingsDTO settingsDTO) {
        logger.info("Creating notification settings for user: {} and type: {}", 
                   settingsDTO.getUserId(), settingsDTO.getNotificationType());
        
        // Check if settings already exist for this user and notification type
        if (settingsRepository.existsByUserIdAndNotificationTypeAndActiveFlag(
                settingsDTO.getUserId(), settingsDTO.getNotificationType(), true)) {
            throw new BusinessException("Notification settings already exist for user: " + 
                    settingsDTO.getUserId() + " and type: " + settingsDTO.getNotificationType());
        }
        
        NotificationSettings settings = convertToEntity(settingsDTO);
        settings.setRecCode(UUID.randomUUID().toString());
        settings.setActiveFlag(true);
        
        // Set audit fields
        String currentUser = getCurrentUser();
        LocalDateTime now = LocalDateTime.now();
        settings.setInsertUser(currentUser);
        settings.setInsertDate(now);
        
        settings = settingsRepository.save(settings);
        
        logger.info("Notification settings created successfully: {}", settings.getRecCode());
        return convertToDTO(settings);
    }
    
    @Override
    public NotificationSettingsDTO updateSettings(String settingsId, NotificationSettingsDTO settingsDTO) {
        logger.info("Updating notification settings: {}", settingsId);
        
        NotificationSettings settings = getSettingsEntityById(settingsId);
        
        // Update fields
        if (settingsDTO.getEnabled() != null) {
            settings.setEnabled(settingsDTO.getEnabled());
        }
        if (settingsDTO.getEmailEnabled() != null) {
            settings.setEmailEnabled(settingsDTO.getEmailEnabled());
        }
        if (settingsDTO.getSmsEnabled() != null) {
            settings.setSmsEnabled(settingsDTO.getSmsEnabled());
        }
        if (settingsDTO.getPushEnabled() != null) {
            settings.setPushEnabled(settingsDTO.getPushEnabled());
        }
        
        // Set update audit fields
        settings.setUpdateUser(getCurrentUser());
        settings.setUpdateDate(LocalDateTime.now());
        
        settings = settingsRepository.save(settings);
        
        logger.info("Notification settings updated successfully: {}", settingsId);
        return convertToDTO(settings);
    }
    
    @Override
    @Transactional(readOnly = true)
    public NotificationSettingsDTO getSettingsById(String settingsId) {
        NotificationSettings settings = getSettingsEntityById(settingsId);
        return convertToDTO(settings);
    }
    
    @Override
    public void deleteSettings(String settingsId) {
        logger.info("Deleting notification settings: {}", settingsId);
        
        NotificationSettings settings = getSettingsEntityById(settingsId);
        
        // Soft delete
        settings.setActiveFlag(false);
        settings.setUpdateDate(LocalDateTime.now());
        settings.setUpdateUser(getCurrentUser());
        
        settingsRepository.save(settings);
        
        logger.info("Notification settings deleted successfully: {}", settingsId);
    }
    
    // ===== USER-SPECIFIC OPERATIONS =====
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationSettingsDTO> getUserSettings(String userId) {
        List<NotificationSettings> settings = settingsRepository
                .findByUserIdAndActiveFlagOrderByNotificationType(userId, true);
        
        return settings.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationSettingsDTO> getUserSettings(String userId, Pageable pageable) {
        Page<NotificationSettings> settings = settingsRepository
                .findByUserIdAndActiveFlagOrderByNotificationType(userId, true, pageable);
        
        return settings.map(this::convertToDTO);
    }
    
    @Override
    public NotificationSettingsDTO getOrCreateUserSettings(String userId, String notificationType) {
        logger.info("Getting or creating settings for user: {} and type: {}", userId, notificationType);
        
        return settingsRepository.findByUserIdAndNotificationTypeAndActiveFlag(userId, notificationType, true)
                .map(this::convertToDTO)
                .orElseGet(() -> {
                    logger.info("Settings not found, creating default for user: {} and type: {}", userId, notificationType);
                    NotificationSettingsDTO newSettings = new NotificationSettingsDTO(userId, notificationType);
                    return createSettings(newSettings);
                });
    }
    
    @Override
    public NotificationSettingsDTO updateUserNotificationSetting(String userId, String notificationType, 
                                                                NotificationSettingsDTO settingsDTO) {
        logger.info("Updating user notification setting for user: {} and type: {}", userId, notificationType);
        
        NotificationSettings settings = settingsRepository
                .findByUserIdAndNotificationTypeAndActiveFlag(userId, notificationType, true)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification settings not found for user: " + userId + 
                        " and type: " + notificationType, ""));
        
        return updateSettings(settings.getRecCode(), settingsDTO);
    }
    
    // ===== BULK OPERATIONS =====
    
    @Override
    public void updateAllUserNotifications(String userId, boolean enabled) {
        logger.info("Updating all notifications for user: {} to enabled: {}", userId, enabled);
        
        int updatedCount = settingsRepository.updateAllSettingsForUser(userId, enabled, getCurrentUser());
        
        logger.info("Updated {} notification settings for user: {}", updatedCount, userId);
    }
    
    @Override
    public void updateUserEmailNotifications(String userId, boolean enabled) {
        logger.info("Updating email notifications for user: {} to enabled: {}", userId, enabled);
        
        int updatedCount = settingsRepository.updateEmailSettingsForUser(userId, enabled, getCurrentUser());
        
        logger.info("Updated email settings for {} notification types for user: {}", updatedCount, userId);
    }
    
    @Override
    public void updateUserSmsNotifications(String userId, boolean enabled) {
        logger.info("Updating SMS notifications for user: {} to enabled: {}", userId, enabled);
        
        int updatedCount = settingsRepository.updateSmsSettingsForUser(userId, enabled, getCurrentUser());
        
        logger.info("Updated SMS settings for {} notification types for user: {}", updatedCount, userId);
    }
    
    @Override
    public void updateUserPushNotifications(String userId, boolean enabled) {
        logger.info("Updating push notifications for user: {} to enabled: {}", userId, enabled);
        
        int updatedCount = settingsRepository.updatePushSettingsForUser(userId, enabled, getCurrentUser());
        
        logger.info("Updated push settings for {} notification types for user: {}", updatedCount, userId);
    }
    
    @Override
    public void createDefaultSettingsForUser(String userId) {
        logger.info("Creating default notification settings for user: {}", userId);
        
        int createdCount = 0;
        for (String notificationType : DEFAULT_NOTIFICATION_TYPES) {
            try {
                // Check if settings already exist
                if (!settingsRepository.existsByUserIdAndNotificationTypeAndActiveFlag(
                        userId, notificationType, true)) {
                    
                    NotificationSettingsDTO defaultSettings = new NotificationSettingsDTO(userId, notificationType);
                    createSettings(defaultSettings);
                    createdCount++;
                }
            } catch (Exception e) {
                logger.warn("Failed to create default settings for user: {} and type: {}: {}", 
                           userId, notificationType, e.getMessage());
            }
        }
        
        logger.info("Created {} default notification settings for user: {}", createdCount, userId);
    }
    
    // ===== QUERY OPERATIONS =====
    
    @Override
    @Transactional(readOnly = true)
    public boolean isNotificationEnabled(String userId, String notificationType) {
        return settingsRepository.findByUserIdAndNotificationTypeAndActiveFlag(userId, notificationType, true)
                .map(settings -> settings.getEnabled() != null && settings.getEnabled())
                .orElse(false);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isEmailNotificationEnabled(String userId, String notificationType) {
        return settingsRepository.findByUserIdAndNotificationTypeAndActiveFlag(userId, notificationType, true)
                .map(settings -> settings.getEnabled() != null && settings.getEnabled() && 
                              settings.getEmailEnabled() != null && settings.getEmailEnabled())
                .orElse(false);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isSmsNotificationEnabled(String userId, String notificationType) {
        return settingsRepository.findByUserIdAndNotificationTypeAndActiveFlag(userId, notificationType, true)
                .map(settings -> settings.getEnabled() != null && settings.getEnabled() && 
                              settings.getSmsEnabled() != null && settings.getSmsEnabled())
                .orElse(false);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isPushNotificationEnabled(String userId, String notificationType) {
        return settingsRepository.findByUserIdAndNotificationTypeAndActiveFlag(userId, notificationType, true)
                .map(settings -> settings.getEnabled() != null && settings.getEnabled() && 
                              settings.getPushEnabled() != null && settings.getPushEnabled())
                .orElse(false);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getUsersWithNotificationTypeEnabled(String notificationType) {
        return settingsRepository.findUsersWithNotificationTypeEnabled(notificationType)
                .stream()
                .map(NotificationSettings::getUserId)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getUsersWithEmailEnabledForType(String notificationType) {
        return settingsRepository.findUsersWithEmailEnabledForType(notificationType)
                .stream()
                .map(NotificationSettings::getUserId)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getUsersWithSmsEnabledForType(String notificationType) {
        return settingsRepository.findUsersWithSmsEnabledForType(notificationType)
                .stream()
                .map(NotificationSettings::getUserId)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getUsersWithPushEnabledForType(String notificationType) {
        return settingsRepository.findUsersWithPushEnabledForType(notificationType)
                .stream()
                .map(NotificationSettings::getUserId)
                .collect(Collectors.toList());
    }
    
    // ===== ADMINISTRATIVE OPERATIONS =====
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationSettingsDTO> getAllSettings(Pageable pageable) {
        Page<NotificationSettings> settings = settingsRepository.findAll(pageable);
        return settings.map(this::convertToDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationSettingsDTO> getSettingsByType(String notificationType, Pageable pageable) {
        Page<NotificationSettings> settings = settingsRepository
                .findByNotificationTypeAndActiveFlagOrderByUserId(notificationType, true, pageable);
        
        return settings.map(this::convertToDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getAvailableNotificationTypes() {
        return settingsRepository.findDistinctNotificationTypes();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getNotificationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalSettings", settingsRepository.countByActiveFlag(true));
        stats.put("enabledSettings", settingsRepository.countByEnabledAndActiveFlag(true, true));
        stats.put("disabledSettings", settingsRepository.countByEnabledAndActiveFlag(false, true));
        stats.put("emailEnabled", settingsRepository.countByEmailEnabledAndActiveFlag(true, true));
        stats.put("smsEnabled", settingsRepository.countBySmsEnabledAndActiveFlag(true, true));
        stats.put("pushEnabled", settingsRepository.countByPushEnabledAndActiveFlag(true, true));
        stats.put("availableTypes", getAvailableNotificationTypes().size());
        
        return stats;
    }
    
    @Override
    public void importUserSettings(String userId, List<NotificationSettingsDTO> settings) {
        logger.info("Importing {} notification settings for user: {}", settings.size(), userId);
        
        int importedCount = 0;
        for (NotificationSettingsDTO settingDTO : settings) {
            try {
                settingDTO.setUserId(userId); // Ensure userId is correct
                
                // Check if setting exists, update or create
                if (settingsRepository.existsByUserIdAndNotificationTypeAndActiveFlag(
                        userId, settingDTO.getNotificationType(), true)) {
                    
                    NotificationSettings existing = settingsRepository
                            .findByUserIdAndNotificationTypeAndActiveFlag(userId, settingDTO.getNotificationType(), true)
                            .orElse(null);
                    
                    if (existing != null) {
                        updateSettings(existing.getRecCode(), settingDTO);
                        importedCount++;
                    }
                } else {
                    createSettings(settingDTO);
                    importedCount++;
                }
            } catch (Exception e) {
                logger.warn("Failed to import setting for user: {} and type: {}: {}", 
                           userId, settingDTO.getNotificationType(), e.getMessage());
            }
        }
        
        logger.info("Imported {} notification settings for user: {}", importedCount, userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationSettingsDTO> exportUserSettings(String userId) {
        return getUserSettings(userId);
    }
    
    // ===== HELPER METHODS =====
    
    private NotificationSettings getSettingsEntityById(String settingsId) {
        return settingsRepository.findByRecCodeAndActiveFlag(settingsId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Notification settings not found with ID: " + settingsId, ""));
    }
    
    private NotificationSettings convertToEntity(NotificationSettingsDTO dto) {
        NotificationSettings settings = new NotificationSettings();
        
        settings.setRecCode(dto.getRecCode());
        settings.setUserId(dto.getUserId());
        settings.setNotificationType(dto.getNotificationType());
        settings.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        settings.setEmailEnabled(dto.getEmailEnabled() != null ? dto.getEmailEnabled() : true);
        settings.setSmsEnabled(dto.getSmsEnabled() != null ? dto.getSmsEnabled() : false);
        settings.setPushEnabled(dto.getPushEnabled() != null ? dto.getPushEnabled() : true);
        
        return settings;
    }
    
    private NotificationSettingsDTO convertToDTO(NotificationSettings settings) {
        NotificationSettingsDTO dto = new NotificationSettingsDTO();
        
        dto.setRecCode(settings.getRecCode());
        dto.setUserId(settings.getUserId());
        dto.setNotificationType(settings.getNotificationType());
        dto.setEnabled(settings.getEnabled());
        dto.setEmailEnabled(settings.getEmailEnabled());
        dto.setSmsEnabled(settings.getSmsEnabled());
        dto.setPushEnabled(settings.getPushEnabled());
        dto.setInsertDate(settings.getInsertDate());
        dto.setUpdateDate(settings.getUpdateDate());
        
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