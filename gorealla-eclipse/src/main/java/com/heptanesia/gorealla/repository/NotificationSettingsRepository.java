package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NotificationSettings;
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
public interface NotificationSettingsRepository extends JpaRepository<NotificationSettings, String> {
    
    // ===== BASIC CRUD OPERATIONS =====
    
    // Find by recCode (Primary Key)
    Optional<NotificationSettings> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // Find by user ID and notification type (unique constraint)
    Optional<NotificationSettings> findByUserIdAndNotificationTypeAndActiveFlag(
            String userId, String notificationType, Boolean activeFlag);
    
    // Check if setting exists for user and type
    boolean existsByUserIdAndNotificationTypeAndActiveFlag(
            String userId, String notificationType, Boolean activeFlag);
    
    // ===== USER-SPECIFIC QUERIES =====
    
    // Find all settings for a user
    List<NotificationSettings> findByUserIdAndActiveFlagOrderByNotificationType(
            String userId, Boolean activeFlag);
    
    // Find all settings for a user with pagination
    Page<NotificationSettings> findByUserIdAndActiveFlagOrderByNotificationType(
            String userId, Boolean activeFlag, Pageable pageable);
    
    // Find enabled settings for a user
    List<NotificationSettings> findByUserIdAndEnabledAndActiveFlagOrderByNotificationType(
            String userId, Boolean enabled, Boolean activeFlag);
    
    // ===== NOTIFICATION TYPE QUERIES =====
    
    // Find all users with a specific notification type enabled
    @Query("SELECT ns FROM NotificationSettings ns WHERE " +
           "ns.notificationType = :notificationType " +
           "AND ns.enabled = true " +
           "AND ns.activeFlag = true " +
           "ORDER BY ns.userId")
    List<NotificationSettings> findUsersWithNotificationTypeEnabled(@Param("notificationType") String notificationType);
    
    // Find settings by notification type with pagination
    Page<NotificationSettings> findByNotificationTypeAndActiveFlagOrderByUserId(
            String notificationType, Boolean activeFlag, Pageable pageable);
    
    // ===== CHANNEL-SPECIFIC QUERIES =====
    
    // Find users with email notifications enabled for a type
    @Query("SELECT ns FROM NotificationSettings ns WHERE " +
           "ns.notificationType = :notificationType " +
           "AND ns.enabled = true " +
           "AND ns.emailEnabled = true " +
           "AND ns.activeFlag = true")
    List<NotificationSettings> findUsersWithEmailEnabledForType(@Param("notificationType") String notificationType);
    
    // Find users with SMS notifications enabled for a type
    @Query("SELECT ns FROM NotificationSettings ns WHERE " +
           "ns.notificationType = :notificationType " +
           "AND ns.enabled = true " +
           "AND ns.smsEnabled = true " +
           "AND ns.activeFlag = true")
    List<NotificationSettings> findUsersWithSmsEnabledForType(@Param("notificationType") String notificationType);
    
    // Find users with push notifications enabled for a type
    @Query("SELECT ns FROM NotificationSettings ns WHERE " +
           "ns.notificationType = :notificationType " +
           "AND ns.enabled = true " +
           "AND ns.pushEnabled = true " +
           "AND ns.activeFlag = true")
    List<NotificationSettings> findUsersWithPushEnabledForType(@Param("notificationType") String notificationType);
    
    // ===== BULK OPERATIONS =====
    
    // Update all notification settings for a user (enable/disable)
    @Modifying
    @Transactional
    @Query("UPDATE NotificationSettings ns SET ns.enabled = :enabled, " +
           "ns.updateDate = CURRENT_TIMESTAMP, ns.updateUser = :updateUser " +
           "WHERE ns.userId = :userId AND ns.activeFlag = true")
    int updateAllSettingsForUser(@Param("userId") String userId, 
                                @Param("enabled") Boolean enabled, 
                                @Param("updateUser") String updateUser);
    
    // Update email settings for all notification types for a user
    @Modifying
    @Transactional
    @Query("UPDATE NotificationSettings ns SET ns.emailEnabled = :emailEnabled, " +
           "ns.updateDate = CURRENT_TIMESTAMP, ns.updateUser = :updateUser " +
           "WHERE ns.userId = :userId AND ns.activeFlag = true")
    int updateEmailSettingsForUser(@Param("userId") String userId, 
                                  @Param("emailEnabled") Boolean emailEnabled,
                                  @Param("updateUser") String updateUser);
    
    // Update SMS settings for all notification types for a user
    @Modifying
    @Transactional
    @Query("UPDATE NotificationSettings ns SET ns.smsEnabled = :smsEnabled, " +
           "ns.updateDate = CURRENT_TIMESTAMP, ns.updateUser = :updateUser " +
           "WHERE ns.userId = :userId AND ns.activeFlag = true")
    int updateSmsSettingsForUser(@Param("userId") String userId, 
                                @Param("smsEnabled") Boolean smsEnabled,
                                @Param("updateUser") String updateUser);
    
    // Update push settings for all notification types for a user
    @Modifying
    @Transactional
    @Query("UPDATE NotificationSettings ns SET ns.pushEnabled = :pushEnabled, " +
           "ns.updateDate = CURRENT_TIMESTAMP, ns.updateUser = :updateUser " +
           "WHERE ns.userId = :userId AND ns.activeFlag = true")
    int updatePushSettingsForUser(@Param("userId") String userId, 
                                 @Param("pushEnabled") Boolean pushEnabled,
                                 @Param("updateUser") String updateUser);
    
    // ===== STATISTICS AND REPORTING =====
    
    // Count settings by status
    long countByEnabledAndActiveFlag(Boolean enabled, Boolean activeFlag);
    long countByEmailEnabledAndActiveFlag(Boolean emailEnabled, Boolean activeFlag);
    long countBySmsEnabledAndActiveFlag(Boolean smsEnabled, Boolean activeFlag);
    long countByPushEnabledAndActiveFlag(Boolean pushEnabled, Boolean activeFlag);
    
    // Count settings for a specific notification type
    long countByNotificationTypeAndEnabledAndActiveFlag(String notificationType, Boolean enabled, Boolean activeFlag);
    
    // Find recently created settings
    @Query("SELECT ns FROM NotificationSettings ns WHERE " +
           "ns.insertDate >= :fromDate " +
           "AND ns.activeFlag = true " +
           "ORDER BY ns.insertDate DESC")
    List<NotificationSettings> findRecentlyCreated(@Param("fromDate") LocalDateTime fromDate);
    
    // Find recently updated settings
    @Query("SELECT ns FROM NotificationSettings ns WHERE " +
           "ns.updateDate >= :fromDate " +
           "AND ns.activeFlag = true " +
           "ORDER BY ns.updateDate DESC")
    List<NotificationSettings> findRecentlyUpdated(@Param("fromDate") LocalDateTime fromDate);
    
    // Find all distinct notification types
    @Query("SELECT DISTINCT ns.notificationType FROM NotificationSettings ns WHERE ns.activeFlag = true")
    List<String> findDistinctNotificationTypes();
    
    // Count total active settings
    long countByActiveFlag(Boolean activeFlag);
}