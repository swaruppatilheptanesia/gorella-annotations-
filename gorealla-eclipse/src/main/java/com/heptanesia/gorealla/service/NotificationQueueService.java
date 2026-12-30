package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.notification.NotificationQueueDTO;
import com.heptanesia.gorealla.model.NotificationEnums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface NotificationQueueService {
    
    // ===== USER NOTIFICATION OPERATIONS =====
    
    /**
     * Get current user's notifications with pagination
     */
    Page<NotificationQueueDTO> getCurrentUserNotifications(String channel, Pageable pageable);
    
    Page<NotificationQueueDTO> getCurrentUserNotifications(Pageable pageable);
    
    /**
     * Get current user's unread notifications
     */
    List<NotificationQueueDTO> getCurrentUserUnreadNotifications(String channels);
    
    List<NotificationQueueDTO> getCurrentUserUnreadNotifications();
    
    /**
     * Get unread notification count for current user
     */
    long getCurrentUserUnreadCount(String channels);
    
    long getCurrentUserUnreadCount();
    
    /**
     * Mark notification as read for current user
     */
    boolean markAsRead(String notificationId, String channels);
    
    boolean markAsRead(String notificationId);
    
    /**
     * Mark all notifications as read for current user
     */
    int markAllAsRead(String channels);
    
    int markAllAsRead();
    
    /**
     * Mark notification as clicked
     */
    boolean markAsClicked(String notificationId);
    
    /**
     * Delete notification (soft delete for current user)
     */
    boolean deleteNotification(String notificationId);
    
    /**
     * Get notification by ID (only if belongs to current user)
     */
    NotificationQueueDTO getNotificationById(String notificationId);
    
    // ===== ADMIN OPERATIONS =====
    
    /**
     * Get all notifications with pagination (Admin only)
     */
    
    Page<NotificationQueueDTO> getAllNotifications(String channels, Pageable pageable);
    
    Page<NotificationQueueDTO> getAllNotifications(Pageable pageable);
    
    /**
     * Get notifications by status (Admin only)
     */
    Page<NotificationQueueDTO> getNotificationsByStatus(NotificationEnums.NotificationStatus status, String channels, Pageable pageable);
    
    Page<NotificationQueueDTO> getNotificationsByStatus(NotificationEnums.NotificationStatus status, Pageable pageable);
    
    /**
     * Get notifications by channel (Admin only)
     */
    Page<NotificationQueueDTO> getNotificationsByChannel(NotificationEnums.NotificationChannel channel, Pageable pageable);
    
    /**
     * Get notifications for specific user (Admin only)
     */
    Page<NotificationQueueDTO> getUserNotifications(String userId, String channels, Pageable pageable);
    
    Page<NotificationQueueDTO> getUserNotifications(String userId, Pageable pageable);
    
    /**
     * Search notifications (Admin only)
     */
    Page<NotificationQueueDTO> searchNotifications(String searchTerm, String channels, Pageable pageable);
    
    Page<NotificationQueueDTO> searchNotifications(String searchTerm, Pageable pageable);
    
    /**
     * Get notifications created between dates (Admin only)
     */
    List<NotificationQueueDTO> getNotificationsCreatedBetween(LocalDateTime startDate, LocalDateTime endDate, String channels);
    
    List<NotificationQueueDTO> getNotificationsCreatedBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // ===== STATISTICS =====
    
    /**
     * Get notification statistics
     */
    Map<String, Object> getNotificationStatistics();
    
    /**
     * Get daily notification stats for the last N days
     */
    Map<String, Object> getDailyStats(int days);
    
    /**
     * Get current user's notification summary
     */
    Map<String, Object> getCurrentUserNotificationSummary();
    
    // ===== UTILITY METHODS =====
    
    /**
     * Create new notification (for system use)
     */
    NotificationQueueDTO createNotification(NotificationQueueDTO notificationDTO);
    
    /**
     * Update notification (Admin only)
     */
    NotificationQueueDTO updateNotification(String notificationId, NotificationQueueDTO notificationDTO);
    
    /**
     * Get recent notifications for current user
     */
    List<NotificationQueueDTO> getRecentNotifications(String channels, int limit);
    
    List<NotificationQueueDTO> getRecentNotifications(int limit);
}