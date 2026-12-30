package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.model.NotificationQueue;
import com.heptanesia.gorealla.model.NotificationEnums;

/**
 * Base interface for all notification channel processors
 */
public interface NotificationProcessor {
    
    /**
     * Get the notification channel this processor handles
     */
    NotificationEnums.NotificationChannel getSupportedChannel();
    
    /**
     * Process and send a notification
     * @param notification The notification to process
     * @return true if sent successfully, false otherwise
     */
    boolean processNotification(NotificationQueue notification);
    
    /**
     * Check if this processor can handle the given notification
     */
    boolean canProcess(NotificationQueue notification);
    
    /**
     * Validate notification before processing
     */
    boolean validateNotification(NotificationQueue notification);
    
    /**
     * Get estimated processing time in milliseconds
     */
    long getEstimatedProcessingTime();
    
    /**
     * Check if the processor is currently available/healthy
     */
    boolean isHealthy();
    
    /**
     * Get processor-specific configuration or status
     */
    String getProcessorStatus();
}