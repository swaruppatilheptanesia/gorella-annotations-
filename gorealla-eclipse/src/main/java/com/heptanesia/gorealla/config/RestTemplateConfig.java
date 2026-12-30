package com.heptanesia.gorealla.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {
    
    @Value("${whisper.timeout.seconds:300}")
    private Integer whisperTimeoutSeconds;
    
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        
        // Connection timeout (10 seconds)
        factory.setConnectTimeout(10000);
        
        // Read timeout (use whisper timeout or default 5 minutes)
        // Audio transcription can take time, especially for longer files
        factory.setReadTimeout(whisperTimeoutSeconds * 1000);
        
        return new RestTemplate(factory);
    }
}