package com.heptanesia.gorealla.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Configuration
public class FirebaseConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(FirebaseConfig.class);
    
    @Value("${firebase.enabled:false}")
    private boolean firebaseEnabled;
    
    @Value("${firebase.config-file:}")
    private String configFilePath;
    
    @Value("${firebase.project.id:}")
    private String projectId;
    
    @Value("${firebase.private.key.id:}")
    private String privateKeyId;
    
    @Value("${firebase.private.key:}")
    private String privateKey;
    
    @Value("${firebase.client.email:}")
    private String clientEmail;
    
    @Value("${firebase.client.id:}")
    private String clientId;
    
    @Value("${firebase.auth.uri:https://accounts.google.com/o/oauth2/auth}")
    private String authUri;
    
    @Value("${firebase.token.uri:https://oauth2.googleapis.com/token}")
    private String tokenUri;
    
    @Value("${firebase.auth.provider.cert.url:https://www.googleapis.com/oauth2/v1/certs}")
    private String authProviderCertUrl;
    
    @Value("${firebase.client.cert.url:}")
    private String clientCertUrl;
    
    @Value("${firebase.fcm.server.key:}")
    private String fcmServerKey;
    
    @Value("${firebase.fcm.sender.id:}")
    private String fcmSenderId;

    /**
     * Initialize Firebase Admin SDK
     */
    @Bean
    public FirebaseApp initializeFirebase() {
        if (!firebaseEnabled) {
            logger.info("Firebase is disabled, returning null");
            return null;
        }
        
        try {
            if (!FirebaseApp.getApps().isEmpty()) {
                logger.info("Firebase app already initialized");
                return FirebaseApp.getInstance();
            }
            
            GoogleCredentials credentials = loadCredentials();
            
            FirebaseOptions.Builder optionsBuilder = FirebaseOptions.builder()
                    .setCredentials(credentials);
            
            // Use project ID from properties if specified, otherwise let Firebase use the one from JSON
            if (StringUtils.hasText(projectId)) {
                optionsBuilder.setProjectId(projectId);
                logger.info("Using project ID from properties: {}", projectId);
            } else {
                logger.info("Using project ID from service account JSON file");
            }
            
            FirebaseOptions options = optionsBuilder.build();
            FirebaseApp firebaseApp = FirebaseApp.initializeApp(options);
            
            // Log the actual project ID being used
            String actualProjectId = firebaseApp.getOptions().getProjectId();
            logger.info("Firebase initialized successfully for project: {}", actualProjectId);
            
            return firebaseApp;
            
        } catch (Exception e) {
            logger.error("Failed to initialize Firebase: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Load Google credentials from different sources
     */
    private GoogleCredentials loadCredentials() throws IOException {
        // Option 1: Load from service account JSON file
        if (StringUtils.hasText(configFilePath)) {
            logger.info("Loading Firebase credentials from file: {}", configFilePath);
            return loadFromFile(configFilePath);
        }
        
        // Option 2: Load from individual properties
        if (StringUtils.hasText(privateKey) && StringUtils.hasText(clientEmail)) {
            logger.info("Loading Firebase credentials from application properties");
            return loadFromProperties();
        }
        
        // Option 3: Load from default service account (when running on Google Cloud)
        try {
            logger.info("Attempting to load default Google credentials");
            return GoogleCredentials.getApplicationDefault();
        } catch (IOException e) {
            logger.warn("Failed to load default credentials: {}", e.getMessage());
            throw new IOException("No valid Firebase credentials found. Please configure either firebase.config-file or individual firebase properties", e);
        }
    }
    
    /**
     * Load credentials from JSON file
     */
    private GoogleCredentials loadFromFile(String filePath) throws IOException {
        InputStream serviceAccount;
        
        if (filePath.startsWith("classpath:")) {
            // Load from classpath
            String resourcePath = filePath.substring("classpath:".length());
            serviceAccount = new ClassPathResource(resourcePath).getInputStream();
        } else {
            // Load from file system
            serviceAccount = new FileInputStream(filePath);
        }
        
        return GoogleCredentials.fromStream(serviceAccount);
    }
    
    /**
     * Load credentials from individual properties
     */
    private GoogleCredentials loadFromProperties() throws IOException {
        String serviceAccountJson = createServiceAccountJson();
        InputStream serviceAccount = new ByteArrayInputStream(serviceAccountJson.getBytes(StandardCharsets.UTF_8));
        return GoogleCredentials.fromStream(serviceAccount);
    }
    
    /**
     * Create service account JSON from individual properties
     */
    private String createServiceAccountJson() {
        // Clean up the private key (handle escaped newlines)
        String cleanPrivateKey = privateKey.replace("\\n", "\n");
        
        return String.format("""
            {
              "type": "service_account",
              "project_id": "%s",
              "private_key_id": "%s",
              "private_key": "%s",
              "client_email": "%s",
              "client_id": "%s",
              "auth_uri": "%s",
              "token_uri": "%s",
              "auth_provider_x509_cert_url": "%s",
              "client_x509_cert_url": "%s"
            }
            """, 
            projectId, privateKeyId, cleanPrivateKey,
            clientEmail, clientId, authUri, tokenUri, 
            authProviderCertUrl, clientCertUrl
        );
    }
    
    /**
     * Firebase Configuration Properties Bean
     */
    @Bean
    public FirebaseProperties firebaseProperties() {
        FirebaseProperties properties = new FirebaseProperties();
        properties.setEnabled(firebaseEnabled);
        properties.setProjectId(projectId);
        properties.setFcmServerKey(fcmServerKey);
        properties.setFcmSenderId(fcmSenderId);
        return properties;
    }
    
    /**
     * Firebase configuration properties
     */
    public static class FirebaseProperties {
        private boolean enabled;
        private String projectId;
        private String fcmServerKey;
        private String fcmSenderId;
        
        // Getters and setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        
        public String getProjectId() { return projectId; }
        public void setProjectId(String projectId) { this.projectId = projectId; }
        
        public String getFcmServerKey() { return fcmServerKey; }
        public void setFcmServerKey(String fcmServerKey) { this.fcmServerKey = fcmServerKey; }
        
        public String getFcmSenderId() { return fcmSenderId; }
        public void setFcmSenderId(String fcmSenderId) { this.fcmSenderId = fcmSenderId; }
        
        @Override
        public String toString() {
            return String.format("FirebaseProperties{enabled=%s, projectId='%s', hasFcmServerKey=%s, fcmSenderId='%s'}", 
                                enabled, projectId, StringUtils.hasText(fcmServerKey), fcmSenderId);
        }
    }
    
    /**
     * Health check method
     */
    public boolean isFirebaseHealthy() {
        if (!firebaseEnabled) {
            return false;
        }
        
        try {
            FirebaseApp app = FirebaseApp.getInstance();
            return app != null && app.getOptions() != null;
        } catch (Exception e) {
            logger.warn("Firebase health check failed: {}", e.getMessage());
            return false;
        }
    }
}