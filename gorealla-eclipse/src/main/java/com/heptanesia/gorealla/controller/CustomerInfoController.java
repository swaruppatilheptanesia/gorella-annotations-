package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.context.CustomerContextResolver;
import com.heptanesia.gorealla.service.impl.FirebaseNotificationServiceImpl;
import com.heptanesia.gorealla.service.DeviceTokensService;
import com.heptanesia.gorealla.service.NotificationQueueService;
import com.heptanesia.gorealla.service.NotificationSettingsService;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/config")
public class CustomerInfoController {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomerInfoController.class);
    
    @Autowired
    private CustomerContextResolver customerContextResolver;
    
    @Autowired
    private FirebaseNotificationServiceImpl firebaseNotificationService;
    
    @Autowired
    private DeviceTokensService deviceTokensService;
    
    @Autowired
    private NotificationQueueService notificationQueueService;
    
    @Autowired
    private NotificationSettingsService notificationSettingsService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Value("${app.name}")
    private String appName;
    
    @Value("${app.version:1.0.0}")
    private String appVersion;
    
    @Value("${spring.profiles.active:production}")
    private String activeProfile;
    
    @Value("${notification.processing.enabled}")
    private boolean notificationProcessingEnabled;
    
    @Value("${firebase.enabled}")
    private boolean firebaseEnabled;
    
    @Value("${spring.mail.enabled}")
    private boolean emailEnabled;
    
    @Value("${sms.enabled}")
    private boolean smsEnabled;
    
    /**
     * Get comprehensive customer information for frontend initialization
     */
    @GetMapping("/customer-info")
    public ResponseEntity<Map<String, Object>> getCustomerInfo() {
        try {
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            logger.debug("Providing customer info for customer: {}", customerContext.getCustomerId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            
            // Customer Information
            Map<String, Object> customer = new HashMap<>();
            customer.put("id", customerContext.getCustomerId());
            customer.put("name", customerContext.getCustomerName());
            customer.put("subdomain", customerContext.getCustomerSubdomain());
            customer.put("environment", customerContext.getEnvironment());
            customer.put("deploymentUrl", customerContext.getDeploymentUrl());
            customer.put("databaseName", customerContext.getDatabaseName());
            response.put("customer", customer);
            
            // Application Information
            Map<String, Object> application = new HashMap<>();
            application.put("name", appName);
            application.put("version", appVersion);
            application.put("profile", activeProfile);
            application.put("timestamp", LocalDateTime.now().toString());
            response.put("application", application);
            
            // Service Status
            Map<String, Object> services = new HashMap<>();
            services.put("notifications", notificationProcessingEnabled);
            services.put("firebase", firebaseEnabled && firebaseNotificationService.isHealthy());
            services.put("email", emailEnabled);
            services.put("sms", smsEnabled);
            response.put("services", services);
            
            // Firebase Configuration
            if (firebaseEnabled && firebaseNotificationService.isHealthy()) {
                Map<String, Object> firebase = new HashMap<>();
                firebase.put("enabled", true);
                firebase.put("topics", firebaseNotificationService.getCustomerTopics(customerContext));
                firebase.put("status", "healthy");
                response.put("firebase", firebase);
            } else {
                Map<String, Object> firebase = new HashMap<>();
                firebase.put("enabled", firebaseEnabled);
                firebase.put("status", "disabled");
                response.put("firebase", firebase);
            }
            
            // User Context (if authenticated)
            try {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication != null && authentication.isAuthenticated() && 
                    !authentication.getName().equals("anonymousUser")) {
                    
                    Map<String, Object> user = new HashMap<>();
                    user.put("authenticated", true);
                    user.put("username", authentication.getName());
                    user.put("authorities", authentication.getAuthorities());
                    response.put("user", user);
                }
            } catch (Exception e) {
                logger.debug("No authenticated user context: {}", e.getMessage());
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting customer info: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get customer information: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get customer configuration for authenticated users
     */
    @GetMapping("/customer-config")
    public ResponseEntity<Map<String, Object>> getCustomerConfig() {
        try {
            String currentUserId = getCurrentUserId();
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            logger.info("Getting customer config for user: {} in customer: {}", 
                       currentUserId, customerContext.getCustomerId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            
            // Customer Context
            response.put("customerContext", buildCustomerContextResponse(customerContext));
            
            // User's Device Tokens Count
            try {
                long deviceTokenCount = deviceTokensService.getCurrentUserTokenCount();
                response.put("userDeviceTokens", deviceTokenCount);
            } catch (Exception e) {
                logger.debug("Could not get device token count: {}", e.getMessage());
                response.put("userDeviceTokens", 0);
            }
            
            // User's Unread Notifications Count
            try {
                long unreadCount = notificationQueueService.getCurrentUserUnreadCount();
                response.put("unreadNotifications", unreadCount);
            } catch (Exception e) {
                logger.debug("Could not get unread count: {}", e.getMessage());
                response.put("unreadNotifications", 0);
            }
            
            // Notification Settings Status
            try {
            	@SuppressWarnings("unchecked")
				Map<String, Object> notificationStatus = (Map<String, Object>) notificationSettingsService.getSettingsById(currentUserId);
                response.put("notificationSettings", notificationStatus);
            } catch (Exception e) {
                logger.debug("Could not get notification settings: {}", e.getMessage());
            }
            
            // Firebase Topics for User
            if (firebaseEnabled && firebaseNotificationService.isHealthy()) {
                List<String> topics = firebaseNotificationService.getCustomerTopics(customerContext);
                response.put("subscribableTopics", topics);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting customer config: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get customer configuration: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get Firebase topic information and subscription status
     */
    @GetMapping("/firebase-topics")
    public ResponseEntity<Map<String, Object>> getFirebaseTopics() {
        try {
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            logger.debug("Getting Firebase topics for customer: {}", customerContext.getCustomerId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            
            if (firebaseEnabled && firebaseNotificationService.isHealthy()) {
                Map<String, Object> firebase = firebaseNotificationService.getCustomerTopicInfo();
                response.put("data", firebase);
                
                // Add topic descriptions
                Map<String, String> topicDescriptions = new HashMap<>();
                topicDescriptions.put(
                    String.format("customer_%s", customerContext.getCustomerId()), 
                    "All notifications for " + customerContext.getCustomerName());
                topicDescriptions.put(
                    String.format("customer_%s_urgent", customerContext.getCustomerId()), 
                    "Urgent notifications for " + customerContext.getCustomerName());
                topicDescriptions.put(
                    String.format("%s_alerts", customerContext.getEnvironment()), 
                    "Environment-specific alerts for " + customerContext.getEnvironment());
                topicDescriptions.put("maintenance_alerts", "System maintenance notifications");
                
                response.put("topicDescriptions", topicDescriptions);
            } else {
                response.put("message", "Firebase is not enabled or not healthy");
                response.put("firebaseEnabled", firebaseEnabled);
                response.put("firebaseHealthy", firebaseNotificationService.isHealthy());
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting Firebase topics: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get Firebase topics: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Health check endpoint with comprehensive customer context
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        try {
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("timestamp", LocalDateTime.now().toString());
            
            // Customer Health
            Map<String, Object> customerHealth = new HashMap<>();
            customerHealth.put("id", customerContext.getCustomerId());
            customerHealth.put("name", customerContext.getCustomerName());
            customerHealth.put("environment", customerContext.getEnvironment());
            customerHealth.put("deploymentUrl", customerContext.getDeploymentUrl());
            response.put("customer", customerHealth);
            
            // Service Health
            Map<String, Object> serviceHealth = new HashMap<>();
            serviceHealth.put("notifications", notificationProcessingEnabled);
            serviceHealth.put("firebase", firebaseEnabled && firebaseNotificationService.isHealthy());
            serviceHealth.put("email", emailEnabled);
            serviceHealth.put("sms", smsEnabled);
            response.put("services", serviceHealth);
            
            // Database Health (basic check)
            Map<String, Object> databaseHealth = new HashMap<>();
            databaseHealth.put("name", customerContext.getDatabaseName());
            try {
                // Simple check - if we can get current user ID, database is working
                getCurrentUserId();
                databaseHealth.put("status", "healthy");
                databaseHealth.put("accessible", true);
            } catch (Exception e) {
                databaseHealth.put("status", "error");
                databaseHealth.put("accessible", false);
                databaseHealth.put("error", e.getMessage());
            }
            response.put("database", databaseHealth);
            
            // Application Health
            Map<String, Object> appHealth = new HashMap<>();
            appHealth.put("name", appName);
            appHealth.put("version", appVersion);
            appHealth.put("profile", activeProfile);
            response.put("application", appHealth);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error in health check: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Health check failed: " + e.getMessage());
            response.put("timestamp", LocalDateTime.now().toString());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get system capabilities and features enabled for this customer
     */
    @GetMapping("/capabilities")
    public ResponseEntity<Map<String, Object>> getSystemCapabilities() {
        try {
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            logger.debug("Getting system capabilities for customer: {}", customerContext.getCustomerId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("customerId", customerContext.getCustomerId());
            
            // Notification Capabilities
            Map<String, Object> notifications = new HashMap<>();
            notifications.put("enabled", notificationProcessingEnabled);
            notifications.put("channels", getAvailableChannels());
            notifications.put("firebase", firebaseEnabled && firebaseNotificationService.isHealthy());
            notifications.put("email", emailEnabled);
            notifications.put("sms", smsEnabled);
            notifications.put("inApp", true); // Always available
            response.put("notifications", notifications);
            
            // Firebase Capabilities
            if (firebaseEnabled) {
                Map<String, Object> firebase = new HashMap<>();
                firebase.put("enabled", true);
                firebase.put("healthy", firebaseNotificationService.isHealthy());
                firebase.put("pushNotifications", true);
                firebase.put("topicSubscriptions", true);
                firebase.put("customerTopics", firebaseNotificationService.getCustomerTopics(customerContext).size());
                response.put("firebase", firebase);
            }
            
            // Feature Flags (could be extended based on customer tier)
            Map<String, Object> features = new HashMap<>();
            features.put("multiDeviceSupport", true);
            features.put("notificationSettings", true);
            features.put("deviceTokenManagement", true);
            features.put("notificationHistory", true);
            features.put("realTimeUpdates", firebaseEnabled);
            response.put("features", features);
            
            // Environment Specific Capabilities
            Map<String, Object> environment = new HashMap<>();
            environment.put("name", customerContext.getEnvironment());
            environment.put("debugging", !"production".equals(customerContext.getEnvironment()));
            environment.put("logging", true);
            environment.put("monitoring", true);
            response.put("environment", environment);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting system capabilities: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get system capabilities: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Initialize customer session - called when frontend starts
     */
	@PostMapping("/initialize-session")
    public ResponseEntity<Map<String, Object>> initializeCustomerSession(@RequestBody(required = false) Map<String, Object> initData) {
        try {
            String currentUserId = getCurrentUserId();
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            logger.info("Initializing customer session for user: {} in customer: {}", 
                       currentUserId, customerContext.getCustomerId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("sessionId", java.util.UUID.randomUUID().toString());
            response.put("timestamp", LocalDateTime.now().toString());
            
            // Customer Session Data
            Map<String, Object> session = new HashMap<>();
            session.put("customerId", customerContext.getCustomerId());
            session.put("customerName", customerContext.getCustomerName());
            session.put("environment", customerContext.getEnvironment());
            session.put("deploymentUrl", customerContext.getDeploymentUrl());
            session.put("userId", currentUserId);
            response.put("session", session);
            
            // System Configuration
            Map<String, Object> config = new HashMap<>();
            config.put("notificationsEnabled", notificationProcessingEnabled);
            config.put("firebaseEnabled", firebaseEnabled && firebaseNotificationService.isHealthy());
            config.put("channels", getAvailableChannels());
            response.put("config", config);
            
            // Firebase Initialization Data
            if (firebaseEnabled && firebaseNotificationService.isHealthy()) {
                Map<String, Object> firebase = new HashMap<>();
                firebase.put("topics", firebaseNotificationService.getCustomerTopics(customerContext));
                firebase.put("autoSubscribe", true);
                response.put("firebase", firebase);
            }
            
            // User Preferences (if available)
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> preferences = (Map<String, Object>) notificationSettingsService.getSettingsById(currentUserId);
                response.put("userPreferences", preferences);
            } catch (Exception e) {
                logger.debug("No user preferences available: {}", e.getMessage());
            }
            
            // Device Information (from request)
            if (initData != null && initData.containsKey("deviceInfo")) {
                response.put("deviceInfo", initData.get("deviceInfo"));
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error initializing customer session: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to initialize session: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Validate customer context in JWT token
     */
    @GetMapping("/validate-context")
    public ResponseEntity<Map<String, Object>> validateCustomerContext(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            Map<String, Object> response = new HashMap<>();
            
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            boolean contextValid = customerContextResolver.validateCustomerContext();
            
            response.put("success", true);
            response.put("contextValid", contextValid);
            response.put("customerContext", buildCustomerContextResponse(customerContext));
            
            // JWT Token Analysis (if provided)
            if (authHeader != null) {
                try {
                    String token = jwtUtil.getTokenFromHeader(authHeader);
                    if (token != null && jwtUtil.validateToken(token)) {
                        String tokenCustomerId = jwtUtil.extractCustomerId(token);
                        String tokenCustomerName = jwtUtil.extractCustomerName(token);
                        
                        Map<String, Object> tokenInfo = new HashMap<>();
                        tokenInfo.put("customerId", tokenCustomerId);
                        tokenInfo.put("customerName", tokenCustomerName);
                        tokenInfo.put("matches", customerContext.getCustomerId().equals(tokenCustomerId));
                        response.put("tokenContext", tokenInfo);
                    }
                } catch (Exception e) {
                    logger.debug("Could not analyze JWT token: {}", e.getMessage());
                }
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error validating customer context: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to validate context: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get notification channels available for this customer
     */
    @GetMapping("/notification-channels")
    public ResponseEntity<Map<String, Object>> getNotificationChannels() {
        try {
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("customerId", customerContext.getCustomerId());
            
            List<Map<String, Object>> channels = getAvailableChannels();
            response.put("channels", channels);
            
            // Channel-specific configuration
            Map<String, Object> channelConfig = new HashMap<>();
            
            if (firebaseEnabled && firebaseNotificationService.isHealthy()) {
                Map<String, Object> pushConfig = new HashMap<>();
                pushConfig.put("topics", firebaseNotificationService.getCustomerTopics(customerContext));
                pushConfig.put("autoSubscribe", true);
                channelConfig.put("push", pushConfig);
            }
            
            if (emailEnabled) {
                Map<String, Object> emailConfig = new HashMap<>();
                emailConfig.put("templatesEnabled", true);
                emailConfig.put("htmlSupport", true);
                channelConfig.put("email", emailConfig);
            }
            
            response.put("channelConfig", channelConfig);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting notification channels: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notification channels: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    // ===== HELPER METHODS =====
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null && authentication.isAuthenticated()) {
            	CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
                // HITS 20250827
                // return authentication.getName();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.debug("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    private Map<String, Object> buildCustomerContextResponse(CustomerContextResolver.CustomerContext customerContext) {
        Map<String, Object> context = new HashMap<>();
        context.put("customerId", customerContext.getCustomerId());
        context.put("customerName", customerContext.getCustomerName());
        context.put("customerSubdomain", customerContext.getCustomerSubdomain());
        context.put("environment", customerContext.getEnvironment());
        context.put("deploymentUrl", customerContext.getDeploymentUrl());
        context.put("databaseName", customerContext.getDatabaseName());
        return context;
    }
    
    private List<Map<String, Object>> getAvailableChannels() {
        List<Map<String, Object>> channels = new java.util.ArrayList<>();
        
        // In-App (always available)
        Map<String, Object> inApp = new HashMap<>();
        inApp.put("type", "InApp");
        inApp.put("enabled", true);
        inApp.put("name", "In-App Notifications");
        inApp.put("description", "Notifications shown within the application");
        channels.add(inApp);
        
        // Push Notifications
        if (firebaseEnabled) {
            Map<String, Object> push = new HashMap<>();
            push.put("type", "Push");
            push.put("enabled", firebaseNotificationService.isHealthy());
            push.put("name", "Push Notifications");
            push.put("description", "Mobile and desktop push notifications");
            channels.add(push);
        }
        
        // Email
        if (emailEnabled) {
            Map<String, Object> email = new HashMap<>();
            email.put("type", "Email");
            email.put("enabled", true);
            email.put("name", "Email Notifications");
            email.put("description", "Notifications sent via email");
            channels.add(email);
        }
        
        // SMS
        if (smsEnabled) {
            Map<String, Object> sms = new HashMap<>();
            sms.put("type", "SMS");
            sms.put("enabled", true);
            sms.put("name", "SMS Notifications");
            sms.put("description", "Notifications sent via text message");
            channels.add(sms);
        }
        
        return channels;
    }
}