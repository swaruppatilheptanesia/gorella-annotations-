package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.Notifications;
import com.heptanesia.gorealla.model.Notifications.NotificationStatus;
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

@Repository
public interface NotificationsRepository extends JpaRepository<Notifications, String> {
    
    // ===== SCHEDULER REQUIRED METHODS =====
    
    // Find notifications scheduled for sending (used by scheduler)
    List<Notifications> findByStatusAndScheduledTimeBeforeAndActiveFlag(
        NotificationStatus status, LocalDateTime scheduledTime, Boolean activeFlag);
    
    // Find failed notifications eligible for retry (used by scheduler)
    @Query("SELECT n FROM Notifications n WHERE n.status = 'FAILED' " +
           "AND n.retryCount < n.maxRetryAttempts " +
           "AND n.insertDate <= :cutoffTime AND n.activeFlag = true " +
           "ORDER BY n.notificationPriority DESC, n.insertDate ASC")
    List<Notifications> findFailedNotificationsForRetry(@Param("cutoffTime") LocalDateTime cutoffTime, 
                                                        @Param("maxRetryAttempts") Integer maxRetryAttempts);
    
    // Count notifications by status (used by scheduler health check)
    Long countByStatusAndActiveFlag(NotificationStatus status, Boolean activeFlag);
    
    // Count notifications by status in date range (used by scheduler reports)
    Long countByStatusAndInsertDateBetween(NotificationStatus status, 
                                          LocalDateTime startDate, LocalDateTime endDate);
    
    // ===== BASIC NOTIFICATION QUERIES =====
    
    // Find notifications by status
    List<Notifications> findByStatusAndActiveFlag(NotificationStatus status, Boolean activeFlag);
    
    // Find notifications by recipient
    List<Notifications> findByRecipientTypeAndRecipientIdAndActiveFlag(
        NotificationEnums.SubscriberType recipientType, String recipientId, Boolean activeFlag);
    
    // Find notifications by recipient with pagination
    Page<Notifications> findByRecipientTypeAndRecipientIdAndActiveFlag(
        NotificationEnums.SubscriberType recipientType, String recipientId, Boolean activeFlag, Pageable pageable);
    
    // Find unread notifications for recipient
    List<Notifications> findByRecipientTypeAndRecipientIdAndIsReadAndActiveFlag(
        NotificationEnums.SubscriberType recipientType, String recipientId, Boolean isRead, Boolean activeFlag);
    
    // ===== STATUS MANAGEMENT =====
    
    // Update notification status
    @Modifying
    @Transactional
    @Query("UPDATE Notifications n SET n.status = :status, n.updateDate = CURRENT_TIMESTAMP " +
           "WHERE n.recCode = :notificationId")
    int updateNotificationStatus(@Param("notificationId") String notificationId, 
                                @Param("status") NotificationStatus status);
    
    // Mark notification as sent
    @Modifying
    @Transactional
    @Query("UPDATE Notifications n SET n.status = 'SENT', n.sentTime = CURRENT_TIMESTAMP, " +
           "n.updateDate = CURRENT_TIMESTAMP WHERE n.recCode = :notificationId")
    int markAsSent(@Param("notificationId") String notificationId);
    
    // Mark notification as failed
    @Modifying
    @Transactional
    @Query("UPDATE Notifications n SET n.status = 'FAILED', n.retryCount = n.retryCount + 1, " +
           "n.errorMessage = :errorMessage, n.updateDate = CURRENT_TIMESTAMP " +
           "WHERE n.recCode = :notificationId")
    int markAsFailed(@Param("notificationId") String notificationId, @Param("errorMessage") String errorMessage);
    
    // Mark notification as read
    @Modifying
    @Transactional
    @Query("UPDATE Notifications n SET n.isRead = true, n.readTime = CURRENT_TIMESTAMP, " +
           "n.updateDate = CURRENT_TIMESTAMP WHERE n.recCode = :notificationId")
    int markAsRead(@Param("notificationId") String notificationId);
    
