package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.notification.NotificationQueueDTO;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.NotificationQueueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications/queue")
public class NotificationQueueController {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationQueueController.class);
    
    @Autowired
    private NotificationQueueService notificationQueueService;
	// Modified methods for NotificationQueueController.java
	
	// ===== USER ENDPOINTS WITH CHANNEL SUPPORT =====
	
	/**
	 * Get current user's notifications with pagination and channel filtering
	 */
	@GetMapping("/my-notifications")
	public ResponseEntity<Map<String, Object>> getMyNotifications(
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "20") int size,
	        @RequestParam(defaultValue = "insertDate") String sortBy,
	        @RequestParam(defaultValue = "desc") String sortDir,
	        @RequestParam(defaultValue = "InApp") String channels) {
	    
	    String currentUserId = getCurrentUserId();
	    logger.info("Getting notifications for user: {} with channels: {} (page: {}, size: {})", 
	               currentUserId, channels, page, size);
	    
	    try {
	        // Validate channels parameter
	        if (!isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
	            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
	        Pageable pageable = PageRequest.of(page, size, sort);
	        
	        Page<NotificationQueueDTO> notifications = notificationQueueService
	            .getCurrentUserNotifications(channels, pageable);
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("data", notifications.getContent());
	        response.put("totalPages", notifications.getTotalPages());
	        response.put("totalElements", notifications.getTotalElements());
	        response.put("currentPage", notifications.getNumber());
	        response.put("size", notifications.getSize());
	        response.put("hasNext", notifications.hasNext());
	        response.put("hasPrevious", notifications.hasPrevious());
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error getting notifications for user {} with channels {}: {}", 
	                    currentUserId, channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to get notifications: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	/**
	 * Get current user's unread notifications with channel filtering
	 */
	@GetMapping("/my-notifications/unread")
	public ResponseEntity<Map<String, Object>> getMyUnreadNotifications(
	        @RequestParam(defaultValue = "InApp") String channels) {
	    
	    String currentUserId = getCurrentUserId();
	    logger.info("Getting unread notifications for user: {} with channels: {}", currentUserId, channels);
	    
	    try {
	        // Validate channels parameter
	        if (!isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        List<NotificationQueueDTO> unreadNotifications = notificationQueueService
	            .getCurrentUserUnreadNotifications(channels);
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("data", unreadNotifications);
	        response.put("count", unreadNotifications.size());
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error getting unread notifications for user {} with channels {}: {}", 
	                    currentUserId, channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to get unread notifications: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	/**
	 * Get current user's unread notification count with channel filtering
	 */
	@GetMapping("/my-notifications/unread-count")
	public ResponseEntity<Map<String, Object>> getMyUnreadCount(
	        @RequestParam(defaultValue = "InApp") String channels) {
	    
		logger.error("CHANNELS: " + channels);    String currentUserId = getCurrentUserId();
	    logger.debug("Getting unread count for user: {} with channels: {}", currentUserId, channels);
	    
	    try {
	        // Validate channels parameter
	        if (!isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            response.put("unreadCount", 0);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        long unreadCount = notificationQueueService.getCurrentUserUnreadCount(channels);
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("unreadCount", unreadCount);
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error getting unread count for user {} with channels {}: {}", 
	                    currentUserId, channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to get unread count: " + e.getMessage());
	        response.put("unreadCount", 0);
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	/**
	 * Get current user's recent notifications with channel filtering
	 */
	@GetMapping("/my-notifications/recent")
	public ResponseEntity<Map<String, Object>> getMyRecentNotifications(
	        @RequestParam(defaultValue = "5") int limit,
	        @RequestParam(defaultValue = "InApp") String channels) {
	    
	    String currentUserId = getCurrentUserId();
	    logger.debug("Getting recent notifications for user: {} with channels: {} (limit: {})", 
	                currentUserId, channels, limit);
	    
	    try {
	        // Validate channels parameter
	        if (!isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        List<NotificationQueueDTO> recentNotifications = notificationQueueService
	            .getRecentNotifications(channels, limit);
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("data", recentNotifications);
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error getting recent notifications for user {} with channels {}: {}", 
	                    currentUserId, channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to get recent notifications: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	/**
	 * Mark notification as read with channel support for related notifications
	 */
	@PutMapping("/{notificationId}/mark-read")
	public ResponseEntity<Map<String, Object>> markAsRead(
	        @PathVariable String notificationId,
	        @RequestParam(required = false) String channels) {
	    
	    String currentUserId = getCurrentUserId();
	    logger.info("Marking notification {} as read for user: {} with channels: {}", 
	               notificationId, currentUserId, channels);
	    
	    try {
	        // Validate channels parameter if provided
	        if (channels != null && !isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        boolean success = notificationQueueService.markAsRead(notificationId, channels);
	        
	        Map<String, Object> response = new HashMap<>();
	        if (success) {
	            response.put("success", true);
	            response.put("message", "Notification(s) marked as read successfully");
	            response.put("channels", channels);
	            return ResponseEntity.ok(response);
	        } else {
	            response.put("success", false);
	            response.put("message", "Failed to mark notification as read");
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	    } catch (SecurityException e) {
	        logger.warn("Security violation - user {} trying to mark notification {}: {}", 
	                   currentUserId, notificationId, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Access denied");
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
	        
	    } catch (Exception e) {
	        logger.error("Error marking notification {} as read for user {} with channels {}: {}", 
	                    notificationId, currentUserId, channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to mark notification as read: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	/**
	 * Mark all notifications as read for current user with channel filtering
	 */
	@PutMapping("/mark-all-read")
	public ResponseEntity<Map<String, Object>> markAllAsRead(
	        @RequestParam(defaultValue = "InApp") String channels) {
	    
	    String currentUserId = getCurrentUserId();
	    logger.info("Marking all notifications as read for user: {} with channels: {}", currentUserId, channels);
	    
	    try {
	        // Validate channels parameter
	        if (!isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        int markedCount = notificationQueueService.markAllAsRead(channels);
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("message", "Marked " + markedCount + " notifications as read");
	        response.put("markedCount", markedCount);
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error marking all notifications as read for user {} with channels {}: {}", 
	                    currentUserId, channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to mark all notifications as read: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	// ===== ADMIN ENDPOINTS WITH CHANNEL SUPPORT =====
	
	/**
	 * Get all notifications with channel filtering (Admin only)
	 */
	@GetMapping
	public ResponseEntity<Map<String, Object>> getAllNotifications(
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "20") int size,
	        @RequestParam(defaultValue = "insertDate") String sortBy,
	        @RequestParam(defaultValue = "desc") String sortDir,
	        @RequestParam(required = false) String channels) {
	    
	    logger.info("Getting all notifications (admin) - page: {}, size: {}, channels: {}", 
	               page, size, channels);
	    
	    try {
	        // Validate channels parameter if provided
	        if (channels != null && !isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
	            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
	        Pageable pageable = PageRequest.of(page, size, sort);
	        
	        Page<NotificationQueueDTO> notifications;
	        if (channels != null) {
	            notifications = notificationQueueService.getAllNotifications(channels, pageable);
	        } else {
	            notifications = notificationQueueService.getAllNotifications(pageable);
	        }
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("data", notifications.getContent());
	        response.put("totalPages", notifications.getTotalPages());
	        response.put("totalElements", notifications.getTotalElements());
	        response.put("currentPage", notifications.getNumber());
	        response.put("size", notifications.getSize());
	        response.put("hasNext", notifications.hasNext());
	        response.put("hasPrevious", notifications.hasPrevious());
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error getting all notifications with channels {}: {}", channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to get notifications: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	/**
	 * Get notifications by status with channel filtering (Admin only)
	 */
	@GetMapping("/status/{status}")
	public ResponseEntity<Map<String, Object>> getNotificationsByStatus(
	        @PathVariable NotificationEnums.NotificationStatus status,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "20") int size,
	        @RequestParam(required = false) String channels) {
	    
	    logger.info("Getting notifications by status: {} with channels: {} (admin)", status, channels);
	    
	    try {
	        // Validate channels parameter if provided
	        if (channels != null && !isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        Pageable pageable = PageRequest.of(page, size, Sort.by("insertDate").descending());
	        
	        Page<NotificationQueueDTO> notifications;
	        if (channels != null) {
	            notifications = notificationQueueService.getNotificationsByStatus(status, channels, pageable);
	        } else {
	            notifications = notificationQueueService.getNotificationsByStatus(status, pageable);
	        }
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("data", notifications.getContent());
	        response.put("totalPages", notifications.getTotalPages());
	        response.put("totalElements", notifications.getTotalElements());
	        response.put("currentPage", notifications.getNumber());
	        response.put("size", notifications.getSize());
	        response.put("status", status);
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error getting notifications by status {} with channels {}: {}", 
	                    status, channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to get notifications by status: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	/**
	 * Get notifications for specific user with channel filtering (Admin only)
	 */
	@GetMapping("/user/{userId}")
	public ResponseEntity<Map<String, Object>> getUserNotifications(
	        @PathVariable String userId,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "20") int size,
	        @RequestParam(required = false) String channels) {
	    
	    logger.info("Getting notifications for user: {} with channels: {} (admin)", userId, channels);
	    
	    try {
	        // Validate channels parameter if provided
	        if (channels != null && !isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        Pageable pageable = PageRequest.of(page, size, Sort.by("insertDate").descending());
	        
	        Page<NotificationQueueDTO> notifications;
	        if (channels != null) {
	            notifications = notificationQueueService.getUserNotifications(userId, channels, pageable);
	        } else {
	            notifications = notificationQueueService.getUserNotifications(userId, pageable);
	        }
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("data", notifications.getContent());
	        response.put("totalPages", notifications.getTotalPages());
	        response.put("totalElements", notifications.getTotalElements());
	        response.put("currentPage", notifications.getNumber());
	        response.put("size", notifications.getSize());
	        response.put("userId", userId);
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error getting notifications for user {} with channels {}: {}", 
	                    userId, channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to get user notifications: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	/**
	 * Search notifications with channel filtering (Admin only)
	 */
	@GetMapping("/search")
	public ResponseEntity<Map<String, Object>> searchNotifications(
	        @RequestParam String searchTerm,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "20") int size,
	        @RequestParam(required = false) String channels) {
	    
	    logger.info("Searching notifications with term: {} and channels: {} (admin)", searchTerm, channels);
	    
	    try {
	        // Validate channels parameter if provided
	        if (channels != null && !isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        Pageable pageable = PageRequest.of(page, size, Sort.by("insertDate").descending());
	        
	        Page<NotificationQueueDTO> notifications;
	        if (channels != null) {
	            notifications = notificationQueueService.searchNotifications(searchTerm, channels, pageable);
	        } else {
	            notifications = notificationQueueService.searchNotifications(searchTerm, pageable);
	        }
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("data", notifications.getContent());
	        response.put("totalPages", notifications.getTotalPages());
	        response.put("totalElements", notifications.getTotalElements());
	        response.put("currentPage", notifications.getNumber());
	        response.put("size", notifications.getSize());
	        response.put("searchTerm", searchTerm);
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error searching notifications with term {} and channels {}: {}", 
	                    searchTerm, channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to search notifications: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	/**
	 * Get notifications created between dates with channel filtering (Admin only)
	 */
	@GetMapping("/date-range")
	public ResponseEntity<Map<String, Object>> getNotificationsByDateRange(
	        @RequestParam String startDate,
	        @RequestParam String endDate,
	        @RequestParam(required = false) String channels) {
	    
	    logger.info("Getting notifications between {} and {} with channels: {} (admin)", 
	               startDate, endDate, channels);
	    
	    try {
	        // Validate channels parameter if provided
	        if (channels != null && !isValidChannelParam(channels)) {
	            Map<String, Object> response = new HashMap<>();
	            response.put("success", false);
	            response.put("message", "Invalid channel parameter: " + channels);
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	        }
	        
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	        LocalDateTime start = LocalDateTime.parse(startDate + " 00:00:00", formatter);
	        LocalDateTime end = LocalDateTime.parse(endDate + " 23:59:59", formatter);
	        
	        List<NotificationQueueDTO> notifications;
	        if (channels != null) {
	            notifications = notificationQueueService.getNotificationsCreatedBetween(start, end, channels);
	        } else {
	            notifications = notificationQueueService.getNotificationsCreatedBetween(start, end);
	        }
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", true);
	        response.put("data", notifications);
	        response.put("count", notifications.size());
	        response.put("startDate", startDate);
	        response.put("endDate", endDate);
	        response.put("channels", channels);
	        
	        return ResponseEntity.ok(response);
	        
	    } catch (Exception e) {
	        logger.error("Error getting notifications by date range with channels {}: {}", 
	                    channels, e.getMessage());
	        
	        Map<String, Object> response = new HashMap<>();
	        response.put("success", false);
	        response.put("message", "Failed to get notifications by date range: " + e.getMessage());
	        
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	// ===== HELPER METHODS =====
	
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
    
    /**
     * Get current user's notification summary
     */
    @GetMapping("/my-notifications/summary")
    public ResponseEntity<Map<String, Object>> getMyNotificationSummary() {
        String currentUserId = getCurrentUserId();
        logger.debug("Getting notification summary for user: {}", currentUserId);
        
        try {
            Map<String, Object> summary = notificationQueueService.getCurrentUserNotificationSummary();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", summary);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notification summary for user {}: {}", currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notification summary: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get notification by ID (only if belongs to current user)
     */
    @GetMapping("/my-notifications/{notificationId}")
    public ResponseEntity<Map<String, Object>> getMyNotificationById(@PathVariable String notificationId) {
        String currentUserId = getCurrentUserId();
        logger.info("Getting notification {} for user: {}", notificationId, currentUserId);
        
        try {
            NotificationQueueDTO notification = notificationQueueService.getNotificationById(notificationId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notification);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notification {} for user {}: {}", notificationId, currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notification: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Mark notification as clicked
     */
    @PutMapping("/{notificationId}/mark-clicked")
    public ResponseEntity<Map<String, Object>> markAsClicked(@PathVariable String notificationId) {
        String currentUserId = getCurrentUserId();
        logger.info("Marking notification {} as clicked for user: {}", notificationId, currentUserId);
        
        try {
            boolean success = notificationQueueService.markAsClicked(notificationId);
            
            Map<String, Object> response = new HashMap<>();
            if (success) {
                response.put("success", true);
                response.put("message", "Notification marked as clicked successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to mark notification as clicked");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
        } catch (Exception e) {
            logger.error("Error marking notification {} as clicked for user {}: {}", notificationId, currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to mark notification as clicked: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Delete notification (soft delete)
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Map<String, Object>> deleteNotification(@PathVariable String notificationId) {
        String currentUserId = getCurrentUserId();
        logger.info("Deleting notification {} for user: {}", notificationId, currentUserId);
        
        try {
            boolean success = notificationQueueService.deleteNotification(notificationId);
            
            Map<String, Object> response = new HashMap<>();
            if (success) {
                response.put("success", true);
                response.put("message", "Notification deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to delete notification");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
        } catch (Exception e) {
            logger.error("Error deleting notification {} for user {}: {}", notificationId, currentUserId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to delete notification: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // ===== ADMIN ENDPOINTS =====
    
    /**
     * Get notifications by channel (Admin only)
     */
    @GetMapping("/channel/{channel}")
    public ResponseEntity<Map<String, Object>> getNotificationsByChannel(
            @PathVariable NotificationEnums.NotificationChannel channel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Getting notifications by channel: {} (admin)", channel);
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("insertDate").descending());
            Page<NotificationQueueDTO> notifications = notificationQueueService.getNotificationsByChannel(channel, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications.getContent());
            response.put("totalPages", notifications.getTotalPages());
            response.put("totalElements", notifications.getTotalElements());
            response.put("currentPage", notifications.getNumber());
            response.put("size", notifications.getSize());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notifications by channel {}: {}", channel, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notifications by channel: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get notification statistics (Admin only)
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getNotificationStatistics() {
        logger.info("Getting notification statistics (admin)");
        
        try {
            Map<String, Object> statistics = notificationQueueService.getNotificationStatistics();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", statistics);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notification statistics: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get statistics: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get daily notification stats (Admin only)
     */
    @GetMapping("/stats/daily")
    public ResponseEntity<Map<String, Object>> getDailyStats(
            @RequestParam(defaultValue = "7") int days) {
        
        logger.info("Getting daily stats for {} days (admin)", days);
        
        try {
            Map<String, Object> dailyStats = notificationQueueService.getDailyStats(days);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", dailyStats);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting daily stats: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get daily stats: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Create notification (Admin/System only)
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createNotification(@Valid @RequestBody NotificationQueueDTO notificationDTO) {
        logger.info("Creating new notification (admin/system)");
        
        try {
            NotificationQueueDTO createdNotification = notificationQueueService.createNotification(notificationDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification created successfully");
            response.put("data", createdNotification);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            logger.error("Error creating notification: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create notification: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Update notification (Admin only)
     */
    @PutMapping("/{notificationId}")
    public ResponseEntity<Map<String, Object>> updateNotification(
            @PathVariable String notificationId,
            @Valid @RequestBody NotificationQueueDTO notificationDTO) {
        
        logger.info("Updating notification: {} (admin)", notificationId);
        
        try {
            NotificationQueueDTO updatedNotification = notificationQueueService.updateNotification(notificationId, notificationDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification updated successfully");
            response.put("data", updatedNotification);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error updating notification {}: {}", notificationId, e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update notification: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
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
}