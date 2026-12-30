package com.heptanesia.gorealla.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.heptanesia.gorealla.security.CustomUserPrincipal;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {
    
    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }
    
    static class AuditorAwareImpl implements AuditorAware<String> {
        
        @Override
        public Optional<String> getCurrentAuditor() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated() 
                || authentication.getPrincipal().equals("anonymousUser")) {
                return Optional.of("system");
            }
            
            // HITS 20250827
            // Return the custom user principal
            // and return recCode to be inserted in the InsertUser, UpdateUser fields
            // System.out.println("PRINCIPAL: " + userPrincipal.getId());
            // System.out.println("DETAILS: " + authentication.getDetails());
            // return Optional.of(authentication.getName());            
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            return Optional.of(userPrincipal.getId());
        }
    }
}