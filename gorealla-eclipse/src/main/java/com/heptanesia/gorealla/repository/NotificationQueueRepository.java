package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NotificationQueue;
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
public interface NotificationQueueRepository extends JpaRepository<NotificationQueue, String> {
	
	// Add these methods to NotificationQueueRepository.java

	// ===== CHANNEL-AWARE QUERIES =====

	// Find notifications by multiple channels and recipient
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.notificationChannel IN :channels AND nq.recipientId = :recipientId AND nq.activeFlag = true " +
	       "ORDER BY nq.insertDate DESC")
	Page<NotificationQueue> findByChannelsAndRecipientIdAndActiveFlag(
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels,
	    @Param("recipientId") String recipientId, Pageable pageable);

	// Find unread notifications by multiple channels and recipient
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.notificationChannel IN :channels AND nq.recipientId = :recipientId AND " +
	       "nq.isRead = :isRead AND nq.activeFlag = true")
	List<NotificationQueue> findByChannelsAndRecipientIdAndIsReadAndActiveFlag(
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels,
	    @Param("recipientId") String recipientId, @Param("isRead") Boolean isRead);

	// Find recent notifications by multiple channels for recipient
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.notificationChannel IN :channels AND nq.recipientId = :recipientId AND nq.activeFlag = true " +
	       "ORDER BY nq.insertDate DESC")
	List<NotificationQueue> findRecentNotificationsByChannelsForRecipient(
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels,
	    @Param("recipientId") String recipientId, Pageable pageable);

	// Count unread notifications by multiple channels for recipient
	@Query("SELECT COUNT(nq) FROM NotificationQueue nq WHERE " +
	       "nq.notificationChannel IN :channels AND nq.recipientId = :recipientId AND " +
	       "nq.isRead = false AND nq.activeFlag = true")
	long countUnreadByChannelsAndRecipientId(
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels,
	    @Param("recipientId") String recipientId);

	// ===== ADMIN CHANNEL QUERIES =====

	// Find all notifications by multiple channels (admin)
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.notificationChannel IN :channels AND nq.activeFlag = true " +
	       "ORDER BY nq.insertDate DESC")
	Page<NotificationQueue> findByChannelsAndActiveFlag(
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels, Pageable pageable);

	// Find notifications by multiple channels and status (admin)
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.notificationChannel IN :channels AND nq.status = :status AND nq.activeFlag = true " +
	       "ORDER BY nq.insertDate DESC")
	Page<NotificationQueue> findByChannelsAndStatusAndActiveFlag(
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels,
	    @Param("status") NotificationEnums.NotificationStatus status, Pageable pageable);

	// Find user notifications by multiple channels (admin)
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.notificationChannel IN :channels AND nq.recipientId = :userId AND nq.activeFlag = true " +
	       "ORDER BY nq.insertDate DESC")
	Page<NotificationQueue> findByChannelsAndUserIdAndActiveFlag(
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels,
	    @Param("userId") String userId, Pageable pageable);

	// Search notifications by multiple channels (admin)
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.notificationChannel IN :channels AND " +
	       "(LOWER(nq.notificationTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	       "LOWER(nq.notificationContent) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
	       "AND nq.activeFlag = true ORDER BY nq.insertDate DESC")
	Page<NotificationQueue> searchNotificationsByChannels(
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels,
	    @Param("searchTerm") String searchTerm, Pageable pageable);

	// Find notifications in date range by multiple channels (admin)
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.notificationChannel IN :channels AND " +
	       "nq.insertDate BETWEEN :startDate AND :endDate AND nq.activeFlag = true " +
	       "ORDER BY nq.insertDate DESC")
	List<NotificationQueue> findNotificationsByChannelsInDateRange(
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels,
	    @Param("startDate") LocalDateTime startDate,
	    @Param("endDate") LocalDateTime endDate);

	// ===== BULK OPERATIONS FOR RELATED NOTIFICATIONS =====

	// Find related notifications across all channels
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.sourceId = :sourceId AND nq.recipientId = :recipientId AND " +
	       "nq.notificationTitle = :title AND nq.activeFlag = true")
	List<NotificationQueue> findRelatedNotifications(
	    @Param("sourceId") String sourceId,
	    @Param("recipientId") String recipientId, 
	    @Param("title") String title);

	// Find related notifications across specific channels
	@Query("SELECT nq FROM NotificationQueue nq WHERE " +
	       "nq.sourceId = :sourceId AND nq.recipientId = :recipientId AND " +
	       "nq.notificationTitle = :title AND nq.notificationChannel IN :channels AND nq.activeFlag = true")
	List<NotificationQueue> findRelatedNotificationsByChannels(
	    @Param("sourceId") String sourceId,
	    @Param("recipientId") String recipientId, 
	    @Param("title") String title,
	    @Param("channels") List<NotificationEnums.NotificationChannel> channels);

	// Mark related notifications as read across all channels
	@Modifying
	@Transactional
	@Query("UPDATE NotificationQueue nq SET nq.isRead = true, nq.readTime = CURRENT_TIMESTAMP, " +
	       "nq.updateDate = CURRENT_TIMESTAMP WHERE nq.sourceId = :sourceId AND " +
	       "nq.recipientId = :recipientId AND nq.notificationTitle = :title AND nq.activeFlag = true")
	int markRelatedNotificationsAsRead(@Param("sourceId") String sourceId,
	                                  @Param("recipientId") String recipientId,
	                                  @Param("title") String title);

	// Mark related notifications as read across specific channels
	@Modifying
	@Transactional
	@Query("UPDATE NotificationQueue nq SET nq.isRead = true, nq.readTime = CURRENT_TIMESTAMP, " +
	       "nq.updateDate = CURRENT_TIMESTAMP WHERE nq.sourceId = :sourceId AND " +
	       "nq.recipientId = :recipientId AND nq.notificationTitle = :title AND " +
	       "nq.notificationChannel IN :channels AND nq.activeFlag = true")
	int markRelatedNotificationsAsReadByChannels(@Param("sourceId") String sourceId,
	                                            @Param("recipientId") String recipientId,
	                                            @Param("title") String title,
	                                            @Param("channels") List<NotificationEnums.NotificationChannel> channels);

	// Mark related notifications as clicked across all channels
	@Modifying
	@Transactional
	@Query("UPDATE NotificationQueue nq SET nq.clickedTime = CURRENT_TIMESTAMP, " +
	       "nq.updateDate = CURRENT_TIMESTAMP WHERE nq.sourceId = :sourceId AND " +
	       "nq.recipientId = :recipientId AND nq.notificationTitle = :title AND nq.activeFlag = true")
	int markRelatedNotificationsAsClicked(@Param("sourceId") String sourceId,
	                                     @Param("recipientId") String recipientId,
	                                     @Param("title") String title);

	// Mark all notifications as read for user across specific channels
	@Modifying
	@Transactional
	@Query("UPDATE NotificationQueue nq SET nq.isRead = true, nq.readTime = CURRENT_TIMESTAMP, " +
	       "nq.updateDate = CURRENT_TIMESTAMP WHERE nq.recipientId = :recipientId AND " +
	       "nq.notificationChannel IN :channels AND nq.isRead = false AND nq.activeFlag = true")
	int markAllAsReadByChannelsAndRecipient(@Param("recipientId") String recipientId,
	                                       @Param("channels") List<NotificationEnums.NotificationChannel> channels);
    
    // ===== QUEUE PROCESSING =====
    
    // Find pending notifications ready to be sent
    @Query("SELECT nq FROM NotificationQueue nq WHERE nq.status = 'Pending' " +
           "AND nq.scheduledSendTime <= CURRENT_TIMESTAMP " +
           "AND (nq.expiryTime IS NULL OR nq.expiryTime > CURRENT_TIMESTAMP) " +
           "AND nq.activeFlag = true " +
           "ORDER BY nq.notificationPriority DESC, nq.scheduledSendTime ASC")
    List<NotificationQueue> findPendingNotificationsReadyToSend(Pageable pageable);
    
    // Find failed notifications that can be retried
    @Query("SELECT nq FROM NotificationQueue nq WHERE nq.status = 'Failed' " +
           "AND nq.attemptCount < nq.maxAttempts " +
           "AND (nq.expiryTime IS NULL OR nq.expiryTime > CURRENT_TIMESTAMP) " +
           "AND nq.activeFlag = true " +
           "ORDER BY nq.notificationPriority DESC, nq.insertDate ASC")
    List<NotificationQueue> findFailedNotificationsForRetry(Pageable pageable);
    
    // Find notifications by status
    List<NotificationQueue> findByActiveFlag(Boolean activeFlag);
    
    Page<NotificationQueue> findByActiveFlag(Boolean activeFlag, Pageable page);
    
    // Find notifications by status
    List<NotificationQueue> findByStatusAndActiveFlag(
        NotificationEnums.NotificationStatus status, Boolean activeFlag);
    
    // Find notifications by status with pagination
    Page<NotificationQueue> findByStatusAndActiveFlag(
        NotificationEnums.NotificationStatus status, Boolean activeFlag, Pageable pageable);
    
    // ===== RECIPIENT QUERIES =====
    
    // HITS 20250827
    // removed recipientType from all methods
    // Find notifications for a specific recipient
    // NotificationEnums.SubscriberType recipientType (the first parameter (recipientType) e.g. original method findByRecipientTypeAndRecipientIdAndActiveFlag
    List<NotificationQueue> findByRecipientIdAndActiveFlag(
        String recipientId, Boolean activeFlag);
    
    // Find unread notifications for a recipient
    List<NotificationQueue> findByRecipientIdAndIsReadAndActiveFlag(
        String recipientId, Boolean isRead, Boolean activeFlag);
    
 // Find notifications for recipient with pagination
    Page<NotificationQueue> findByRecipientIdAndActiveFlag(
        String recipientId, Boolean activeFlag, Pageable pageable);
    
    // Find notifications for notificaton channel, recipient with pagination
    Page<NotificationQueue> findByNotificationChannelAndRecipientIdAndActiveFlag(
        String notificationChannel, String recipientId, Boolean activeFlag, Pageable pageable);
    
    // Find recent notifications for recipient
    @Query("SELECT nq FROM NotificationQueue nq WHERE " +
           "nq.recipientId = :recipientId AND nq.activeFlag = true " +
           "ORDER BY nq.insertDate DESC")
    List<NotificationQueue> findRecentNotificationsForRecipient(@Param("recipientId") String recipientId,
                                                               Pageable pageable);
    
    // ===== CHANNEL AND PRIORITY QUERIES =====
    
    // Find notifications by channel
    List<NotificationQueue> findByNotificationChannelAndStatusAndActiveFlag(
        NotificationEnums.NotificationChannel channel, NotificationEnums.NotificationStatus status, Boolean activeFlag);
    
    Page<NotificationQueue> findByNotificationChannelAndStatusAndActiveFlag(
            NotificationEnums.NotificationChannel channel, NotificationEnums.NotificationStatus status, Boolean activeFlag, Pageable page);
    
    // Find high priority pending notifications
    @Query("SELECT nq FROM NotificationQueue nq WHERE nq.notificationPriority IN ('High', 'Urgent') " +
           "AND nq.status = 'Pending' AND nq.activeFlag = true " +
           "ORDER BY nq.notificationPriority DESC, nq.scheduledSendTime ASC")
    List<NotificationQueue> findHighPriorityPendingNotifications();
    
    // Find notifications by priority and status
    List<NotificationQueue> findByNotificationPriorityAndStatusAndActiveFlag(
        NotificationEnums.NotificationPriority priority, NotificationEnums.NotificationStatus status, Boolean activeFlag);
    
    // ===== BATCH OPERATIONS =====
    
    // Find notifications by batch ID
    List<NotificationQueue> findByBatchIdAndActiveFlag(String batchId, Boolean activeFlag);
    
    // Find batched notifications ready to send
    @Query("SELECT nq FROM NotificationQueue nq WHERE nq.isBatched = true " +
           "AND nq.status = 'Pending' AND nq.scheduledSendTime <= CURRENT_TIMESTAMP " +
           "AND nq.activeFlag = true " +
           "ORDER BY nq.batchId, nq.notificationPriority DESC")
    List<NotificationQueue> findBatchedNotificationsReadyToSend();
    
    // Count notifications in batch
    @Query("SELECT COUNT(nq) FROM NotificationQueue nq WHERE nq.batchId = :batchId " +
           "AND nq.activeFlag = true")
    long countNotificationsInBatch(@Param("batchId") String batchId);
    
    // ===== UPDATE OPERATIONS =====
    
    // Mark notification as sent
    @Modifying
    @Transactional
    @Query("UPDATE NotificationQueue nq SET nq.status = 'Sent', nq.actualSendTime = CURRENT_TIMESTAMP, " +
           "nq.updateDate = CURRENT_TIMESTAMP WHERE nq.recCode = :notificationId")
    int markAsSent(@Param("notificationId") String notificationId);
    
    // Mark notification as failed
    @Modifying
    @Transactional
    @Query("UPDATE NotificationQueue nq SET nq.status = 'Failed', nq.attemptCount = nq.attemptCount + 1, " +
           "nq.errorMessage = :errorMessage, nq.updateDate = CURRENT_TIMESTAMP " +
           "WHERE nq.recCode = :notificationId")
    int markAsFailed(@Param("notificationId") String notificationId, @Param("errorMessage") String errorMessage);
    
    // Mark notification as read
    @Modifying
    @Transactional
    @Query("UPDATE NotificationQueue nq SET nq.isRead = true, nq.readTime = CURRENT_TIMESTAMP, " +
           "nq.updateDate = CURRENT_TIMESTAMP WHERE nq.recCode = :notificationId")
    int markAsRead(@Param("notificationId") String notificationId);
    
    // Mark notification as clicked
    @Modifying
    @Transactional
    @Query("UPDATE NotificationQueue nq SET nq.clickedTime = CURRENT_TIMESTAMP, " +
           "nq.updateDate = CURRENT_TIMESTAMP WHERE nq.recCode = :notificationId")
    int markAsClicked(@Param("notificationId") String notificationId);
    
    // Increment attempt count
    @Modifying
    @Transactional
    @Query("UPDATE NotificationQueue nq SET nq.attemptCount = nq.attemptCount + 1, " +
           "nq.updateDate = CURRENT_TIMESTAMP WHERE nq.recCode = :notificationId")
    int incrementAttemptCount(@Param("notificationId") String notificationId);
    
    // ===== EXPIRY AND CLEANUP =====
    
    // Find expired notifications
    @Query("SELECT nq FROM NotificationQueue nq WHERE nq.expiryTime IS NOT NULL " +
           "AND nq.expiryTime <= CURRENT_TIMESTAMP AND nq.status != 'Expired' " +
           "AND nq.activeFlag = true")
    List<NotificationQueue> findExpiredNotifications();
    
    // Mark expired notifications
    @Modifying
    @Transactional
    @Query("UPDATE NotificationQueue nq SET nq.status = 'Expired', nq.updateDate = CURRENT_TIMESTAMP " +
           "WHERE nq.expiryTime IS NOT NULL AND nq.expiryTime <= CURRENT_TIMESTAMP " +
           "AND nq.status = 'Pending'")
    int markExpiredNotifications();
    
    // Find notifications older than specified date
    @Query("SELECT nq FROM NotificationQueue nq WHERE nq.insertDate < :cutoffDate " +
           "AND nq.status IN ('Sent', 'Failed', 'Expired') AND nq.activeFlag = true")
    List<NotificationQueue> findOldNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // ===== STATISTICS =====
    
    // Count notifications by status
    @Query("SELECT nq.status, COUNT(nq) FROM NotificationQueue nq " +
           "WHERE nq.activeFlag = true GROUP BY nq.status")
    List<Object[]> countNotificationsByStatus();
    
    // Count notifications by channel
    @Query("SELECT nq.notificationChannel, COUNT(nq) FROM NotificationQueue nq " +
           "WHERE nq.activeFlag = true GROUP BY nq.notificationChannel")
    List<Object[]> countNotificationsByChannel();
    
    // Count notifications by recipient type
    @Query("SELECT nq.recipientType, COUNT(nq) FROM NotificationQueue nq " +
           "WHERE nq.activeFlag = true GROUP BY nq.recipientType")
    List<Object[]> countNotificationsByRecipientType();
    
    // Get daily notification stats
    @Query("SELECT DATE(nq.insertDate), nq.status, COUNT(nq) FROM NotificationQueue nq " +
           "WHERE nq.insertDate >= :startDate AND nq.activeFlag = true " +
           "GROUP BY DATE(nq.insertDate), nq.status " +
           "ORDER BY DATE(nq.insertDate) DESC")
    List<Object[]> getDailyNotificationStats(@Param("startDate") LocalDateTime startDate);
    
    // ===== SEARCH AND FILTER =====
    
    // Search notifications by title or content
    @Query("SELECT nq FROM NotificationQueue nq WHERE " +
           "(LOWER(nq.notificationTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(nq.notificationContent) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND nq.activeFlag = true ORDER BY nq.insertDate DESC")
    List<NotificationQueue> searchNotifications(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    // Find notifications by source type and ID
    List<NotificationQueue> findBySourceTypeAndSourceIdAndActiveFlag(
        NotificationEnums.NotificationSourceType sourceType, String sourceId, Boolean activeFlag);
    
    // Find notifications created in date range
    @Query("SELECT nq FROM NotificationQueue nq WHERE nq.insertDate BETWEEN :startDate AND :endDate " +
           "AND nq.activeFlag = true ORDER BY nq.insertDate DESC")
    List<NotificationQueue> findNotificationsCreatedBetween(@Param("startDate") LocalDateTime startDate,
                                                            @Param("endDate") LocalDateTime endDate);
    
    // Find notifications sent in date range
    @Query("SELECT nq FROM NotificationQueue nq WHERE nq.actualSendTime BETWEEN :startDate AND :endDate " +
           "AND nq.status = 'Sent' AND nq.activeFlag = true ORDER BY nq.actualSendTime DESC")
    List<NotificationQueue> findNotificationsSentBetween(@Param("startDate") LocalDateTime startDate,
                                                         @Param("endDate") LocalDateTime endDate);
    
    // ===== PERFORMANCE QUERIES =====
    
    // Find most failed notification types
    @Query("SELECT nq.sourceType, COUNT(nq) as failureCount FROM NotificationQueue nq " +
           "WHERE nq.status = 'Failed' AND nq.activeFlag = true " +
           "GROUP BY nq.sourceType ORDER BY failureCount DESC")
    List<Object[]> findMostFailedNotificationTypes();
    
    // Find average delivery time by channel
    @Query("SELECT nq.notificationChannel, " +
           "AVG(TIMESTAMPDIFF(SECOND, nq.scheduledSendTime, nq.actualSendTime)) as avgDeliverySeconds " +
           "FROM NotificationQueue nq WHERE nq.status = 'Sent' " +
           "AND nq.actualSendTime IS NOT NULL AND nq.activeFlag = true " +
           "GROUP BY nq.notificationChannel")
    List<Object[]> getAverageDeliveryTimeByChannel();
    
    // Find recipients with most notifications
    @Query("SELECT nq.recipientType, nq.recipientId, COUNT(nq) as notificationCount " +
           "FROM NotificationQueue nq WHERE nq.activeFlag = true " +
           "GROUP BY nq.recipientType, nq.recipientId ORDER BY notificationCount DESC")
    List<Object[]> findRecipientsWithMostNotifications(Pageable pageable);
    
    // ===== ADMIN QUERIES =====
    
    // Get queue health metrics
    @Query("SELECT " +
           "COUNT(CASE WHEN nq.status = 'Pending' THEN 1 END) as pendingCount, " +
           "COUNT(CASE WHEN nq.status = 'Sent' THEN 1 END) as sentCount, " +
           "COUNT(CASE WHEN nq.status = 'Failed' THEN 1 END) as failedCount, " +
           "COUNT(CASE WHEN nq.status = 'Expired' THEN 1 END) as expiredCount, " +
           "AVG(nq.attemptCount) as avgAttempts " +
           "FROM NotificationQueue nq WHERE nq.activeFlag = true")
    List<Object[]> getQueueHealthMetrics();
    
    // Find stuck notifications (pending for too long)
    @Query("SELECT nq FROM NotificationQueue nq WHERE nq.status = 'Pending' " +
           "AND nq.scheduledSendTime < :cutoffTime AND nq.activeFlag = true " +
           "ORDER BY nq.scheduledSendTime ASC")
    List<NotificationQueue> findStuckNotifications(@Param("cutoffTime") LocalDateTime cutoffTime);
}