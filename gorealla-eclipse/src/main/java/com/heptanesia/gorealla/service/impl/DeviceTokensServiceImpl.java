package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.notification.DeviceTokensDTO;
import com.heptanesia.gorealla.model.DeviceTokens;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.repository.DeviceTokensRepository;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.repository.StakeholdersRepository;
import com.heptanesia.gorealla.service.DeviceTokensService;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.exception.AccessDeniedException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DeviceTokensServiceImpl implements DeviceTokensService {
    
    private static final Logger logger = LoggerFactory.getLogger(DeviceTokensServiceImpl.class);
    
    @Autowired
    private DeviceTokensRepository deviceTokensRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    // ===== DEVICE TOKEN REGISTRATION =====
    
    @Override
    public DeviceTokensDTO registerCurrentUserDeviceToken(DeviceTokensDTO deviceTokenDTO) {
        String currentUserId = getCurrentUserId();
        logger.info("Registering device token for current user: {}", currentUserId);
        
        try {
            // Set owner information
            deviceTokenDTO.setOwnerType(NotificationEnums.SubscriberType.User);
            deviceTokenDTO.setOwnerId(currentUserId);
            
            return registerDeviceToken(deviceTokenDTO);
            
        } catch (Exception e) {
            logger.error("Error registering device token for user {}: {}", currentUserId, e.getMessage());
            throw new RuntimeException("Failed to register device token: " + e.getMessage());
        }
    }
    
    @Override
    public DeviceTokensDTO registerUserDeviceToken(String userId, DeviceTokensDTO deviceTokenDTO) {
        logger.info("Registering device token for user: {} (admin operation)", userId);
        
        try {
            // Set owner information
            deviceTokenDTO.setOwnerType(NotificationEnums.SubscriberType.User);
            deviceTokenDTO.setOwnerId(userId);
            
            return registerDeviceToken(deviceTokenDTO);
            
        } catch (Exception e) {
            logger.error("Error registering device token for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to register device token: " + e.getMessage());
        }
    }
    
    @Override
    public DeviceTokensDTO registerStakeholderDeviceToken(String stakeholderId, DeviceTokensDTO deviceTokenDTO) {
        logger.info("Registering device token for stakeholder: {} (admin operation)", stakeholderId);
        
        try {
            // Set owner information
            deviceTokenDTO.setOwnerType(NotificationEnums.SubscriberType.Stakeholder);
            deviceTokenDTO.setOwnerId(stakeholderId);
            
            return registerDeviceToken(deviceTokenDTO);
            
        } catch (Exception e) {
            logger.error("Error registering device token for stakeholder {}: {}", stakeholderId, e.getMessage());
            throw new RuntimeException("Failed to register device token: " + e.getMessage());
        }
    }
    
    private DeviceTokensDTO registerDeviceToken(DeviceTokensDTO deviceTokenDTO) {
        try {
            // Check if token already exists for this owner
            boolean tokenExists = deviceTokensRepository.existsByOwnerTypeAndOwnerIdAndDeviceTokenAndActiveFlag(
                deviceTokenDTO.getOwnerType(), 
                deviceTokenDTO.getOwnerId(), 
                deviceTokenDTO.getDeviceToken(), 
                true
            );
            
            if (tokenExists) {
                // Update existing token's last used date
                Optional<DeviceTokens> existingToken = deviceTokensRepository
                    .findByOwnerTypeAndOwnerIdAndDeviceTokenAndActiveFlag(
                        deviceTokenDTO.getOwnerType(), 
                        deviceTokenDTO.getOwnerId(), 
                        deviceTokenDTO.getDeviceToken(), 
                        true
                    );
                
                if (existingToken.isPresent()) {
                    DeviceTokens token = existingToken.get();
                    token.setLastUsedDate(LocalDateTime.now());
                    token.setAppVersion(deviceTokenDTO.getAppVersion());
                    token.setDeviceName(deviceTokenDTO.getDeviceName());
                    token.setUpdateUser(getCurrentUserId());
                    token.setUpdateDate(LocalDateTime.now());
                    
                    DeviceTokens updated = deviceTokensRepository.save(token);
                    logger.debug("Updated existing device token for owner: {}", deviceTokenDTO.getOwnerId());
                    
                    return convertToDTO(updated);
                }
            }
            
            // Create new device token
            DeviceTokens newToken = convertToEntity(deviceTokenDTO);
            newToken.setRecCode(UUID.randomUUID().toString());
            newToken.setInsertUser(getCurrentUserId());
            newToken.setInsertDate(LocalDateTime.now());
            newToken.setActiveFlag(true);
            newToken.setIsActive(true);
            newToken.setLastUsedDate(LocalDateTime.now());
            
            DeviceTokens saved = deviceTokensRepository.save(newToken);
            logger.info("Registered new device token for owner: {} on {}", 
                       deviceTokenDTO.getOwnerId(), deviceTokenDTO.getDeviceType());
            
            return convertToDTO(saved);
            
        } catch (Exception e) {
            logger.error("Error in registerDeviceToken: {}", e.getMessage());
            throw new RuntimeException("Failed to register device token: " + e.getMessage());
        }
    }
    
    @Override
    public DeviceTokensDTO updateDeviceToken(String tokenId, DeviceTokensDTO deviceTokenDTO) {
        String currentUserId = getCurrentUserId();
        logger.info("Updating device token: {} for user: {}", tokenId, currentUserId);
        
        try {
            Optional<DeviceTokens> existingOpt = deviceTokensRepository.findById(tokenId);
            
            if (existingOpt.isEmpty()) {
                throw new ResourceNotFoundException("Device token not found: " + tokenId, "");
            }
            
            DeviceTokens existing = existingOpt.get();
            
            // Check ownership
            if (!isUserOwner(existing, currentUserId)) {
                throw new AccessDeniedException("You don't have permission to modify this device token");
            }
            
            // Update fields
            existing.setDeviceName(deviceTokenDTO.getDeviceName());
            existing.setAppVersion(deviceTokenDTO.getAppVersion());
            existing.setUpdateUser(currentUserId);
            existing.setUpdateDate(LocalDateTime.now());
            
            DeviceTokens updated = deviceTokensRepository.save(existing);
            
            return convertToDTO(updated);
            
        } catch (Exception e) {
            logger.error("Error updating device token {}: {}", tokenId, e.getMessage());
            throw new RuntimeException("Failed to update device token: " + e.getMessage());
        }
    }
    
    // ===== USER DEVICE MANAGEMENT =====
    
    @Override
    @Transactional(readOnly = true)
    public List<DeviceTokensDTO> getCurrentUserDeviceTokens() {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting device tokens for current user: {}", currentUserId);
        
        try {
            List<DeviceTokens> tokens = deviceTokensRepository
                .findByOwnerTypeAndOwnerIdAndIsActiveAndActiveFlag(
                    NotificationEnums.SubscriberType.User,
                    currentUserId,
                    true,
                    true
                );
            
            return tokens.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting device tokens for user {}: {}", currentUserId, e.getMessage());
            throw new RuntimeException("Failed to get device tokens: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DeviceTokensDTO> getCurrentUserActiveDeviceTokens() {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting active device tokens for current user: {}", currentUserId);
        
        try {
            List<DeviceTokens> tokens = deviceTokensRepository
                .findByOwnerTypeAndOwnerIdAndIsActiveAndActiveFlag(
                    NotificationEnums.SubscriberType.User,
                    currentUserId,
                    true,
                    true
                );
            
            return tokens.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting active device tokens for user {}: {}", currentUserId, e.getMessage());
            throw new RuntimeException("Failed to get active device tokens: " + e.getMessage());
        }
    }
    
    @Override
    public boolean deactivateDeviceToken(String tokenId) {
        String currentUserId = getCurrentUserId();
        logger.info("Deactivating device token: {} for user: {}", tokenId, currentUserId);
        
        try {
            Optional<DeviceTokens> tokenOpt = deviceTokensRepository.findById(tokenId);
            
            if (tokenOpt.isEmpty()) {
                throw new ResourceNotFoundException("Device token not found: " + tokenId, "");
            }
            
            DeviceTokens token = tokenOpt.get();
            
            // Check ownership
            if (!isUserOwner(token, currentUserId)) {
                throw new AccessDeniedException("You don't have permission to modify this device token");
            }
            
            token.setIsActive(false);
            token.setUpdateUser(currentUserId);
            token.setUpdateDate(LocalDateTime.now());
            
            deviceTokensRepository.save(token);
            
            logger.debug("Successfully deactivated device token: {}", tokenId);
            return true;
            
        } catch (Exception e) {
            logger.error("Error deactivating device token {}: {}", tokenId, e.getMessage());
            throw new RuntimeException("Failed to deactivate device token: " + e.getMessage());
        }
    }
    
    @Override
    public boolean activateDeviceToken(String tokenId) {
        String currentUserId = getCurrentUserId();
        logger.info("Activating device token: {} for user: {}", tokenId, currentUserId);
        
        try {
            Optional<DeviceTokens> tokenOpt = deviceTokensRepository.findById(tokenId);
            
            if (tokenOpt.isEmpty()) {
                throw new ResourceNotFoundException("Device token not found: " + tokenId, "");
            }
            
            DeviceTokens token = tokenOpt.get();
            
            // Check ownership
            if (!isUserOwner(token, currentUserId)) {
                throw new AccessDeniedException("You don't have permission to modify this device token");
            }
            
            token.setIsActive(true);
            token.setLastUsedDate(LocalDateTime.now());
            token.setUpdateUser(currentUserId);
            token.setUpdateDate(LocalDateTime.now());
            
            deviceTokensRepository.save(token);
            
            logger.debug("Successfully activated device token: {}", tokenId);
            return true;
            
        } catch (Exception e) {
            logger.error("Error activating device token {}: {}", tokenId, e.getMessage());
            throw new RuntimeException("Failed to activate device token: " + e.getMessage());
        }
    }
    
    @Override
    public boolean deleteDeviceToken(String tokenId) {
        String currentUserId = getCurrentUserId();
        logger.info("Deleting device token: {} for user: {}", tokenId, currentUserId);
        
        try {
            Optional<DeviceTokens> tokenOpt = deviceTokensRepository.findById(tokenId);
            
            if (tokenOpt.isEmpty()) {
                throw new ResourceNotFoundException("Device token not found: " + tokenId, "");
            }
            
            DeviceTokens token = tokenOpt.get();
            
            // Check ownership
            if (!isUserOwner(token, currentUserId)) {
                throw new AccessDeniedException("You don't have permission to delete this device token");
            }
            
            // Soft delete
            token.setActiveFlag(false);
            token.setUpdateUser(currentUserId);
            token.setUpdateDate(LocalDateTime.now());
            
            deviceTokensRepository.save(token);
            
            logger.debug("Successfully deleted device token: {}", tokenId);
            return true;
            
        } catch (Exception e) {
            logger.error("Error deleting device token {}: {}", tokenId, e.getMessage());
            throw new RuntimeException("Failed to delete device token: " + e.getMessage());
        }
    }
    
    @Override
    public boolean updateLastUsedDate(String tokenId) {
        logger.debug("Updating last used date for device token: {}", tokenId);
        
        try {
            int updated = deviceTokensRepository.updateLastUsedDate(tokenId);
            return updated > 0;
            
        } catch (Exception e) {
            logger.error("Error updating last used date for token {}: {}", tokenId, e.getMessage());
            return false;
        }
    }
    
    // ===== ADMIN OPERATIONS =====
    
    @Override
    @Transactional(readOnly = true)
    public Page<DeviceTokensDTO> getAllDeviceTokens(Pageable pageable) {
        logger.info("Getting all device tokens (admin operation)");
        
        try {
            Page<DeviceTokens> tokens = deviceTokensRepository
                .findByActiveFlag(true, pageable);
            
            return tokens.map(this::convertToDTO);
            
        } catch (Exception e) {
            logger.error("Error getting all device tokens: {}", e.getMessage());
            throw new RuntimeException("Failed to get device tokens: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<DeviceTokensDTO> getDeviceTokensByType(NotificationEnums.DeviceType deviceType, Pageable pageable) {
        logger.info("Getting device tokens by type: {} (admin operation)", deviceType);
        
        try {
            Page<DeviceTokens> tokens = deviceTokensRepository
                .findByDeviceTypeAndIsActiveAndActiveFlag(deviceType, true, true, pageable);
            
            return tokens.map(this::convertToDTO);
            
        } catch (Exception e) {
            logger.error("Error getting device tokens by type {}: {}", deviceType, e.getMessage());
            throw new RuntimeException("Failed to get device tokens by type: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DeviceTokensDTO> getUserDeviceTokens(String userId) {
        logger.info("Getting device tokens for user: {} (admin operation)", userId);
        
        try {
            List<DeviceTokens> tokens = deviceTokensRepository
                .findByOwnerTypeAndOwnerIdAndIsActiveAndActiveFlag(
                    NotificationEnums.SubscriberType.User,
                    userId,
                    true,
                    true
                );
            
            return tokens.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting device tokens for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to get user device tokens: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DeviceTokensDTO> getStakeholderDeviceTokens(String stakeholderId) {
        logger.info("Getting device tokens for stakeholder: {} (admin operation)", stakeholderId);
        
        try {
            List<DeviceTokens> tokens = deviceTokensRepository
                .findByOwnerTypeAndOwnerIdAndIsActiveAndActiveFlag(
                    NotificationEnums.SubscriberType.Stakeholder,
                    stakeholderId,
                    true,
                    true
                );
            
            return tokens.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting device tokens for stakeholder {}: {}", stakeholderId, e.getMessage());
            throw new RuntimeException("Failed to get stakeholder device tokens: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DeviceTokensDTO> searchDeviceTokens(String searchTerm) {
        logger.info("Searching device tokens with term: {} (admin operation)", searchTerm);
        
        try {
            List<DeviceTokens> tokens = deviceTokensRepository.searchTokens(searchTerm);
            
            return tokens.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error searching device tokens with term {}: {}", searchTerm, e.getMessage());
            throw new RuntimeException("Failed to search device tokens: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DeviceTokensDTO> getTokensRegisteredBetween(LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Getting device tokens registered between {} and {} (admin operation)", startDate, endDate);
        
        try {
            List<DeviceTokens> tokens = deviceTokensRepository
                .findTokensRegisteredBetween(startDate, endDate);
            
            return tokens.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting device tokens by date range: {}", e.getMessage());
            throw new RuntimeException("Failed to get device tokens by date range: " + e.getMessage());
        }
    }
    
    // ===== MAINTENANCE OPERATIONS =====
    
    @Override
    public int deactivateOldTokens(int inactiveDays) {
        logger.info("Deactivating tokens older than {} days", inactiveDays);
        
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(inactiveDays);
            int deactivated = deviceTokensRepository.deactivateOldTokens(cutoffDate);
            
            logger.info("Deactivated {} old device tokens", deactivated);
            return deactivated;
            
        } catch (Exception e) {
            logger.error("Error deactivating old tokens: {}", e.getMessage());
            throw new RuntimeException("Failed to deactivate old tokens: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DeviceTokensDTO> getTokensForCleanup(int inactiveDays, int oldDays) {
        logger.info("Getting device tokens for cleanup (inactive: {} days, old: {} days)", inactiveDays, oldDays);
        
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(inactiveDays);
            LocalDateTime oldDate = LocalDateTime.now().minusDays(oldDays);
            
            List<DeviceTokens> tokens = deviceTokensRepository
                .findTokensForCleanup(cutoffDate, oldDate);
            
            return tokens.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting tokens for cleanup: {}", e.getMessage());
            throw new RuntimeException("Failed to get tokens for cleanup: " + e.getMessage());
        }
    }
    
    @Override
    public int deactivateTokensForOwner(NotificationEnums.SubscriberType ownerType, String ownerId) {
        logger.info("Deactivating all tokens for owner: {} - {}", ownerType, ownerId);
        
        try {
            int deactivated = deviceTokensRepository.deactivateTokensForOwner(ownerType, ownerId);
            
            logger.info("Deactivated {} tokens for owner: {} - {}", deactivated, ownerType, ownerId);
            return deactivated;
            
        } catch (Exception e) {
            logger.error("Error deactivating tokens for owner {} - {}: {}", ownerType, ownerId, e.getMessage());
            throw new RuntimeException("Failed to deactivate tokens for owner: " + e.getMessage());
        }
    }
    
    // ===== STATISTICS =====
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDeviceTokenStatistics() {
        logger.info("Getting device token statistics");
        
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // Owner type counts
            List<Object[]> ownerTypeCounts = deviceTokensRepository.countActiveTokensByOwnerType();
            Map<String, Long> ownerTypeMap = new HashMap<>();
            for (Object[] row : ownerTypeCounts) {
                ownerTypeMap.put(row[0].toString(), (Long) row[1]);
            }
            stats.put("ownerTypeCounts", ownerTypeMap);
            
            // Device type counts
            List<Object[]> deviceTypeCounts = deviceTokensRepository.countActiveTokensByDeviceType();
            Map<String, Long> deviceTypeMap = new HashMap<>();
            for (Object[] row : deviceTypeCounts) {
                deviceTypeMap.put(row[0].toString(), (Long) row[1]);
            }
            stats.put("deviceTypeCounts", deviceTypeMap);
            
            // Total count
            long totalCount = deviceTokensRepository.count();
            stats.put("totalTokens", totalCount);
            
            return stats;
            
        } catch (Exception e) {
            logger.error("Error getting device token statistics: {}", e.getMessage());
            throw new RuntimeException("Failed to get statistics: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public long getCurrentUserTokenCount() {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting token count for current user: {}", currentUserId);
        
        try {
            return deviceTokensRepository.countActiveTokensForOwner(
                NotificationEnums.SubscriberType.User, currentUserId);
                
        } catch (Exception e) {
            logger.error("Error getting token count for user {}: {}", currentUserId, e.getMessage());
            return 0;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DeviceTokensDTO> getMostActiveDevices(int limit) {
        logger.info("Getting {} most active devices (admin operation)", limit);
        
        try {
            Pageable pageable = PageRequest.of(0, limit, Sort.by("lastUsedDate").descending());
            List<DeviceTokens> tokens = deviceTokensRepository.findMostActiveDevices(pageable);
            
            return tokens.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting most active devices: {}", e.getMessage());
            throw new RuntimeException("Failed to get most active devices: " + e.getMessage());
        }
    }
    
    // ===== UTILITY METHODS =====
    
    @Override
    @Transactional(readOnly = true)
    public boolean deviceTokenExistsForCurrentUser(String deviceToken) {
        String currentUserId = getCurrentUserId();
        logger.debug("Checking if device token exists for current user: {}", currentUserId);
        
        try {
            return deviceTokensRepository.existsByOwnerTypeAndOwnerIdAndDeviceTokenAndActiveFlag(
                NotificationEnums.SubscriberType.User, currentUserId, deviceToken, true);
                
        } catch (Exception e) {
            logger.error("Error checking device token existence for user {}: {}", currentUserId, e.getMessage());
            return false;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public DeviceTokensDTO getDeviceTokenById(String tokenId) {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting device token by ID: {} for user: {}", tokenId, currentUserId);
        
        try {
            Optional<DeviceTokens> tokenOpt = deviceTokensRepository.findById(tokenId);
            
            if (tokenOpt.isEmpty()) {
                throw new ResourceNotFoundException("Device token not found: " + tokenId, "");
            }
            
            DeviceTokens token = tokenOpt.get();
            
            // Check ownership (or admin access could be added here)
            if (!isUserOwner(token, currentUserId)) {
                throw new AccessDeniedException("You don't have permission to view this device token");
            }
            
            return convertToDTO(token);
            
        } catch (Exception e) {
            logger.error("Error getting device token by ID {}: {}", tokenId, e.getMessage());
            throw new RuntimeException("Failed to get device token: " + e.getMessage());
        }
    }
    
    @Override
    public boolean isValidDeviceToken(String deviceToken) {
        if (deviceToken == null || deviceToken.trim().isEmpty()) {
            return false;
        }
        
        // Basic validation - device tokens should be at least 20 characters
        return deviceToken.trim().length() >= 20;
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
    
    private boolean isUserOwner(DeviceTokens token, String userId) {
        return NotificationEnums.SubscriberType.User.equals(token.getOwnerType()) 
               && userId.equals(token.getOwnerId());
    }
    
    private DeviceTokensDTO convertToDTO(DeviceTokens entity) {
        if (entity == null) {
            return null;
        }
        
        DeviceTokensDTO dto = new DeviceTokensDTO();
        
        // Copy base fields
        dto.setRecCode(entity.getRecCode());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        dto.setActiveFlag(entity.getActiveFlag());
        
        // Copy device token fields
        dto.setOwnerType(entity.getOwnerType());
        dto.setOwnerId(entity.getOwnerId());
        dto.setDeviceToken(entity.getDeviceToken());
        dto.setDeviceType(entity.getDeviceType());
        dto.setDeviceName(entity.getDeviceName());
        dto.setAppVersion(entity.getAppVersion());
        dto.setIsActive(entity.getIsActive());
        dto.setLastUsedDate(entity.getLastUsedDate());
        
        // Set display fields (owner name/email)
        enrichWithOwnerInfo(dto);
        
        return dto;
    }
    
    private DeviceTokens convertToEntity(DeviceTokensDTO dto) {
        if (dto == null) {
            return null;
        }
        
        DeviceTokens entity = new DeviceTokens();
        
        // Copy device token fields
        entity.setOwnerType(dto.getOwnerType());
        entity.setOwnerId(dto.getOwnerId());
        entity.setDeviceToken(dto.getDeviceToken());
        entity.setDeviceType(dto.getDeviceType());
        entity.setDeviceName(dto.getDeviceName());
        entity.setAppVersion(dto.getAppVersion());
        entity.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        
        return entity;
    }
    
    private void enrichWithOwnerInfo(DeviceTokensDTO dto) {
        try {
            if (NotificationEnums.SubscriberType.User.equals(dto.getOwnerType())) {
                // Get user info
                userRepository.findByRecCodeAndActiveFlag(dto.getOwnerId(), true)
                    .ifPresent(user -> {
                        dto.setOwnerName(user.getFullName());
                        dto.setOwnerEmail(user.getEmail());
                    });
            } else if (NotificationEnums.SubscriberType.Stakeholder.equals(dto.getOwnerType())) {
                // Get stakeholder info
                stakeholdersRepository.findByRecCodeAndActiveFlag(dto.getOwnerId(), true)
                    .ifPresent(stakeholder -> {
                        dto.setOwnerName(stakeholder.getCompanyAndContactPersonName());
                        dto.setOwnerEmail(stakeholder.getEmail());
                    });
            }
        } catch (Exception e) {
            logger.warn("Error enriching owner info for device token {}: {}", dto.getRecCode(), e.getMessage());
        }
    }
}