    // ===== SCHEDULED NOTIFICATIONS =====
    
    // Find notifications scheduled for future delivery
    @Query("SELECT n FROM Notifications n WHERE n.status = 'SCHEDULED' " +
           "AND n.scheduledTime > CURRENT_TIMESTAMP AND n.activeFlag = true " +
           "ORDER BY n.scheduledTime ASC")
    List<Notifications> findFutureScheduledNotifications();
    
    // Find overdue scheduled notifications
    @Query("SELECT n FROM Notifications n WHERE n.status = 'SCHEDULED' " +
           "AND n.scheduledTime <= CURRENT_TIMESTAMP AND n.activeFlag = true " +
           "ORDER BY n.notificationPriority DESC, n.scheduledTime ASC")
    List<Notifications> findOverdueScheduledNotifications();
    
    // ===== EXPIRED NOTIFICATIONS =====
    
    // Find expired notifications
    @Query("SELECT n FROM Notifications n WHERE n.expiryTime IS NOT NULL " +
           "AND n.expiryTime <= CURRENT_TIMESTAMP AND n.status != 'EXPIRED' " +
           "AND n.activeFlag = true")
    List<Notifications> findExpiredNotifications();
    
    // Mark expired notifications
    @Modifying
    @Transactional
    @Query("UPDATE Notifications n SET n.status = 'EXPIRED', n.updateDate = CURRENT_TIMESTAMP " +
           "WHERE n.expiryTime IS NOT NULL AND n.expiryTime <= CURRENT_TIMESTAMP " +
           "AND n.status IN ('PENDING', 'SCHEDULED')")
    int markExpiredNotifications();
    
    // ===== CLEANUP OPERATIONS =====
    
    // Find old notifications for cleanup
    @Query("SELECT n FROM Notifications n WHERE n.insertDate < :cutoffDate " +
           "AND n.status IN ('SENT', 'FAILED', 'EXPIRED') AND n.activeFlag = true")
    List<Notifications> findOldNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Soft delete old notifications
    @Modifying
    @Transactional
    @Query("UPDATE Notifications n SET n.activeFlag = false, n.updateDate = CURRENT_TIMESTAMP " +
           "WHERE n.insertDate < :cutoffDate AND n.status IN ('SENT', 'FAILED', 'EXPIRED')")
    int softDeleteOldNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Hard delete very old notifications
    @Modifying
    @Transactional
    @Query("DELETE FROM Notifications n WHERE n.insertDate < :cutoffDate " +
           "AND n.activeFlag = false")
    int hardDeleteVeryOldNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // ===== CHANNEL AND PRIORITY =====
    
    // Find notifications by channel
    List<Notifications> findByNotificationChannelAndStatusAndActiveFlag(
        NotificationEnums.NotificationChannel channel, NotificationStatus status, Boolean activeFlag);
    
    // Find high priority notifications
    @Query("SELECT n FROM Notifications n WHERE n.notificationPriority IN ('High', 'Urgent') " +
           "AND n.status = 'PENDING' AND n.activeFlag = true " +
           "ORDER BY n.notificationPriority DESC, n.scheduledTime ASC")
    List<Notifications> findHighPriorityNotifications();
    
    // ===== STATISTICS =====
    
    // Count notifications by status
    @Query("SELECT n.status, COUNT(n) FROM Notifications n " +
           "WHERE n.activeFlag = true GROUP BY n.status")
    List<Object[]> countNotificationsByStatus();
    
    // Count notifications by channel
    @Query("SELECT n.notificationChannel, COUNT(n) FROM Notifications n " +
           "WHERE n.activeFlag = true GROUP BY n.notificationChannel")
    List<Object[]> countNotificationsByChannel();
    
    // Count notifications by recipient type
    @Query("SELECT n.recipientType, COUNT(n) FROM Notifications n " +
           "WHERE n.activeFlag = true GROUP BY n.recipientType")
    List<Object[]> countNotificationsByRecipientType();
    
