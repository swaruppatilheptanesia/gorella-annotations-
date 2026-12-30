package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.notification.NotificationQueueDTO;
import com.heptanesia.gorealla.model.NotificationQueue;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.repository.NotificationQueueRepository;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.repository.StakeholdersRepository;
import com.heptanesia.gorealla.service.NotificationQueueService;
import com.heptanesia.gorealla.exception.AccessDeniedException;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;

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
public class NotificationQueueServiceImpl implements NotificationQueueService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationQueueServiceImpl.class);
    
    @Autowired
    private NotificationQueueRepository notificationQueueRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
	// ===== CHANNEL UTILITY METHODS =====
	
	/**
	 * Parse comma-separated channel string to enum list
	 */
	private List<NotificationEnums.NotificationChannel> parseChannels(String channelsParam) {
	    if (channelsParam == null || channelsParam.trim().isEmpty()) {
	        // Default to InApp if no channels specified
	        return List.of(NotificationEnums.NotificationChannel.InApp);
	    }
	    
	    List<NotificationEnums.NotificationChannel> channels = new ArrayList<>();
	    String[] channelArray = channelsParam.split(",");
	    
	    for (String channel : channelArray) {
	        try {
	            String trimmedChannel = channel.trim();
	            if (!trimmedChannel.isEmpty()) {
	                NotificationEnums.NotificationChannel channelEnum = 
	                    NotificationEnums.NotificationChannel.valueOf(trimmedChannel);
	                channels.add(channelEnum);
	            }
	        } catch (IllegalArgumentException e) {
	            logger.warn("Invalid notification channel: {}", channel.trim());
	            // Skip invalid channels rather than throwing error
	        }
	    }
	    
	    // If no valid channels found, default to InApp
	    return channels.isEmpty() ? List.of(NotificationEnums.NotificationChannel.InApp) : channels;
	}
	
	/**
	 * Validate channel parameter
	 */
	@SuppressWarnings("unused")
	private boolean isValidChannelParam(String channelsParam) {
	    if (channelsParam == null || channelsParam.trim().isEmpty()) {
	        return true; // Empty is valid, defaults to InApp
	    }
	    
	    String[] channels = channelsParam.split(",");
	    for (String channel : channels) {
	        try {
	            String trimmedChannel = channel.trim();
	            if (!trimmedChannel.isEmpty()) {
	                NotificationEnums.NotificationChannel.valueOf(trimmedChannel);
	            }
	        } catch (IllegalArgumentException e) {
	            return false;
	        }
	    }
	    return true;
	}
	
	// ===== USER NOTIFICATION METHODS WITH CHANNEL SUPPORT =====
	
	/**
	 * Get current user's notifications with channel filtering
	 */
	public Page<NotificationQueueDTO> getCurrentUserNotifications(String channels, Pageable pageable) {
	    String currentUserId = getCurrentUserId();
	    List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	    
	    logger.debug("Getting notifications for user {} with channels: {}", currentUserId, channelList);
	    
	    Page<NotificationQueue> notifications = notificationQueueRepository
	        .findByChannelsAndRecipientIdAndActiveFlag(channelList, currentUserId, pageable);
	    
	    return notifications.map(this::convertToDTO);
	}
	
	/**
	 * Get current user's unread notifications with channel filtering
	 */
	public List<NotificationQueueDTO> getCurrentUserUnreadNotifications(String channels) {
	    String currentUserId = getCurrentUserId();
	    List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	    
	    logger.debug("Getting unread notifications for user {} with channels: {}", currentUserId, channelList);
	    
	    List<NotificationQueue> notifications = notificationQueueRepository
	        .findByChannelsAndRecipientIdAndIsReadAndActiveFlag(channelList, currentUserId, false);
	    
	    return notifications.stream()
	        .map(this::convertToDTO)
	        .collect(Collectors.toList());
	}
	
	/**
	 * Get current user's unread notification count with channel filtering
	 */
	public long getCurrentUserUnreadCount(String channels) {
	    String currentUserId = getCurrentUserId();
	    List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	    
	    logger.debug("Getting unread count for user {} with channels: {}", currentUserId, channelList);
	    
	    return notificationQueueRepository
	        .countUnreadByChannelsAndRecipientId(channelList, currentUserId);
	}
	
	/**
	 * Get recent notifications with channel filtering
	 */
	public List<NotificationQueueDTO> getRecentNotifications(String channels, int limit) {
	    String currentUserId = getCurrentUserId();
	    List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	    
	    logger.debug("Getting recent notifications for user {} with channels: {}, limit: {}", 
	                currentUserId, channelList, limit);
	    
	    Pageable pageable = PageRequest.of(0, limit);
	    List<NotificationQueue> notifications = notificationQueueRepository
	        .findRecentNotificationsByChannelsForRecipient(channelList, currentUserId, pageable);
	    
	    return notifications.stream()
	        .map(this::convertToDTO)
	        .collect(Collectors.toList());
	}
	
	// ===== ENHANCED READ OPERATIONS =====
	
	/**
	 * Mark notification as read with related notifications across channels
	 */
	@Transactional
	public boolean markAsRead(String notificationId, String channels) {
	    try {
	        // Get the notification first
	        NotificationQueue notification = notificationQueueRepository.findById(notificationId)
	            .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));
	        
	        // Validate user has access to this notification
	        String currentUserId = getCurrentUserId();
	        if (!notification.getRecipientId().equals(currentUserId)) {
	            throw new SecurityException("User does not have access to this notification");
	        }
	        
	        if (channels != null && !channels.trim().isEmpty()) {
	            // Mark specific channels as read
	            List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	            int updatedCount = notificationQueueRepository.markRelatedNotificationsAsReadByChannels(
	                notification.getSourceId(), 
	                notification.getRecipientId(), 
	                notification.getNotificationTitle(),
	                channelList
	            );
	            
	            logger.info("Marked {} related notifications as read across channels {} for user {}", 
	                       updatedCount, channelList, currentUserId);
	            return updatedCount > 0;
	        } else {
	            // Mark all related notifications as read across all channels
	            int updatedCount = notificationQueueRepository.markRelatedNotificationsAsRead(
	                notification.getSourceId(), 
	                notification.getRecipientId(), 
	                notification.getNotificationTitle()
	            );
	            
	            logger.info("Marked {} related notifications as read across all channels for user {}", 
	                       updatedCount, currentUserId);
	            return updatedCount > 0;
	        }
	        
	    } catch (Exception e) {
	        logger.error("Error marking notification as read: {}", e.getMessage());
	        throw new RuntimeException("Failed to mark notification as read: " + e.getMessage());
	    }
	}
	
	/**
	 * Mark all notifications as read for current user with channel filtering
	 */
	@Transactional
	public int markAllAsRead(String channels) {
	    try {
	        String currentUserId = getCurrentUserId();
	        List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	        
	        int updatedCount = notificationQueueRepository
	            .markAllAsReadByChannelsAndRecipient(currentUserId, channelList);
	        
	        logger.info("Marked {} notifications as read for user {} across channels {}", 
	                   updatedCount, currentUserId, channelList);
	        return updatedCount;
	        
	    } catch (Exception e) {
	        logger.error("Error marking all notifications as read: {}", e.getMessage());
	        throw new RuntimeException("Failed to mark all notifications as read: " + e.getMessage());
	    }
	}
	
	/**
	 * Mark notification as clicked with related notifications
	 */
	@Transactional
	public boolean markAsClicked(String notificationId) {
	    try {
	        // Get the notification first
	        NotificationQueue notification = notificationQueueRepository.findById(notificationId)
	            .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));
	        
	        // Validate user has access to this notification
	        String currentUserId = getCurrentUserId();
	        if (!notification.getRecipientId().equals(currentUserId)) {
	            throw new SecurityException("User does not have access to this notification");
	        }
	        
	        // Mark all related notifications as clicked across all channels
	        int updatedCount = notificationQueueRepository.markRelatedNotificationsAsClicked(
	            notification.getSourceId(), 
	            notification.getRecipientId(), 
	            notification.getNotificationTitle()
	        );
	        
	        logger.info("Marked {} related notifications as clicked for user {}", 
	                   updatedCount, currentUserId);
	        return updatedCount > 0;
	        
	    } catch (Exception e) {
	        logger.error("Error marking notification as clicked: {}", e.getMessage());
	        throw new RuntimeException("Failed to mark notification as clicked: " + e.getMessage());
	    }
	}
	
	// ===== ADMIN METHODS WITH CHANNEL SUPPORT =====
	
	/**
	 * Get all notifications with channel filtering (Admin)
	 */
	public Page<NotificationQueueDTO> getAllNotifications(String channels, Pageable pageable) {
	    List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	    
	    logger.debug("Getting all notifications with channels: {}", channelList);
	    
	    Page<NotificationQueue> notifications = notificationQueueRepository
	        .findByChannelsAndActiveFlag(channelList, pageable);
	    
	    return notifications.map(this::convertToDTO);
	}
	
	/**
	 * Get notifications by status with channel filtering (Admin)
	 */
	public Page<NotificationQueueDTO> getNotificationsByStatus(NotificationEnums.NotificationStatus status, 
	                                                          String channels, Pageable pageable) {
	    List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	    
	    logger.debug("Getting notifications by status {} with channels: {}", status, channelList);
	    
	    Page<NotificationQueue> notifications = notificationQueueRepository
	        .findByChannelsAndStatusAndActiveFlag(channelList, status, pageable);
	    
	    return notifications.map(this::convertToDTO);
	}
	
	/**
	 * Get user notifications with channel filtering (Admin)
	 */
	public Page<NotificationQueueDTO> getUserNotifications(String userId, String channels, Pageable pageable) {
	    List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	    
	    logger.debug("Getting notifications for user {} with channels: {}", userId, channelList);
	    
	    Page<NotificationQueue> notifications = notificationQueueRepository
	        .findByChannelsAndUserIdAndActiveFlag(channelList, userId, pageable);
	    
	    return notifications.map(this::convertToDTO);
	}
	
	/**
	 * Search notifications with channel filtering (Admin)
	 */
	public Page<NotificationQueueDTO> searchNotifications(String searchTerm, String channels, Pageable pageable) {
	    List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	    
	    logger.debug("Searching notifications with term '{}' and channels: {}", searchTerm, channelList);
	    
	    Page<NotificationQueue> notifications = notificationQueueRepository
	        .searchNotificationsByChannels(channelList, searchTerm, pageable);
	    
	    return notifications.map(this::convertToDTO);
	}
	
	/**
	 * Get notifications by date range with channel filtering (Admin)
	 */
	public List<NotificationQueueDTO> getNotificationsCreatedBetween(LocalDateTime startDate, LocalDateTime endDate, 
	                                                                String channels) {
	    List<NotificationEnums.NotificationChannel> channelList = parseChannels(channels);
	    
	    logger.debug("Getting notifications between {} and {} with channels: {}", 
	                startDate, endDate, channelList);
	    
	    List<NotificationQueue> notifications = notificationQueueRepository
	        .findNotificationsByChannelsInDateRange(channelList, startDate, endDate);
	    
	    return notifications.stream()
	        .map(this::convertToDTO)
	        .collect(Collectors.toList());
	}
    
    // ===== USER NOTIFICATION OPERATIONS =====
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationQueueDTO> getCurrentUserNotifications(Pageable pageable) {
        String currentUserId = getCurrentUserId();
        logger.info("Getting notifications for current user: {}", currentUserId);
        
        try {
            Page<NotificationQueue> notifications = notificationQueueRepository
                .findByRecipientIdAndActiveFlag(
                	// HITS 20250827 changed in repository and now in service removed recipientType parameter
                    // NotificationEnums.SubscriberType.User, 
                    currentUserId, 
                    true, 
                    pageable
                );
            
            return notifications.map(this::convertToDTO);
            
        } catch (Exception e) {
            logger.error("Error getting notifications for user {}: {}", currentUserId, e.getMessage());
            throw new RuntimeException("Failed to get notifications: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationQueueDTO> getCurrentUserUnreadNotifications() {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting unread notifications for user: {}", currentUserId);
        
        try {
            List<NotificationQueue> unreadNotifications = notificationQueueRepository
                .findByRecipientIdAndIsReadAndActiveFlag(
            		// HITS 20250827 changed in repository and now in service removed recipientType parameter
                    // NotificationEnums.SubscriberType.User,
                    currentUserId,
                    false,
                    true
                );
            
            return unreadNotifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting unread notifications for user {}: {}", currentUserId, e.getMessage());
            throw new RuntimeException("Failed to get unread notifications: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public long getCurrentUserUnreadCount() {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting unread count for user: {}", currentUserId);
        
        try {
            return notificationQueueRepository
                .findByRecipientIdAndIsReadAndActiveFlag(
	        		// HITS 20250827 changed in repository and now in service removed recipientType parameter
	                // NotificationEnums.SubscriberType.User,
                    currentUserId,
                    false,
                    true
                ).size();
                
        } catch (Exception e) {
            logger.error("Error getting unread count for user {}: {}", currentUserId, e.getMessage());
            return 0;
        }
    }
    
    @Override
    public boolean markAsRead(String notificationId) {
        String currentUserId = getCurrentUserId();
        logger.info("Marking notification as read: {} for user: {}", notificationId, currentUserId);
        
        try {
            // Verify notification belongs to current user
            Optional<NotificationQueue> notification = notificationQueueRepository.findById(notificationId);
            
            if (notification.isEmpty()) {
                throw new ResourceNotFoundException("Notification not found: " + notificationId, "");
            }
            
            NotificationQueue notif = notification.get();
            
            // Check ownership
            if (!isUserOwner(notif, currentUserId)) {
                throw new AccessDeniedException("You don't have permission to modify this notification");
            }
            
            // Mark as read using repository method
            int updated = notificationQueueRepository.markAsRead(notificationId);
            
            if (updated > 0) {
                logger.debug("Successfully marked notification as read: {}", notificationId);
                return true;
            } else {
                logger.warn("Failed to mark notification as read: {}", notificationId);
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Error marking notification as read {}: {}", notificationId, e.getMessage());
            throw new RuntimeException("Failed to mark notification as read: " + e.getMessage());
        }
    }
    
    @Override
    public int markAllAsRead() {
        String currentUserId = getCurrentUserId();
        logger.info("Marking all notifications as read for user: {}", currentUserId);
        
        try {
            // Get all unread notifications for current user
            List<NotificationQueue> unreadNotifications = notificationQueueRepository
                .findByRecipientIdAndIsReadAndActiveFlag(
            		// HITS 20250827 changed in repository and now in service removed recipientType parameter
                    // NotificationEnums.SubscriberType.User,
                    currentUserId,
                    false,
                    true
                );
            
            int markedCount = 0;
            for (NotificationQueue notification : unreadNotifications) {
                int updated = notificationQueueRepository.markAsRead(notification.getRecCode());
                if (updated > 0) {
                    markedCount++;
                }
            }
            
            logger.info("Marked {} notifications as read for user: {}", markedCount, currentUserId);
            return markedCount;
            
        } catch (Exception e) {
            logger.error("Error marking all notifications as read for user {}: {}", currentUserId, e.getMessage());
            throw new RuntimeException("Failed to mark all notifications as read: " + e.getMessage());
        }
    }
    
    
    
    @Override
    public boolean deleteNotification(String notificationId) {
        String currentUserId = getCurrentUserId();
        logger.info("Deleting notification: {} for user: {}", notificationId, currentUserId);
        
        try {
            // Verify notification belongs to current user
            Optional<NotificationQueue> notification = notificationQueueRepository.findById(notificationId);
            
            if (notification.isEmpty()) {
                throw new ResourceNotFoundException("Notification not found: " + notificationId, "");
            }
            
            NotificationQueue notif = notification.get();
            
            // Check ownership
            if (!isUserOwner(notif, currentUserId)) {
                throw new AccessDeniedException("You don't have permission to delete this notification");
            }
            
            // Soft delete - set activeFlag to false
            notif.setActiveFlag(false);
            notif.setUpdateUser(currentUserId);
            notif.setUpdateDate(LocalDateTime.now());
            
            notificationQueueRepository.save(notif);
            
            logger.debug("Successfully deleted notification: {}", notificationId);
            return true;
            
        } catch (Exception e) {
            logger.error("Error deleting notification {}: {}", notificationId, e.getMessage());
            throw new RuntimeException("Failed to delete notification: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public NotificationQueueDTO getNotificationById(String notificationId) {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting notification by ID: {} for user: {}", notificationId, currentUserId);
        
        try {
            Optional<NotificationQueue> notification = notificationQueueRepository.findById(notificationId);
            
            if (notification.isEmpty()) {
                throw new ResourceNotFoundException("Notification not found: " + notificationId, "");
            }
            
            NotificationQueue notif = notification.get();
            
            // Check ownership
            if (!isUserOwner(notif, currentUserId)) {
                throw new AccessDeniedException("You don't have permission to view this notification");
            }
            
            return convertToDTO(notif);
            
        } catch (Exception e) {
            logger.error("Error getting notification by ID {}: {}", notificationId, e.getMessage());
            throw new RuntimeException("Failed to get notification: " + e.getMessage());
        }
    }
    
    // ===== ADMIN OPERATIONS =====
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationQueueDTO> getAllNotifications(Pageable pageable) {
        logger.info("Getting all notifications (admin operation)");
        
        try {
            Page<NotificationQueue> notifications = notificationQueueRepository
                .findByActiveFlag(true, pageable);
            
            return notifications.map(this::convertToDTO);
            
        } catch (Exception e) {
            logger.error("Error getting all notifications: {}", e.getMessage());
            throw new RuntimeException("Failed to get notifications: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationQueueDTO> getNotificationsByStatus(NotificationEnums.NotificationStatus status, Pageable pageable) {
        logger.info("Getting notifications by status: {}", status);
        
        try {
            Page<NotificationQueue> notifications = notificationQueueRepository
                .findByStatusAndActiveFlag(status, true, pageable);
            
            return notifications.map(this::convertToDTO);
            
        } catch (Exception e) {
            logger.error("Error getting notifications by status {}: {}", status, e.getMessage());
            throw new RuntimeException("Failed to get notifications by status: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationQueueDTO> getNotificationsByChannel(NotificationEnums.NotificationChannel channel, Pageable pageable) {
        logger.info("Getting notifications by channel: {}", channel);
        
        try {
            Page<NotificationQueue> notifications = notificationQueueRepository
                .findByNotificationChannelAndStatusAndActiveFlag(channel, null, true, pageable);
            
            return notifications.map(this::convertToDTO);
            
        } catch (Exception e) {
            logger.error("Error getting notifications by channel {}: {}", channel, e.getMessage());
            throw new RuntimeException("Failed to get notifications by channel: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationQueueDTO> getUserNotifications(String userId, Pageable pageable) {
        logger.info("Getting notifications for user: {} (admin operation)", userId);
        
        try {
            Page<NotificationQueue> notifications = notificationQueueRepository
                .findByRecipientIdAndActiveFlag(
            		// HITS 20250827 changed in repository and now in service removed recipientType parameter
                    // NotificationEnums.SubscriberType.User, 
                    userId, 
                    true, 
                    pageable
                );
            
            return notifications.map(this::convertToDTO);
            
        } catch (Exception e) {
            logger.error("Error getting notifications for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to get user notifications: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationQueueDTO> searchNotifications(String searchTerm, Pageable pageable) {
        logger.info("Searching notifications with term: {}", searchTerm);
        
        try {
            List<NotificationQueue> notifications = notificationQueueRepository
                .searchNotifications(searchTerm, pageable);
            
            List<NotificationQueueDTO> dtoList = notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            
            // Convert to Page (simplified implementation)
            return new org.springframework.data.domain.PageImpl<>(dtoList, pageable, dtoList.size());
            
        } catch (Exception e) {
            logger.error("Error searching notifications with term {}: {}", searchTerm, e.getMessage());
            throw new RuntimeException("Failed to search notifications: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationQueueDTO> getNotificationsCreatedBetween(LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Getting notifications created between {} and {}", startDate, endDate);
        
        try {
            List<NotificationQueue> notifications = notificationQueueRepository
                .findNotificationsCreatedBetween(startDate, endDate);
            
            return notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting notifications between dates: {}", e.getMessage());
            throw new RuntimeException("Failed to get notifications by date range: " + e.getMessage());
        }
    }
    
    // ===== STATISTICS =====
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getNotificationStatistics() {
        logger.info("Getting notification statistics");
        
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // Status counts
            List<Object[]> statusCounts = notificationQueueRepository.countNotificationsByStatus();
            Map<String, Long> statusMap = new HashMap<>();
            for (Object[] row : statusCounts) {
                statusMap.put(row[0].toString(), (Long) row[1]);
            }
            stats.put("statusCounts", statusMap);
            
            // Channel counts
            List<Object[]> channelCounts = notificationQueueRepository.countNotificationsByChannel();
            Map<String, Long> channelMap = new HashMap<>();
            for (Object[] row : channelCounts) {
                channelMap.put(row[0].toString(), (Long) row[1]);
            }
            stats.put("channelCounts", channelMap);
            
            // Recipient type counts
            List<Object[]> recipientCounts = notificationQueueRepository.countNotificationsByRecipientType();
            Map<String, Long> recipientMap = new HashMap<>();
            for (Object[] row : recipientCounts) {
                recipientMap.put(row[0].toString(), (Long) row[1]);
            }
            stats.put("recipientTypeCounts", recipientMap);
            
            return stats;
            
        } catch (Exception e) {
            logger.error("Error getting notification statistics: {}", e.getMessage());
            throw new RuntimeException("Failed to get statistics: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDailyStats(int days) {
        logger.info("Getting daily stats for last {} days", days);
        
        try {
            LocalDateTime startDate = LocalDateTime.now().minusDays(days);
            List<Object[]> dailyStats = notificationQueueRepository.getDailyNotificationStats(startDate);
            
            Map<String, Object> stats = new HashMap<>();
            Map<String, Map<String, Long>> dailyData = new HashMap<>();
            
            for (Object[] row : dailyStats) {
                String date = row[0].toString();
                String status = row[1].toString();
                Long count = (Long) row[2];
                
                dailyData.computeIfAbsent(date, k -> new HashMap<>()).put(status, count);
            }
            
            stats.put("dailyStats", dailyData);
            stats.put("period", days + " days");
            
            return stats;
            
        } catch (Exception e) {
            logger.error("Error getting daily stats: {}", e.getMessage());
            throw new RuntimeException("Failed to get daily stats: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCurrentUserNotificationSummary() {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting notification summary for user: {}", currentUserId);
        
        try {
            Map<String, Object> summary = new HashMap<>();
            
            // Total notifications
            List<NotificationQueue> allNotifications = notificationQueueRepository
                .findByRecipientIdAndActiveFlag(
            		// HITS 20250827 changed in repository and now in service removed recipientType parameter
                    // NotificationEnums.SubscriberType.User,
                    currentUserId,
                    true
                );
            
            summary.put("total", allNotifications.size());
            
            // Unread count
            long unreadCount = allNotifications.stream()
                .mapToLong(n -> n.getIsRead() ? 0 : 1)
                .sum();
            summary.put("unread", unreadCount);
            
            // Recent notifications (last 5)
            Pageable recentPageable = PageRequest.of(0, 5, Sort.by("insertDate").descending());
            List<NotificationQueue> recent = notificationQueueRepository
                .findRecentNotificationsForRecipient(
            		// HITS 20250827 changed in repository and now in service removed recipientType parameter
                    // NotificationEnums.SubscriberType.User,
                    currentUserId,
                    recentPageable
                );
            
            List<NotificationQueueDTO> recentDTOs = recent.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            summary.put("recent", recentDTOs);
            
            return summary;
            
        } catch (Exception e) {
            logger.error("Error getting notification summary for user {}: {}", currentUserId, e.getMessage());
            throw new RuntimeException("Failed to get notification summary: " + e.getMessage());
        }
    }
    
    // ===== UTILITY METHODS =====
    
    @Override
    public NotificationQueueDTO createNotification(NotificationQueueDTO notificationDTO) {
        logger.info("Creating new notification");
        
        try {
            NotificationQueue notification = convertToEntity(notificationDTO);
            
            // Set audit fields
            notification.setRecCode(UUID.randomUUID().toString());
            notification.setInsertUser("SYSTEM");
            notification.setInsertDate(LocalDateTime.now());
            notification.setActiveFlag(true);
            
            NotificationQueue saved = notificationQueueRepository.save(notification);
            
            return convertToDTO(saved);
            
        } catch (Exception e) {
            logger.error("Error creating notification: {}", e.getMessage());
            throw new RuntimeException("Failed to create notification: " + e.getMessage());
        }
    }
    
    @Override
    public NotificationQueueDTO updateNotification(String notificationId, NotificationQueueDTO notificationDTO) {
        logger.info("Updating notification: {}", notificationId);
        
        try {
            Optional<NotificationQueue> existingOpt = notificationQueueRepository.findById(notificationId);
            
            if (existingOpt.isEmpty()) {
                throw new ResourceNotFoundException("Notification not found: " + notificationId, "");
            }
            
            NotificationQueue existing = existingOpt.get();
            
            // Update fields
            existing.setNotificationTitle(notificationDTO.getNotificationTitle());
            existing.setNotificationContent(notificationDTO.getNotificationContent());
            existing.setNotificationPriority(notificationDTO.getNotificationPriority());
            existing.setExpiryTime(notificationDTO.getExpiryTime());
            existing.setUpdateUser(getCurrentUserId());
            existing.setUpdateDate(LocalDateTime.now());
            
            NotificationQueue updated = notificationQueueRepository.save(existing);
            
            return convertToDTO(updated);
            
        } catch (Exception e) {
            logger.error("Error updating notification {}: {}", notificationId, e.getMessage());
            throw new RuntimeException("Failed to update notification: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationQueueDTO> getRecentNotifications(int limit) {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting {} recent notifications for user: {}", limit, currentUserId);
        
        try {
            Pageable pageable = PageRequest.of(0, limit, Sort.by("insertDate").descending());
            List<NotificationQueue> recent = notificationQueueRepository
                .findRecentNotificationsForRecipient(
            		// HITS 20250827 changed in repository and now in service removed recipientType parameter
                    // NotificationEnums.SubscriberType.User,
                    currentUserId,
                    pageable
                );
            
            return recent.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            logger.error("Error getting recent notifications for user {}: {}", currentUserId, e.getMessage());
            throw new RuntimeException("Failed to get recent notifications: " + e.getMessage());
        }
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
    
    private boolean isUserOwner(NotificationQueue notification, String userId) {
        return NotificationEnums.SubscriberType.User.equals(notification.getRecipientType()) 
               && userId.equals(notification.getRecipientId());
    }
    
    private NotificationQueueDTO convertToDTO(NotificationQueue entity) {
        if (entity == null) {
            return null;
        }
        
        NotificationQueueDTO dto = new NotificationQueueDTO();
        
        // Copy base fields
        dto.setRecCode(entity.getRecCode());
        dto.setInsertUser(entity.getInsertUser());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateUser(entity.getUpdateUser());
        dto.setUpdateDate(entity.getUpdateDate());
        dto.setActiveFlag(entity.getActiveFlag());
        
        // Copy notification fields
        dto.setSourceType(entity.getSourceType());
        dto.setSourceId(entity.getSourceId());
        dto.setRecipientType(entity.getRecipientType());
        dto.setRecipientId(entity.getRecipientId());
        dto.setNotificationChannel(entity.getNotificationChannel());
        dto.setNotificationPriority(entity.getNotificationPriority());
        dto.setNotificationTitle(entity.getNotificationTitle());
        dto.setNotificationContent(entity.getNotificationContent());
        dto.setNotificationData(entity.getNotificationData());
        dto.setScheduledSendTime(entity.getScheduledSendTime());
        dto.setActualSendTime(entity.getActualSendTime());
        dto.setExpiryTime(entity.getExpiryTime());
        dto.setStatus(entity.getStatus());
        dto.setAttemptCount(entity.getAttemptCount());
        dto.setMaxAttempts(entity.getMaxAttempts());
        dto.setErrorMessage(entity.getErrorMessage());
        dto.setBatchId(entity.getBatchId());
        dto.setIsBatched(entity.getIsBatched());
        dto.setIsRead(entity.getIsRead());
        dto.setReadTime(entity.getReadTime());
        dto.setClickedTime(entity.getClickedTime());
        
        // Set display fields (recipient name/email)
        enrichWithRecipientInfo(dto);
        
        return dto;
    }
    
    private NotificationQueue convertToEntity(NotificationQueueDTO dto) {
        if (dto == null) {
            return null;
        }
        
        NotificationQueue entity = new NotificationQueue();
        
        // Copy notification fields
        entity.setSourceType(dto.getSourceType());
        entity.setSourceId(dto.getSourceId());
        entity.setRecipientType(dto.getRecipientType());
        entity.setRecipientId(dto.getRecipientId());
        entity.setNotificationChannel(dto.getNotificationChannel());
        entity.setNotificationPriority(dto.getNotificationPriority());
        entity.setNotificationTitle(dto.getNotificationTitle());
        entity.setNotificationContent(dto.getNotificationContent());
        entity.setNotificationData(dto.getNotificationData());
        entity.setScheduledSendTime(dto.getScheduledSendTime());
        entity.setExpiryTime(dto.getExpiryTime());
        entity.setMaxAttempts(dto.getMaxAttempts());
        entity.setBatchId(dto.getBatchId());
        entity.setIsBatched(dto.getIsBatched());
        
        // Set defaults
        entity.setStatus(NotificationEnums.NotificationStatus.Pending);
        entity.setAttemptCount(0);
        entity.setIsRead(false);
        
        return entity;
    }
    
    private void enrichWithRecipientInfo(NotificationQueueDTO dto) {
        try {
            if (NotificationEnums.SubscriberType.User.equals(dto.getRecipientType())) {
                // Get user info
                userRepository.findById(dto.getRecipientId())
                    .ifPresent(user -> {
                        dto.setRecipientName(user.getFullName());
                        dto.setRecipientEmail(user.getEmail());
                    });
            } else if (NotificationEnums.SubscriberType.Stakeholder.equals(dto.getRecipientType())) {
                // Get stakeholder info
                stakeholdersRepository.findById(dto.getRecipientId())
                    .ifPresent(stakeholder -> {
                        dto.setRecipientName(stakeholder.getCompanyName() + " " + stakeholder.getContactPersonName());
                        dto.setRecipientEmail(stakeholder.getEmail());
                    });
            }
        } catch (Exception e) {
            logger.warn("Error enriching recipient info for notification {}: {}", dto.getRecCode(), e.getMessage());
        }
    }
}