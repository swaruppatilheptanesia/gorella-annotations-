package com.heptanesia.gorealla.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

@Configuration
public class CustomerConfig {
    
    @Value("${app.customer.id}")
    private String customerId;
    
    @Value("${app.customer.name}")
    private String customerName;
    
    @Value("${app.customer.subdomain}")
    private String customerSubdomain;
    
    @Value("${app.deployment.environment:production}")
    private String environment;
    
    @Value("${app.base-url}")
    private String deploymentUrl;
    
    @Value("${app.database.name}")
    private String databaseName;
    
    /**
     * Customer configuration properties bean
     */
    @Bean
    public CustomerProperties customerProperties() {
        CustomerProperties properties = new CustomerProperties();
        properties.setCustomerId(customerId);
        properties.setCustomerName(customerName);
        properties.setCustomerSubdomain(customerSubdomain);
        properties.setEnvironment(environment);
        properties.setDeploymentUrl(deploymentUrl);
        properties.setDatabaseName(databaseName);
        return properties;
    }
    
    /**
     * Customer configuration properties class
     */
    public static class CustomerProperties {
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
            return String.format("CustomerProperties{customerId='%s', customerName='%s', environment='%s'}", 
                               customerId, customerName, environment);
        }
    }
}