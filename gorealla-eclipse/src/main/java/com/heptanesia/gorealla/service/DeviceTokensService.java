package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.notification.DeviceTokensDTO;
import com.heptanesia.gorealla.model.NotificationEnums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface DeviceTokensService {
    
    // ===== DEVICE TOKEN REGISTRATION =====
    
    /**
     * Register device token for current user
     */
    DeviceTokensDTO registerCurrentUserDeviceToken(DeviceTokensDTO deviceTokenDTO);
    
    /**
     * Register device token for user (Admin only)
     */
    DeviceTokensDTO registerUserDeviceToken(String userId, DeviceTokensDTO deviceTokenDTO);
    
    /**
     * Register device token for stakeholder (Admin only)
     */
    DeviceTokensDTO registerStakeholderDeviceToken(String stakeholderId, DeviceTokensDTO deviceTokenDTO);
    
    /**
     * Update device token information
     */
    DeviceTokensDTO updateDeviceToken(String tokenId, DeviceTokensDTO deviceTokenDTO);
    
    // ===== USER DEVICE MANAGEMENT =====
    
    /**
     * Get current user's device tokens
     */
    List<DeviceTokensDTO> getCurrentUserDeviceTokens();
    
    /**
     * Get current user's active device tokens
     */
    List<DeviceTokensDTO> getCurrentUserActiveDeviceTokens();
    
    /**
     * Deactivate device token (for current user)
     */
    boolean deactivateDeviceToken(String tokenId);
    
    /**
     * Activate device token (for current user)
     */
    boolean activateDeviceToken(String tokenId);
    
    /**
     * Delete device token (for current user)
     */
    boolean deleteDeviceToken(String tokenId);
    
    /**
     * Update device token last used date
     */
    boolean updateLastUsedDate(String tokenId);
    
    // ===== ADMIN OPERATIONS =====
    
    /**
     * Get all device tokens with pagination (Admin only)
     */
    Page<DeviceTokensDTO> getAllDeviceTokens(Pageable pageable);
    
    /**
     * Get device tokens by device type (Admin only)
     */
    Page<DeviceTokensDTO> getDeviceTokensByType(NotificationEnums.DeviceType deviceType, Pageable pageable);
    
    /**
     * Get device tokens for specific user (Admin only)
     */
    List<DeviceTokensDTO> getUserDeviceTokens(String userId);
    
    /**
     * Get device tokens for specific stakeholder (Admin only)
     */
    List<DeviceTokensDTO> getStakeholderDeviceTokens(String stakeholderId);
    
    /**
     * Search device tokens (Admin only)
     */
    List<DeviceTokensDTO> searchDeviceTokens(String searchTerm);
    
    /**
     * Get device tokens registered between dates (Admin only)
     */
    List<DeviceTokensDTO> getTokensRegisteredBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // ===== MAINTENANCE OPERATIONS =====
    
    /**
     * Deactivate old unused tokens
     */
    int deactivateOldTokens(int inactiveDays);
    
    /**
     * Get tokens for cleanup
     */
    List<DeviceTokensDTO> getTokensForCleanup(int inactiveDays, int oldDays);
    
    /**
     * Deactivate all tokens for owner
     */
    int deactivateTokensForOwner(NotificationEnums.SubscriberType ownerType, String ownerId);
    
    // ===== STATISTICS =====
    
    /**
     * Get device token statistics
     */
    Map<String, Object> getDeviceTokenStatistics();
    
    /**
     * Get token count for current user
     */
    long getCurrentUserTokenCount();
    
    /**
     * Get most active devices (Admin only)
     */
    List<DeviceTokensDTO> getMostActiveDevices(int limit);
    
    // ===== UTILITY METHODS =====
    
    /**
     * Check if device token exists for current user
     */
    boolean deviceTokenExistsForCurrentUser(String deviceToken);
    
    /**
     * Get device token by ID (only if belongs to current user or admin)
     */
    DeviceTokensDTO getDeviceTokenById(String tokenId);
    
    /**
     * Validate device token format
     */
    boolean isValidDeviceToken(String deviceToken);
}