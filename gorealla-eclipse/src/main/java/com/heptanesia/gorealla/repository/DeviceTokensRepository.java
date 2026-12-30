package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.DeviceTokens;
import com.heptanesia.gorealla.model.NotificationEnums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceTokensRepository extends JpaRepository<DeviceTokens, String> {
    
    // ===== FIND ACTIVE TOKENS =====
    
    // Find all active tokens for a specific owner
    List<DeviceTokens> findByOwnerTypeAndOwnerIdAndIsActiveAndActiveFlag(
        NotificationEnums.SubscriberType ownerType, String ownerId, Boolean isActive, Boolean activeFlag);
    
    // Find active tokens by device type for an owner
    List<DeviceTokens> findByOwnerTypeAndOwnerIdAndDeviceTypeAndIsActiveAndActiveFlag(
        NotificationEnums.SubscriberType ownerType, String ownerId, 
        NotificationEnums.DeviceType deviceType, Boolean isActive, Boolean activeFlag);
    
    // Find specific token by owner and token value
    Optional<DeviceTokens> findByOwnerTypeAndOwnerIdAndDeviceTokenAndActiveFlag(
        NotificationEnums.SubscriberType ownerType, String ownerId, String deviceToken, Boolean activeFlag);
    
    // Check if token exists for owner
    boolean existsByOwnerTypeAndOwnerIdAndDeviceTokenAndActiveFlag(
        NotificationEnums.SubscriberType ownerType, String ownerId, String deviceToken, Boolean activeFlag);
    
    // ===== FIND BY DEVICE TYPE =====
    
    // Find all active tokens by device type
    @Query("SELECT dt FROM DeviceTokens dt WHERE dt.deviceType = :deviceType " +
           "AND dt.isActive = true AND dt.activeFlag = true " +
           "ORDER BY dt.lastUsedDate DESC")
    List<DeviceTokens> findActiveTokensByDeviceType(@Param("deviceType") NotificationEnums.DeviceType deviceType);
    
    Page<DeviceTokens> findByActiveFlag(
            Boolean activeFlag, Pageable pageable);
    
    // Find tokens by device type with pagination
    Page<DeviceTokens> findByDeviceTypeAndIsActiveAndActiveFlag(
        NotificationEnums.DeviceType deviceType, Boolean isActive, Boolean activeFlag, Pageable pageable);
    
    // ===== BULK OPERATIONS =====
    
    // Find all active tokens for multiple owners
    @Query("SELECT dt FROM DeviceTokens dt WHERE dt.ownerType = :ownerType " +
           "AND dt.ownerId IN :ownerIds AND dt.isActive = true AND dt.activeFlag = true")
    List<DeviceTokens> findActiveTokensForOwners(@Param("ownerType") NotificationEnums.SubscriberType ownerType,
                                                @Param("ownerIds") List<String> ownerIds);
    
    // Find tokens for push notifications (Android and iOS)
    @Query("SELECT dt FROM DeviceTokens dt WHERE dt.deviceType IN ('Android', 'iOS') " +
           "AND dt.isActive = true AND dt.activeFlag = true " +
           "AND dt.ownerType = :ownerType AND dt.ownerId IN :ownerIds")
    List<DeviceTokens> findPushTokensForOwners(@Param("ownerType") NotificationEnums.SubscriberType ownerType,
                                              @Param("ownerIds") List<String> ownerIds);
    
    // ===== MAINTENANCE OPERATIONS =====
    
    // Deactivate old tokens (not used for specified days)
    @Modifying
    @Transactional
    @Query("UPDATE DeviceTokens dt SET dt.isActive = false, dt.updateDate = CURRENT_TIMESTAMP " +
           "WHERE dt.lastUsedDate < :cutoffDate AND dt.isActive = true")
    int deactivateOldTokens(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Find tokens not used for specified days
    @Query("SELECT dt FROM DeviceTokens dt WHERE dt.lastUsedDate < :cutoffDate " +
           "AND dt.isActive = true AND dt.activeFlag = true")
    List<DeviceTokens> findUnusedTokens(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Update last used date for a token
    @Modifying
    @Transactional
    @Query("UPDATE DeviceTokens dt SET dt.lastUsedDate = CURRENT_TIMESTAMP, dt.updateDate = CURRENT_TIMESTAMP " +
           "WHERE dt.recCode = :tokenId")
    int updateLastUsedDate(@Param("tokenId") String tokenId);
    
    // ===== STATISTICS =====
    
    // Count active tokens by owner type
    @Query("SELECT dt.ownerType, COUNT(dt) FROM DeviceTokens dt " +
           "WHERE dt.isActive = true AND dt.activeFlag = true " +
           "GROUP BY dt.ownerType")
    List<Object[]> countActiveTokensByOwnerType();
    
    // Count active tokens by device type
    @Query("SELECT dt.deviceType, COUNT(dt) FROM DeviceTokens dt " +
           "WHERE dt.isActive = true AND dt.activeFlag = true " +
           "GROUP BY dt.deviceType")
    List<Object[]> countActiveTokensByDeviceType();
    
    // Count tokens for a specific owner
    @Query("SELECT COUNT(dt) FROM DeviceTokens dt WHERE dt.ownerType = :ownerType " +
           "AND dt.ownerId = :ownerId AND dt.isActive = true AND dt.activeFlag = true")
    long countActiveTokensForOwner(@Param("ownerType") NotificationEnums.SubscriberType ownerType,
                                  @Param("ownerId") String ownerId);
    
    // ===== SEARCH AND FILTER =====
    
    // Search tokens by device name or app version
    @Query("SELECT dt FROM DeviceTokens dt WHERE " +
           "(LOWER(dt.deviceName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(dt.appVersion) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND dt.isActive = true AND dt.activeFlag = true " +
           "ORDER BY dt.lastUsedDate DESC")
    List<DeviceTokens> searchTokens(@Param("searchTerm") String searchTerm);
    
    // Find tokens by app version
    List<DeviceTokens> findByAppVersionAndIsActiveAndActiveFlag(
        String appVersion, Boolean isActive, Boolean activeFlag);
    
    // Find tokens updated after specified date
    @Query("SELECT dt FROM DeviceTokens dt WHERE dt.updateDate > :afterDate " +
           "AND dt.isActive = true AND dt.activeFlag = true " +
           "ORDER BY dt.updateDate DESC")
    List<DeviceTokens> findTokensUpdatedAfter(@Param("afterDate") LocalDateTime afterDate);
    
    // ===== CLEANUP OPERATIONS =====
    
    // Find duplicate tokens for the same owner (same token value)
    @Query("SELECT dt FROM DeviceTokens dt WHERE dt.deviceToken = :deviceToken " +
           "AND dt.activeFlag = true ORDER BY dt.insertDate DESC")
    List<DeviceTokens> findDuplicateTokens(@Param("deviceToken") String deviceToken);
    
    // Deactivate all tokens for an owner (when user/stakeholder is deleted)
    @Modifying
    @Transactional
    @Query("UPDATE DeviceTokens dt SET dt.isActive = false, dt.activeFlag = false, " +
           "dt.updateDate = CURRENT_TIMESTAMP WHERE dt.ownerType = :ownerType " +
           "AND dt.ownerId = :ownerId")
    int deactivateTokensForOwner(@Param("ownerType") NotificationEnums.SubscriberType ownerType,
                                @Param("ownerId") String ownerId);
    
    // Find tokens requiring cleanup (inactive and old)
    @Query("SELECT dt FROM DeviceTokens dt WHERE " +
           "(dt.isActive = false OR dt.lastUsedDate < :cutoffDate) " +
           "AND dt.insertDate < :oldDate")
    List<DeviceTokens> findTokensForCleanup(@Param("cutoffDate") LocalDateTime cutoffDate,
                                           @Param("oldDate") LocalDateTime oldDate);
    
    // ===== ADMIN QUERIES =====
    
    // Get token statistics with owner details
    @Query("SELECT dt.ownerType, dt.deviceType, COUNT(dt), " +
           "MAX(dt.lastUsedDate), MIN(dt.lastUsedDate) " +
           "FROM DeviceTokens dt WHERE dt.isActive = true AND dt.activeFlag = true " +
           "GROUP BY dt.ownerType, dt.deviceType " +
           "ORDER BY dt.ownerType, dt.deviceType")
    List<Object[]> getTokenStatistics();
    
    // Find most active devices (by last used date)
    @Query("SELECT dt FROM DeviceTokens dt WHERE dt.isActive = true AND dt.activeFlag = true " +
           "ORDER BY dt.lastUsedDate DESC")
    List<DeviceTokens> findMostActiveDevices(Pageable pageable);
    
    // Find tokens registered in date range
    @Query("SELECT dt FROM DeviceTokens dt WHERE dt.insertDate BETWEEN :startDate AND :endDate " +
           "AND dt.activeFlag = true ORDER BY dt.insertDate DESC")
    List<DeviceTokens> findTokensRegisteredBetween(@Param("startDate") LocalDateTime startDate,
                                                   @Param("endDate") LocalDateTime endDate);
}