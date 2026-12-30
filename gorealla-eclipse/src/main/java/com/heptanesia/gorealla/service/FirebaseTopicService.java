package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.context.CustomerContextResolver;
import com.heptanesia.gorealla.service.impl.FirebaseNotificationServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class FirebaseTopicService {
    
    private static final Logger logger = LoggerFactory.getLogger(FirebaseTopicService.class);
    
    @Autowired
    private FirebaseNotificationServiceImpl firebaseNotificationService;
    
    @Autowired
    private CustomerContextResolver customerContextResolver;
    
    /**
     * Send customer-wide broadcast notification
     */
    public boolean sendCustomerBroadcast(String title, String body, Map<String, Object> data, boolean urgent) {
        logger.info("Sending customer broadcast - urgent: {} for customer: {}", 
                   urgent, customerContextResolver.getCurrentCustomerId());
        
        return firebaseNotificationService.sendToCustomerTopic(title, body, data, urgent);
    }
    
    /**
     * Send maintenance notification to all customers
     */
    public boolean sendMaintenanceNotification(String title, String body, Map<String, Object> data) {
        logger.info("Sending global maintenance notification");
        
        return firebaseNotificationService.sendGlobalMaintenanceNotification(title, body, data);
    }
    
    /**
     * Send environment-specific notification
     */
    public boolean sendEnvironmentNotification(String title, String body, Map<String, Object> data) {
        CustomerContextResolver.CustomerContext customerContext = 
            customerContextResolver.getCurrentCustomerContext();
        
        logger.info("Sending environment notification for: {} in customer: {}", 
                   customerContext.getEnvironment(), customerContext.getCustomerId());
        
        return firebaseNotificationService.sendEnvironmentNotification(title, body, data);
    }
    
    /**
     * Subscribe device to all relevant customer topics
     */
    public void subscribeDeviceToAllTopics(String deviceToken) {
        logger.info("Subscribing device to all customer topics for customer: {}", 
                   customerContextResolver.getCurrentCustomerId());
        
        firebaseNotificationService.subscribeDeviceToCustomerTopics(deviceToken);
    }
    
    /**
     * Unsubscribe device from all customer topics
     */
    public void unsubscribeDeviceFromAllTopics(String deviceToken) {
        logger.info("Unsubscribing device from all customer topics for customer: {}", 
                   customerContextResolver.getCurrentCustomerId());
        
        firebaseNotificationService.unsubscribeDeviceFromCustomerTopics(deviceToken);
    }
    
    /**
     * Get customer topic information
     */
    public Map<String, Object> getTopicInformation() {
        CustomerContextResolver.CustomerContext customerContext = 
            customerContextResolver.getCurrentCustomerContext();
        
        Map<String, Object> topicInfo = new HashMap<>();
        topicInfo.put("customerContext", customerContext);
        topicInfo.put("topics", firebaseNotificationService.getCustomerTopics(customerContext));
        topicInfo.put("firebaseStatus", firebaseNotificationService.getServiceStatus());
        
        return topicInfo;
    }
    
    /**
     * Send notification with automatic topic selection based on priority
     */
    public boolean sendSmartNotification(String title, String body, Map<String, Object> data, 
                                       String priority, String scope) {
        boolean urgent = "HIGH".equalsIgnoreCase(priority) || "URGENT".equalsIgnoreCase(priority);
        
        return switch (scope.toUpperCase()) {
            case "CUSTOMER" -> sendCustomerBroadcast(title, body, data, urgent);
            case "ENVIRONMENT" -> sendEnvironmentNotification(title, body, data);
            case "GLOBAL", "MAINTENANCE" -> sendMaintenanceNotification(title, body, data);
            default -> {
                logger.warn("Unknown notification scope: {}, defaulting to customer", scope);
                yield sendCustomerBroadcast(title, body, data, urgent);
            }
        };
    }
}