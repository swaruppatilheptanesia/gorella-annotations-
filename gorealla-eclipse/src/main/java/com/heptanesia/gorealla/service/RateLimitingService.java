package com.heptanesia.gorealla.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class RateLimitingService {
    
    private static final Logger logger = LoggerFactory.getLogger(RateLimitingService.class);
    
    @Value("${notification.rate-limit.enabled:true}")
    private boolean rateLimitEnabled;
    
    @Value("${notification.rate-limit.per-user-per-minute:10}")
    private int maxNotificationsPerUserPerMinute;
    
    @Value("${notification.rate-limit.per-user-per-hour:100}")
    private int maxNotificationsPerUserPerHour;
    
    // In-memory storage for rate limiting counters
    // In production, consider using Redis for distributed systems
    private final ConcurrentMap<String, UserRateLimit> userRateLimits = new ConcurrentHashMap<>();
    
    /**
     * Check if user has exceeded rate limits
     */
    public boolean isRateLimitExceeded(String userId, String channel) {
        if (!rateLimitEnabled) {
            return false;
        }
        
        String key = userId + ":" + channel;
        UserRateLimit rateLimit = userRateLimits.computeIfAbsent(key, k -> new UserRateLimit());
        
        LocalDateTime now = LocalDateTime.now();
        
        // Clean up old entries
        rateLimit.cleanupOldEntries(now);
        
        // Check minute limit
        long minuteCount = rateLimit.getCountInLastMinute(now);
        if (minuteCount >= maxNotificationsPerUserPerMinute) {
            logger.warn("Rate limit exceeded for user {} on channel {}: {} notifications in last minute", 
                       userId, channel, minuteCount);
            return true;
        }
        
        // Check hour limit
        long hourCount = rateLimit.getCountInLastHour(now);
        if (hourCount >= maxNotificationsPerUserPerHour) {
            logger.warn("Rate limit exceeded for user {} on channel {}: {} notifications in last hour", 
                       userId, channel, hourCount);
            return true;
        }
        
        return false;
    }
    
    /**
     * Record a notification sent to user
     */
    public void recordNotificationSent(String userId, String channel) {
        if (!rateLimitEnabled) {
            return;
        }
        
        String key = userId + ":" + channel;
        UserRateLimit rateLimit = userRateLimits.computeIfAbsent(key, k -> new UserRateLimit());
        
        rateLimit.addNotification(LocalDateTime.now());
        
        logger.debug("Recorded notification for user {} on channel {}. Current counts: {}min, {}hour", 
                    userId, channel, 
                    rateLimit.getCountInLastMinute(LocalDateTime.now()),
                    rateLimit.getCountInLastHour(LocalDateTime.now()));
    }
    
    /**
     * Get current rate limit status for user
     */
    public RateLimitStatus getRateLimitStatus(String userId, String channel) {
        if (!rateLimitEnabled) {
            return new RateLimitStatus(false, 0, 0, maxNotificationsPerUserPerMinute, maxNotificationsPerUserPerHour);
        }
        
        String key = userId + ":" + channel;
        UserRateLimit rateLimit = userRateLimits.get(key);
        
        if (rateLimit == null) {
            return new RateLimitStatus(false, 0, 0, maxNotificationsPerUserPerMinute, maxNotificationsPerUserPerHour);
        }
        
        LocalDateTime now = LocalDateTime.now();
        rateLimit.cleanupOldEntries(now);
        
        long minuteCount = rateLimit.getCountInLastMinute(now);
        long hourCount = rateLimit.getCountInLastHour(now);
        boolean isExceeded = minuteCount >= maxNotificationsPerUserPerMinute || hourCount >= maxNotificationsPerUserPerHour;
        
        return new RateLimitStatus(isExceeded, minuteCount, hourCount, maxNotificationsPerUserPerMinute, maxNotificationsPerUserPerHour);
    }
    
    /**
     * Reset rate limits for a user (admin function)
     */
    public void resetRateLimits(String userId, String channel) {
        String key = userId + ":" + channel;
        userRateLimits.remove(key);
        logger.info("Rate limits reset for user {} on channel {}", userId, channel);
    }
    
    /**
     * Reset all rate limits (admin function)
     */
    public void resetAllRateLimits() {
        userRateLimits.clear();
        logger.info("All rate limits reset");
    }
    
    /**
     * Get current rate limiting configuration
     */
    public RateLimitConfig getConfiguration() {
        return new RateLimitConfig(rateLimitEnabled, maxNotificationsPerUserPerMinute, maxNotificationsPerUserPerHour);
    }
    
    /**
     * Update rate limiting configuration (runtime configuration change)
     */
    public void updateConfiguration(boolean enabled, int perMinute, int perHour) {
        this.rateLimitEnabled = enabled;
        this.maxNotificationsPerUserPerMinute = perMinute;
        this.maxNotificationsPerUserPerHour = perHour;
        logger.info("Rate limiting configuration updated: enabled={}, perMinute={}, perHour={}", 
                   enabled, perMinute, perHour);
    }
    
    /**
     * Internal class to track user notification counts
     */
    private static class UserRateLimit {
        private final ConcurrentMap<LocalDateTime, Integer> notificationTimes = new ConcurrentHashMap<>();
        
        void addNotification(LocalDateTime time) {
            // Round to nearest second for grouping
            LocalDateTime roundedTime = time.truncatedTo(ChronoUnit.SECONDS);
            notificationTimes.merge(roundedTime, 1, Integer::sum);
        }
        
        long getCountInLastMinute(LocalDateTime now) {
            LocalDateTime oneMinuteAgo = now.minus(1, ChronoUnit.MINUTES);
            return notificationTimes.entrySet().stream()
                    .filter(entry -> entry.getKey().isAfter(oneMinuteAgo))
                    .mapToLong(entry -> entry.getValue())
                    .sum();
        }
        
        long getCountInLastHour(LocalDateTime now) {
            LocalDateTime oneHourAgo = now.minus(1, ChronoUnit.HOURS);
            return notificationTimes.entrySet().stream()
                    .filter(entry -> entry.getKey().isAfter(oneHourAgo))
                    .mapToLong(entry -> entry.getValue())
                    .sum();
        }
        
        void cleanupOldEntries(LocalDateTime now) {
            LocalDateTime cutoff = now.minus(1, ChronoUnit.HOURS);
            notificationTimes.entrySet().removeIf(entry -> entry.getKey().isBefore(cutoff));
        }
    }
    
    /**
     * Rate limit status response
     */
    public static class RateLimitStatus {
        private final boolean isExceeded;
        private final long currentMinuteCount;
        private final long currentHourCount;
        private final int maxPerMinute;
        private final int maxPerHour;
        
        public RateLimitStatus(boolean isExceeded, long currentMinuteCount, long currentHourCount, 
                              int maxPerMinute, int maxPerHour) {
            this.isExceeded = isExceeded;
            this.currentMinuteCount = currentMinuteCount;
            this.currentHourCount = currentHourCount;
            this.maxPerMinute = maxPerMinute;
            this.maxPerHour = maxPerHour;
        }
        
        // Getters
        public boolean isExceeded() { return isExceeded; }
        public long getCurrentMinuteCount() { return currentMinuteCount; }
        public long getCurrentHourCount() { return currentHourCount; }
        public int getMaxPerMinute() { return maxPerMinute; }
        public int getMaxPerHour() { return maxPerHour; }
        
        public long getRemainingMinute() { return Math.max(0, maxPerMinute - currentMinuteCount); }
        public long getRemainingHour() { return Math.max(0, maxPerHour - currentHourCount); }
    }
    
    /**
     * Rate limit configuration response
     */
    public static class RateLimitConfig {
        private final boolean enabled;
        private final int maxPerMinute;
        private final int maxPerHour;
        
        public RateLimitConfig(boolean enabled, int maxPerMinute, int maxPerHour) {
            this.enabled = enabled;
            this.maxPerMinute = maxPerMinute;
            this.maxPerHour = maxPerHour;
        }
        
        // Getters
        public boolean isEnabled() { return enabled; }
        public int getMaxPerMinute() { return maxPerMinute; }
        public int getMaxPerHour() { return maxPerHour; }
    }
}