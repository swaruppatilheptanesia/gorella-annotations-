package com.heptanesia.gorealla.context;

import com.heptanesia.gorealla.config.CustomerConfig;
import com.heptanesia.gorealla.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class CustomerContextResolver {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomerContextResolver.class);
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private CustomerConfig.CustomerProperties customerProperties;
    
    /**
     * Get current customer ID from JWT token or application config
     */
    public String getCurrentCustomerId() {
        try {
            // Try to get from JWT token first
            String customerId = getCustomerIdFromToken();
            if (customerId != null) {
                return customerId;
            }
            
            // Fallback to application configuration
            return customerProperties.getCustomerId();
        } catch (Exception e) {
            logger.warn("Error getting customer ID: {}", e.getMessage());
            return customerProperties.getCustomerId();
        }
    }
    
    /**
     * Get current customer name from JWT token or application config
     */
    public String getCurrentCustomerName() {
        try {
            // Try to get from JWT token first
            String customerName = getCustomerNameFromToken();
            if (customerName != null) {
                return customerName;
            }
            
            // Fallback to application configuration
            return customerProperties.getCustomerName();
        } catch (Exception e) {
            logger.warn("Error getting customer name: {}", e.getMessage());
            return customerProperties.getCustomerName();
        }
    }
    
    /**
     * Get customer context information
     */
    public CustomerContext getCurrentCustomerContext() {
        CustomerContext context = new CustomerContext();
        context.setCustomerId(getCurrentCustomerId());
        context.setCustomerName(getCurrentCustomerName());
        context.setCustomerSubdomain(customerProperties.getCustomerSubdomain());
        context.setEnvironment(customerProperties.getEnvironment());
        context.setDeploymentUrl(customerProperties.getDeploymentUrl());
        context.setDatabaseName(customerProperties.getDatabaseName());
        return context;
    }
    
    /**
     * Extract customer ID from JWT token
     */
    private String getCustomerIdFromToken() {
        try {
            String token = getTokenFromRequest();
            if (token != null) {
                return jwtUtil.extractCustomerId(token);
            }
            return null;
        } catch (Exception e) {
            logger.debug("Could not extract customer ID from token: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Extract customer name from JWT token
     */
    private String getCustomerNameFromToken() {
        try {
            String token = getTokenFromRequest();
            if (token != null) {
                return jwtUtil.extractCustomerName(token);
            }
            return null;
        } catch (Exception e) {
            logger.debug("Could not extract customer name from token: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Get JWT token from current HTTP request
     */
    private String getTokenFromRequest() {
        try {
            ServletRequestAttributes requestAttributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            
            if (requestAttributes != null) {
                HttpServletRequest request = requestAttributes.getRequest();
                String authHeader = request.getHeader("Authorization");
                return jwtUtil.getTokenFromHeader(authHeader);
            }
            return null;
        } catch (Exception e) {
            logger.debug("Could not get token from request: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Validate that JWT customer context matches application config
     */
    public boolean validateCustomerContext() {
        try {
            String tokenCustomerId = getCustomerIdFromToken();
            if (tokenCustomerId != null) {
                return customerProperties.getCustomerId().equals(tokenCustomerId);
            }
            // If no token, assume valid (for public endpoints)
            return true;
        } catch (Exception e) {
            logger.warn("Error validating customer context: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Customer context data class
     */
    public static class CustomerContext {
        private String customerId;
        private String customerName;
        private String customerSubdomain;
        private String environment;
        private String deploymentUrl;
        private String databaseName;
        
        // Getters and setters
        public String getCustomerId() { return customerId; }
        public void setCustomerId(String customerId) { this.customerId = customerId; }
        
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        
        public String getCustomerSubdomain() { return customerSubdomain; }
        public void setCustomerSubdomain(String customerSubdomain) { this.customerSubdomain = customerSubdomain; }
        
        public String getEnvironment() { return environment; }
        public void setEnvironment(String environment) { this.environment = environment; }
        
        public String getDeploymentUrl() { return deploymentUrl; }
        public void setDeploymentUrl(String deploymentUrl) { this.deploymentUrl = deploymentUrl; }
        
        public String getDatabaseName() { return databaseName; }
        public void setDatabaseName(String databaseName) { this.databaseName = databaseName; }
        
        @Override
        public String toString() {
            return String.format("CustomerContext{customerId='%s', customerName='%s', environment='%s'}", 
                               customerId, customerName, environment);
        }
    }
}