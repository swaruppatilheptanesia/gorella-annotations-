package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.UserDeviceTokens;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserDeviceTokensRepository extends JpaRepository<UserDeviceTokens, String> {
    
    /**
     * Find device token by user ID and token
     */
    Optional<UserDeviceTokens> findByUserIdAndDeviceTokenAndActiveFlag(
            String userId, String deviceToken, Boolean activeFlag);
    
    /**
     * Find all active device tokens for user
     */
    List<UserDeviceTokens> findByUserIdAndActiveFlagOrderByLastUsedDesc(
            String userId, Boolean activeFlag);
    
    /**
     * Find device token by token value
     */
    Optional<UserDeviceTokens> findByDeviceTokenAndActiveFlag(
            String deviceToken, Boolean activeFlag);
    
    /**
     * Find all device tokens for user by device type
     */
    List<UserDeviceTokens> findByUserIdAndDeviceTypeAndActiveFlag(
            String userId, String deviceType, Boolean activeFlag);
    
    /**
     * Count active device tokens for user
     */
    Long countByUserIdAndActiveFlag(String userId, Boolean activeFlag);
    
    /**
     * Find expired or unused device tokens
     */
    @Query("SELECT udt FROM UserDeviceTokens udt WHERE udt.activeFlag = true " +
           "AND udt.lastUsed < :cutoffDate")
    List<UserDeviceTokens> findExpiredTokens(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * Find all device tokens by user IDs
     */
    @Query("SELECT udt FROM UserDeviceTokens udt WHERE udt.userId IN :userIds " +
           "AND udt.activeFlag = true ORDER BY udt.lastUsed DESC")
    List<UserDeviceTokens> findByUserIdsAndActiveFlag(@Param("userIds") List<String> userIds);
    
    /**
     * Find device tokens registered after a certain date
     */
    List<UserDeviceTokens> findByRegisteredDateAfterAndActiveFlag(
            LocalDateTime date, Boolean activeFlag);
    
    /**
     * Find device tokens by device type
     */
    List<UserDeviceTokens> findByDeviceTypeAndActiveFlag(
            String deviceType, Boolean activeFlag);
    
    /**
     * Delete expired tokens
     */
    @Query("UPDATE UserDeviceTokens udt SET udt.activeFlag = false, " +
           "udt.updateDate = CURRENT_TIMESTAMP, udt.updateUser = 'SYSTEM' " +
           "WHERE udt.activeFlag = true AND udt.lastUsed < :cutoffDate")
    void deactivateExpiredTokens(@Param("cutoffDate") LocalDateTime cutoffDate);
}