    // Get daily notification stats
    @Query("SELECT DATE(n.insertDate), n.status, COUNT(n) FROM Notifications n " +
           "WHERE n.insertDate >= :startDate AND n.activeFlag = true " +
           "GROUP BY DATE(n.insertDate), n.status " +
           "ORDER BY DATE(n.insertDate) DESC")
    List<Object[]> getDailyNotificationStats(@Param("startDate") LocalDateTime startDate);
    
    // ===== PERFORMANCE QUERIES =====
    
    // Find delivery performance by channel
    @Query("SELECT n.notificationChannel, " +
           "AVG(TIMESTAMPDIFF(SECOND, n.scheduledTime, n.sentTime)) as avgDeliverySeconds " +
           "FROM Notifications n WHERE n.status = 'SENT' " +
           "AND n.sentTime IS NOT NULL AND n.activeFlag = true " +
           "GROUP BY n.notificationChannel")
    List<Object[]> getDeliveryPerformanceByChannel();
    
    // Find most failed notification sources
    @Query("SELECT n.sourceType, COUNT(n) as failureCount FROM Notifications n " +
           "WHERE n.status = 'FAILED' AND n.activeFlag = true " +
           "GROUP BY n.sourceType ORDER BY failureCount DESC")
    List<Object[]> getMostFailedNotificationSources();
    
    // ===== SEARCH =====
    
    // Search notifications by title or content
    @Query("SELECT n FROM Notifications n WHERE " +
           "(LOWER(n.notificationTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(n.notificationContent) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND n.activeFlag = true ORDER BY n.insertDate DESC")
    List<Notifications> searchNotifications(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    // Find notifications by source
    List<Notifications> findBySourceTypeAndSourceIdAndActiveFlag(
        NotificationEnums.NotificationSourceType sourceType, String sourceId, Boolean activeFlag);
    
    // Find notifications in date range
    @Query("SELECT n FROM Notifications n WHERE n.insertDate BETWEEN :startDate AND :endDate " +
           "AND n.activeFlag = true ORDER BY n.insertDate DESC")
    List<Notifications> findNotificationsInDateRange(@Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate);
    
    // ===== TEMPLATE USAGE =====
    
    // Find notifications by template
    List<Notifications> findByTemplateIdAndActiveFlag(String templateId, Boolean activeFlag);
    
    // Count notifications by template
    @Query("SELECT n.templateId, COUNT(n) FROM Notifications n " +
           "WHERE n.templateId IS NOT NULL AND n.activeFlag = true " +
           "GROUP BY n.templateId ORDER BY COUNT(n) DESC")
    List<Object[]> countNotificationsByTemplate();
    
    // ===== ADMIN QUERIES =====
    
    // Get system health metrics
    @Query("SELECT " +
           "COUNT(CASE WHEN n.status = 'PENDING' THEN 1 END) as pendingCount, " +
           "COUNT(CASE WHEN n.status = 'SCHEDULED' THEN 1 END) as scheduledCount, " +
           "COUNT(CASE WHEN n.status = 'SENT' THEN 1 END) as sentCount, " +
           "COUNT(CASE WHEN n.status = 'FAILED' THEN 1 END) as failedCount, " +
           "AVG(n.retryCount) as avgRetryCount " +
           "FROM Notifications n WHERE n.activeFlag = true")
    List<Object[]> getSystemHealthMetrics();
    
    // Find stuck notifications (pending too long)
    @Query("SELECT n FROM Notifications n WHERE n.status = 'PENDING' " +
           "AND n.scheduledTime < :cutoffTime AND n.activeFlag = true " +
           "ORDER BY n.scheduledTime ASC")
    List<Notifications> findStuckNotifications(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    // Find recipients with most notifications
    @Query("SELECT n.recipientType, n.recipientId, COUNT(n) as notificationCount " +
           "FROM Notifications n WHERE n.activeFlag = true " +
           "GROUP BY n.recipientType, n.recipientId ORDER BY notificationCount DESC")
    List<Object[]> findRecipientsWithMostNotifications(Pageable pageable);
}