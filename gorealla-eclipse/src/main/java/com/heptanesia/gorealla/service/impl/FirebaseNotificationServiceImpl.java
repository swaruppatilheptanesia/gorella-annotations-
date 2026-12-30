package com.heptanesia.gorealla.service.impl;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.*;
import com.heptanesia.gorealla.config.FirebaseConfig;
import com.heptanesia.gorealla.context.CustomerContextResolver;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.model.DeviceTokens;
import com.heptanesia.gorealla.repository.DeviceTokensRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class FirebaseNotificationServiceImpl {
    
    private static final Logger logger = LoggerFactory.getLogger(FirebaseNotificationServiceImpl.class);
    
    @Autowired(required = false)
    private FirebaseApp firebaseApp;
    
    @Autowired
    private DeviceTokensRepository deviceTokensRepository;
    
    @Autowired
    private FirebaseConfig.FirebaseProperties firebaseProperties;
    
    @Autowired
    private CustomerContextResolver customerContextResolver;
    
    @SuppressWarnings("unused")
	@Autowired
    private ObjectMapper objectMapper;
    
    @Value("${app.name:Gorealla}")
    private String appName;
    
    // Topic naming patterns
    private static final String CUSTOMER_TOPIC_PATTERN = "customer_%s";
    private static final String CUSTOMER_URGENT_TOPIC_PATTERN = "customer_%s_urgent";
    private static final String ENVIRONMENT_TOPIC_PATTERN = "%s_alerts";
    private static final String GLOBAL_MAINTENANCE_TOPIC = "maintenance_alerts";
    @SuppressWarnings("unused")
	private static final String GLOBAL_SECURITY_TOPIC = "security_updates";
    
    /**
     * Send push notification to user with customer context
     */
    public boolean sendPushNotificationToUser(String userId, String title, String body, Map<String, Object> data) {
        logger.info("Sending push notification to user: {} for customer: {}", 
                   userId, customerContextResolver.getCurrentCustomerId());
        
        try {
            if (!isFirebaseAvailable()) {
                logger.info("Firebase not available - MOCK push notification sent to user: {}", userId);
                return true;
            }
            
            // Get customer context
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            // Add customer context to notification data
            if (data == null) {
                data = new HashMap<>();
            }
            enhanceDataWithCustomerContext(data, customerContext);
            
            // Get active device tokens for user
            List<DeviceTokens> deviceTokens = deviceTokensRepository
                .findByOwnerTypeAndOwnerIdAndIsActiveAndActiveFlag(
                    NotificationEnums.SubscriberType.User, userId, true, true);
            
            if (deviceTokens.isEmpty()) {
                logger.warn("No active device tokens found for user: {} in customer: {}", 
                           userId, customerContext.getCustomerId());
                return false;
            }
            
            boolean allSent = true;
            for (DeviceTokens deviceToken : deviceTokens) {
                if (!sendToDevice(deviceToken.getDeviceToken(), deviceToken.getDeviceType().name(), 
                                title, body, data, customerContext)) {
                    allSent = false;
                }
            }
            
            return allSent;
            
        } catch (Exception e) {
            logger.error("Error sending push notification to user {}: {}", userId, e.getMessage());
            return false;
        }
    }
    
    /**
     * Send push notification to stakeholder with customer context
     */
    public boolean sendPushNotificationToStakeholder(String stakeholderId, String title, 
                                                   String body, Map<String, Object> data) {
        logger.info("Sending push notification to stakeholder: {} for customer: {}", 
                   stakeholderId, customerContextResolver.getCurrentCustomerId());
        
        try {
            if (!isFirebaseAvailable()) {
                logger.info("Firebase not available - MOCK push notification sent to stakeholder: {}", stakeholderId);
                return true;
            }
            
            // Get customer context
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            // Add customer context to notification data
            if (data == null) {
                data = new HashMap<>();
            }
            enhanceDataWithCustomerContext(data, customerContext);
            
            // Get active device tokens for stakeholder
            // 20250827 changed the NotificationEnums.SubscriberType.Stakeholder to User
            // Important change - As all data is going in deviceTokens as User only
            List<DeviceTokens> deviceTokens = deviceTokensRepository
                .findByOwnerTypeAndOwnerIdAndIsActiveAndActiveFlag(
                    NotificationEnums.SubscriberType.User, stakeholderId, true, true);
            
            if (deviceTokens.isEmpty()) {
                logger.warn("No active device tokens found for stakeholder: {} in customer: {}", 
                           stakeholderId, customerContext.getCustomerId());
                return false;
            }
            
            boolean allSent = true;
            for (DeviceTokens deviceToken : deviceTokens) {
                if (!sendToDevice(deviceToken.getDeviceToken(), deviceToken.getDeviceType().name(), 
                                title, body, data, customerContext)) {
                    allSent = false;
                }
            }
            
            return allSent;
            
        } catch (Exception e) {
            logger.error("Error sending push notification to stakeholder {}: {}", stakeholderId, e.getMessage());
            return false;
        }
    }
    
    /**
     * Send push notification by recipient type
     */
    public boolean sendPushNotification(NotificationEnums.SubscriberType recipientType, String recipientId, 
                                       String title, String body, Map<String, Object> data) {
        
        return switch (recipientType) {
            case User -> sendPushNotificationToUser(recipientId, title, body, data);
            case Stakeholder -> sendPushNotificationToStakeholder(recipientId, title, body, data);
            case ExternalPerson -> sendPushNotification(recipientType, recipientId, title, body, data);
        };
    }
    
    /**
     * Send notification to multiple devices (batch send)
     */
    public BatchResponse sendToMultipleDevices(List<String> deviceTokens, String title, String body, 
                                              Map<String, Object> data) {
        try {
            if (!isFirebaseAvailable()) {
                logger.info("Firebase not available - MOCK batch notification sent to {} devices", deviceTokens.size());
                return createMockBatchResponse(deviceTokens.size(), true);
            }
            
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            if (data == null) {
                data = new HashMap<>();
            }
            enhanceDataWithCustomerContext(data, customerContext);
            
            // Build multicast message
            MulticastMessage message = buildMulticastMessage(deviceTokens, title, body, data);
            
            // Send batch message
            FirebaseMessaging messaging = FirebaseMessaging.getInstance(firebaseApp);
            @SuppressWarnings("deprecation")
			BatchResponse response = messaging.sendMulticast(message);
            
            logger.info("Batch notification sent: {} successful, {} failed out of {} total for customer: {}", 
                       response.getSuccessCount(), response.getFailureCount(), 
                       deviceTokens.size(), customerContext.getCustomerId());
            
            // Handle failed tokens
            handleFailedTokens(response, deviceTokens);
            
            return response;
            
        } catch (Exception e) {
            logger.error("Error sending batch notification: {}", e.getMessage());
            return createMockBatchResponse(deviceTokens.size(), false);
        }
    }
    
    /**
     * Send notification to customer topic (broadcast to all customer users)
     */
    public boolean sendToCustomerTopic(String title, String body, Map<String, Object> data, boolean urgent) {
        CustomerContextResolver.CustomerContext customerContext = 
            customerContextResolver.getCurrentCustomerContext();
        
        String topic = urgent ? 
            String.format(CUSTOMER_URGENT_TOPIC_PATTERN, customerContext.getCustomerId()) :
            String.format(CUSTOMER_TOPIC_PATTERN, customerContext.getCustomerId());
        
        logger.info("Sending topic notification to: {} for customer: {}", topic, customerContext.getCustomerId());
        
        // Add customer context to data
        if (data == null) {
            data = new HashMap<>();
        }
        enhanceDataWithCustomerContext(data, customerContext);
        
        return sendToTopic(topic, title, body, data);
    }
    
    /**
     * Send to global maintenance topic (all customers)
     */
    public boolean sendGlobalMaintenanceNotification(String title, String body, Map<String, Object> data) {
        logger.info("Sending global maintenance notification");
        
        CustomerContextResolver.CustomerContext customerContext = 
            customerContextResolver.getCurrentCustomerContext();
        
        if (data == null) {
            data = new HashMap<>();
        }
        enhanceDataWithCustomerContext(data, customerContext);
        data.put("notificationType", "maintenance");
        
        return sendToTopic(GLOBAL_MAINTENANCE_TOPIC, title, body, data);
    }
    
    /**
     * Send to environment-specific topic
     */
    public boolean sendEnvironmentNotification(String title, String body, Map<String, Object> data) {
        CustomerContextResolver.CustomerContext customerContext = 
            customerContextResolver.getCurrentCustomerContext();
        
        String topic = String.format(ENVIRONMENT_TOPIC_PATTERN, customerContext.getEnvironment());
        
        logger.info("Sending environment notification to: {} for customer: {}", 
                   topic, customerContext.getCustomerId());
        
        if (data == null) {
            data = new HashMap<>();
        }
        enhanceDataWithCustomerContext(data, customerContext);
        
        return sendToTopic(topic, title, body, data);
    }
    
    /**
     * Subscribe device to customer-specific topics
     */
    public void subscribeDeviceToCustomerTopics(String deviceToken) {
        try {
            if (!isFirebaseAvailable()) {
                logger.debug("Firebase not available - MOCK topic subscription for device: {}...", 
                           deviceToken.substring(0, Math.min(10, deviceToken.length())));
                return;
            }
            
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            List<String> topics = getCustomerTopics(customerContext);
            FirebaseMessaging messaging = FirebaseMessaging.getInstance(firebaseApp);
            
            for (String topic : topics) {
                messaging.subscribeToTopic(Collections.singletonList(deviceToken), topic);
            }
            
            logger.info("Device {}... subscribed to {} customer topics for customer: {}", 
                       deviceToken.substring(0, Math.min(10, deviceToken.length())), 
                       topics.size(), 
                       customerContext.getCustomerId());
                       
        } catch (Exception e) {
            logger.error("Failed to subscribe device to customer topics: {}", e.getMessage());
        }
    }
    
    /**
     * Unsubscribe device from customer-specific topics
     */
    public void unsubscribeDeviceFromCustomerTopics(String deviceToken) {
        try {
            if (!isFirebaseAvailable()) {
                logger.debug("Firebase not available - MOCK topic unsubscription for device: {}...", 
                           deviceToken.substring(0, Math.min(10, deviceToken.length())));
                return;
            }
            
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            List<String> topics = getCustomerTopics(customerContext);
            FirebaseMessaging messaging = FirebaseMessaging.getInstance(firebaseApp);
            
            for (String topic : topics) {
                messaging.unsubscribeFromTopic(Collections.singletonList(deviceToken), topic);
            }
            
            logger.info("Device {}... unsubscribed from customer topics for customer: {}", 
                       deviceToken.substring(0, Math.min(10, deviceToken.length())), 
                       customerContext.getCustomerId());
                       
        } catch (Exception e) {
            logger.error("Failed to unsubscribe device from customer topics: {}", e.getMessage());
        }
    }
    
    /**
     * Get list of customer-specific topics
     */
    public List<String> getCustomerTopics(CustomerContextResolver.CustomerContext customerContext) {
        return Arrays.asList(
            String.format(CUSTOMER_TOPIC_PATTERN, customerContext.getCustomerId()),
            String.format(CUSTOMER_URGENT_TOPIC_PATTERN, customerContext.getCustomerId()),
            String.format(ENVIRONMENT_TOPIC_PATTERN, customerContext.getEnvironment()),
            GLOBAL_MAINTENANCE_TOPIC
        );
    }
    
    /**
     * Send notification to specific device token with customer context
     */
    private boolean sendToDevice(String deviceToken, String deviceType, String title, String body, 
                               Map<String, Object> data, CustomerContextResolver.CustomerContext customerContext) {
        try {
            if (!isFirebaseAvailable()) {
                logger.debug("Firebase not available - MOCK push sent to device type: {}", deviceType);
                return true;
            }
            
            // Build Firebase message
            Message message = buildFirebaseMessage(deviceToken, deviceType, title, body, data, customerContext);
            
            // Send message using Firebase Admin SDK
            FirebaseMessaging messaging = FirebaseMessaging.getInstance(firebaseApp);
            String response = messaging.send(message);
            
            logger.debug("Push notification sent successfully to device token: {}... for customer: {} (Message ID: {})", 
                       deviceToken.substring(0, Math.min(10, deviceToken.length())),
                       customerContext.getCustomerId(), response);
            
            // Update device token last used date
            updateDeviceTokenLastUsed(deviceToken);
            
            return true;
            
        } catch (FirebaseMessagingException e) {
            logger.error("Firebase messaging error for device token {} in customer {}: {} - {}", 
                        deviceToken.substring(0, Math.min(10, deviceToken.length())), 
                        customerContext.getCustomerId(), e.getErrorCode(), e.getMessage());
            
            // Handle specific error codes
            handleFirebaseMessagingError(e, deviceToken);
            
            return false;
        } catch (Exception e) {
            logger.error("Error sending push to device token {} for customer {}: {}", 
                        deviceToken.substring(0, Math.min(10, deviceToken.length())), 
                        customerContext.getCustomerId(), e.getMessage());
            return false;
        }
    }
    
    /**
     * Send to topic using Firebase Admin SDK
     */
    private boolean sendToTopic(String topic, String title, String body, Map<String, Object> data) {
        try {
            if (!isFirebaseAvailable()) {
                logger.info("Firebase not available - MOCK topic notification sent to: {}", topic);
                return true;
            }
            
            // Build topic message
            Message message = buildTopicMessage(topic, title, body, data);
            
            // Send message
            FirebaseMessaging messaging = FirebaseMessaging.getInstance(firebaseApp);
            String response = messaging.send(message);
            
            logger.info("Topic notification sent successfully to '{}' (Message ID: {})", topic, response);
            return true;
            
        } catch (FirebaseMessagingException e) {
            logger.error("Firebase messaging error for topic {}: {} - {}", topic, e.getErrorCode(), e.getMessage());
            return false;
        } catch (Exception e) {
            logger.error("Error sending topic notification to {}: {}", topic, e.getMessage());
            return false;
        }
    }
    
    /**
     * Build Firebase message for individual device
     */
    private Message buildFirebaseMessage(String deviceToken, String deviceType, String title, String body, 
                                       Map<String, Object> customData, CustomerContextResolver.CustomerContext customerContext) {
        
        // Build notification
        Notification notification = Notification.builder()
            .setTitle(truncateText(title, 65))
            .setBody(truncateText(stripHtmlTags(body), 240))
            .build();
        
        // Build data payload
        Map<String, String> dataPayload = new HashMap<>();
        dataPayload.put("app", appName);
        dataPayload.put("timestamp", LocalDateTime.now().toString());
        dataPayload.put("click_action", "FLUTTER_NOTIFICATION_CLICK");
        
        // Add customer context to data payload
        dataPayload.put("customerId", customerContext.getCustomerId());
        dataPayload.put("customerName", customerContext.getCustomerName());
        dataPayload.put("deploymentUrl", customerContext.getDeploymentUrl());
        dataPayload.put("environment", customerContext.getEnvironment());
        
        // Add custom data (convert to strings)
        if (customData != null && !customData.isEmpty()) {
            for (Map.Entry<String, Object> entry : customData.entrySet()) {
                dataPayload.put(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        
        // Build platform-specific configs
        Message.Builder messageBuilder = Message.builder()
            .setToken(deviceToken)
            .setNotification(notification)
            .putAllData(dataPayload);
        
        // Add platform-specific configurations
        if ("Android".equalsIgnoreCase(deviceType)) {
            AndroidConfig androidConfig = AndroidConfig.builder()
                .setNotification(AndroidNotification.builder()
                    .setIcon("ic_notification")
                    .setColor("#007bff")
                    .setSound("default")
                    .build())
                .setPriority(AndroidConfig.Priority.HIGH)
                .setTtl(86400000L) // 24 hours in milliseconds
                .build();
            
            messageBuilder.setAndroidConfig(androidConfig);
            
        } else if ("iOS".equalsIgnoreCase(deviceType)) {
            ApnsConfig apnsConfig = ApnsConfig.builder()
                .setAps(Aps.builder()
                    .setSound("default")
                    .setBadge(1)
                    .build())
                .build();
            
            messageBuilder.setApnsConfig(apnsConfig);
        }
        
        return messageBuilder.build();
    }
    
    /**
     * Build Firebase message for topic
     */
    private Message buildTopicMessage(String topic, String title, String body, Map<String, Object> data) {
        // Build notification
        Notification notification = Notification.builder()
            .setTitle(title)
            .setBody(body)
            .build();
        
        // Build data payload
        Map<String, String> dataPayload = new HashMap<>();
        if (data != null) {
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                dataPayload.put(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        
        return Message.builder()
            .setTopic(topic)
            .setNotification(notification)
            .putAllData(dataPayload)
            .build();
    }
    
    /**
     * Build multicast message for batch sending
     */
    private MulticastMessage buildMulticastMessage(List<String> tokens, String title, String body, Map<String, Object> data) {
        // Build notification
        Notification notification = Notification.builder()
            .setTitle(truncateText(title, 65))
            .setBody(truncateText(stripHtmlTags(body), 240))
            .build();
        
        // Build data payload
        Map<String, String> dataPayload = new HashMap<>();
        if (data != null) {
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                dataPayload.put(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        
        return MulticastMessage.builder()
            .addAllTokens(tokens)
            .setNotification(notification)
            .putAllData(dataPayload)
            .build();
    }
    
    /**
     * Handle Firebase messaging errors
     */
    private void handleFirebaseMessagingError(FirebaseMessagingException e, String deviceToken) {
        String errorCode = e.getErrorCode().toString();
        
        switch (errorCode) {
            case "INVALID_REGISTRATION_TOKEN":
            case "REGISTRATION_TOKEN_NOT_REGISTERED":
                logger.warn("Invalid or unregistered token, deactivating: {}...", 
                           deviceToken.substring(0, Math.min(10, deviceToken.length())));
                deactivateInvalidDeviceToken(deviceToken);
                break;
                
            case "MESSAGE_RATE_EXCEEDED":
                logger.warn("Message rate exceeded for token: {}...", 
                           deviceToken.substring(0, Math.min(10, deviceToken.length())));
                break;
                
            case "DEVICE_MESSAGE_RATE_EXCEEDED":
                logger.warn("Device message rate exceeded for token: {}...", 
                           deviceToken.substring(0, Math.min(10, deviceToken.length())));
                break;
                
            case "TOPICS_MESSAGE_RATE_EXCEEDED":
                logger.warn("Topics message rate exceeded");
                break;
                
            case "INVALID_PACKAGE_NAME":
                logger.error("Invalid package name for token: {}...", 
                           deviceToken.substring(0, Math.min(10, deviceToken.length())));
                break;
                
            default:
                logger.error("Firebase messaging error [{}]: {}", errorCode, e.getMessage());
        }
    }
    
    /**
     * Handle failed tokens in batch response
     */
    private void handleFailedTokens(BatchResponse batchResponse, List<String> deviceTokens) {
        if (batchResponse.getFailureCount() > 0) {
            List<SendResponse> responses = batchResponse.getResponses();
            for (int i = 0; i < responses.size(); i++) {
                SendResponse response = responses.get(i);
                if (!response.isSuccessful()) {
                    String deviceToken = deviceTokens.get(i);
                    FirebaseMessagingException exception = response.getException();
                    if (exception != null) {
                        handleFirebaseMessagingError(exception, deviceToken);
                    }
                }
            }
        }
    }
    
    /**
     * Create mock batch response for testing
     */
    private BatchResponse createMockBatchResponse(int totalCount, boolean success) {
        // This is a simplified mock - in reality you'd need to create actual SendResponse objects
        logger.info("Created mock batch response: {} total, success: {}", totalCount, success);
        return null; // In a real implementation, you'd create a proper mock BatchResponse
    }
    
    /**
     * Enhance notification data with customer context
     */
    private void enhanceDataWithCustomerContext(Map<String, Object> data, 
                                               CustomerContextResolver.CustomerContext customerContext) {
        data.put("customerId", customerContext.getCustomerId());
        data.put("customerName", customerContext.getCustomerName());
        data.put("deploymentUrl", customerContext.getDeploymentUrl());
        data.put("environment", customerContext.getEnvironment());
        data.put("timestamp", LocalDateTime.now().toString());
    }
    
    /**
     * Check if Firebase is available and properly initialized
     */
    private boolean isFirebaseAvailable() {
        return firebaseProperties.isEnabled() && firebaseApp != null;
    }
    
    // ===== DEVICE TOKEN MANAGEMENT =====
    
    /**
     * Register device token for user with customer context
     */
    public boolean registerUserDeviceToken(String userId, String deviceToken, String deviceType, 
                                          String deviceModel, String appVersion) {
        try {
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            logger.info("Registering device token for user: {} in customer: {}", 
                       userId, customerContext.getCustomerId());
            
            // Check if token already exists for this user
            boolean tokenExists = deviceTokensRepository.existsByOwnerTypeAndOwnerIdAndDeviceTokenAndActiveFlag(
                NotificationEnums.SubscriberType.User, userId, deviceToken, true);
            
            if (tokenExists) {
                // Update existing token's last used date
                Optional<DeviceTokens> existingToken = deviceTokensRepository
                    .findByOwnerTypeAndOwnerIdAndDeviceTokenAndActiveFlag(
                        NotificationEnums.SubscriberType.User, userId, deviceToken, true);
                
                if (existingToken.isPresent()) {
                    deviceTokensRepository.updateLastUsedDate(existingToken.get().getRecCode());
                    logger.debug("Updated existing device token for user: {} in customer: {}", 
                               userId, customerContext.getCustomerId());
                }
            } else {
                // Create new DeviceTokens entity and save
                DeviceTokens newToken = new DeviceTokens();
                newToken.setRecCode(UUID.randomUUID().toString());
                newToken.setOwnerType(NotificationEnums.SubscriberType.User);
                newToken.setOwnerId(userId);
                newToken.setDeviceToken(deviceToken);
                newToken.setDeviceType(NotificationEnums.DeviceType.valueOf(deviceType));
                newToken.setDeviceName(deviceModel);
                newToken.setAppVersion(appVersion);
                newToken.setIsActive(true);
                newToken.setActiveFlag(true);
                newToken.setInsertDate(LocalDateTime.now());
                newToken.setLastUsedDate(LocalDateTime.now());
                
                deviceTokensRepository.save(newToken);
                logger.info("Registered new device token for user: {} on {} in customer: {}", 
                           userId, deviceType, customerContext.getCustomerId());
            }
            
            // Auto-subscribe to customer topics
            subscribeDeviceToCustomerTopics(deviceToken);
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error registering device token for user {}: {}", userId, e.getMessage());
            return false;
        }
    }
    
    /**
     * Register device token for stakeholder with customer context
     */
    public boolean registerStakeholderDeviceToken(String stakeholderId, String deviceToken, String deviceType, 
                                                 String deviceModel, String appVersion) {
        try {
            CustomerContextResolver.CustomerContext customerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            logger.info("Registering device token for stakeholder: {} in customer: {}", 
                       stakeholderId, customerContext.getCustomerId());
            
            // Check if token already exists for this stakeholder
            boolean tokenExists = deviceTokensRepository.existsByOwnerTypeAndOwnerIdAndDeviceTokenAndActiveFlag(
                NotificationEnums.SubscriberType.Stakeholder, stakeholderId, deviceToken, true);
            
            if (tokenExists) {
                // Update existing token's last used date
                Optional<DeviceTokens> existingToken = deviceTokensRepository
                    .findByOwnerTypeAndOwnerIdAndDeviceTokenAndActiveFlag(
                        NotificationEnums.SubscriberType.Stakeholder, stakeholderId, deviceToken, true);
                
                if (existingToken.isPresent()) {
                    deviceTokensRepository.updateLastUsedDate(existingToken.get().getRecCode());
                    logger.debug("Updated existing device token for stakeholder: {} in customer: {}", 
                               stakeholderId, customerContext.getCustomerId());
                }
            } else {
                // Create new DeviceTokens entity and save
                DeviceTokens newToken = new DeviceTokens();
                newToken.setRecCode(UUID.randomUUID().toString());
                newToken.setOwnerType(NotificationEnums.SubscriberType.Stakeholder);
                newToken.setOwnerId(stakeholderId);
                newToken.setDeviceToken(deviceToken);
                newToken.setDeviceType(NotificationEnums.DeviceType.valueOf(deviceType));
                newToken.setDeviceName(deviceModel);
                newToken.setAppVersion(appVersion);
                newToken.setIsActive(true);
                newToken.setActiveFlag(true);
                newToken.setInsertDate(LocalDateTime.now());
                newToken.setLastUsedDate(LocalDateTime.now());
                
                deviceTokensRepository.save(newToken);
                logger.info("Registered new device token for stakeholder: {} on {} in customer: {}", 
                           stakeholderId, deviceType, customerContext.getCustomerId());
            }
            
            // Auto-subscribe to customer topics
            subscribeDeviceToCustomerTopics(deviceToken);
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error registering device token for stakeholder {}: {}", stakeholderId, e.getMessage());
            return false;
        }
    }
    
    // ===== HELPER METHODS =====
    
    private void updateDeviceTokenLastUsed(String deviceToken) {
        try {
            List<DeviceTokens> tokens = deviceTokensRepository.findDuplicateTokens(deviceToken);
            
            for (DeviceTokens token : tokens) {
                if (token.getIsActive() && token.getActiveFlag()) {
                    deviceTokensRepository.updateLastUsedDate(token.getRecCode());
                }
            }
        } catch (Exception e) {
            logger.warn("Error updating device token last used: {}", e.getMessage());
        }
    }
    
    private void deactivateInvalidDeviceToken(String deviceToken) {
        try {
            List<DeviceTokens> tokens = deviceTokensRepository.findDuplicateTokens(deviceToken);
            
            for (DeviceTokens token : tokens) {
                if (token.getIsActive()) {
                    token.setIsActive(false);
                    token.setUpdateDate(LocalDateTime.now());
                    deviceTokensRepository.save(token);
                }
            }
            
            logger.warn("Deactivated invalid device token: {}... in customer: {}", 
                       deviceToken.substring(0, Math.min(10, deviceToken.length())),
                       customerContextResolver.getCurrentCustomerId());
        } catch (Exception e) {
            logger.error("Error deactivating device token: {}", e.getMessage());
        }
    }
    
    private String stripHtmlTags(String html) {
        if (html == null) return "";
        
        return html
                .replaceAll("<br\\s*/?>", " ")
                .replaceAll("<p\\s*>", "")
                .replaceAll("</p>", " ")
                .replaceAll("<[^>]+>", "")
                .replaceAll("&nbsp;", " ")
                .replaceAll("&amp;", "&")
                .replaceAll("&lt;", "<")
                .replaceAll("&gt;", ">")
                .replaceAll("&quot;", "\"")
                .replaceAll("\\s+", " ")
                .trim();
    }
    
    private String truncateText(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * Health check for Firebase service
     */
    public boolean isHealthy() {
        return isFirebaseAvailable();
    }
    
    /**
     * Get service status with customer context
     */
    public String getServiceStatus() {
        CustomerContextResolver.CustomerContext customerContext = 
            customerContextResolver.getCurrentCustomerContext();
        
        return String.format("FirebaseService{enabled=%s, firebaseAppAvailable=%s, healthy=%s, customer=%s}", 
                           firebaseProperties.isEnabled(), 
                           firebaseApp != null, 
                           isHealthy(),
                           customerContext.getCustomerId());
    }
    
    /**
     * Get customer topic information for debugging
     */
    public Map<String, Object> getCustomerTopicInfo() {
        CustomerContextResolver.CustomerContext customerContext = 
            customerContextResolver.getCurrentCustomerContext();
        
        Map<String, Object> info = new HashMap<>();
        info.put("customerId", customerContext.getCustomerId());
        info.put("customerName", customerContext.getCustomerName());
        info.put("topics", getCustomerTopics(customerContext));
        info.put("environment", customerContext.getEnvironment());
        info.put("firebaseAvailable", isFirebaseAvailable());
        
        return info;
    }
}