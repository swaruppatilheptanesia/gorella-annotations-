package com.heptanesia.gorealla.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    // Define all public endpoints - must match SecurityConfig
    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
        "/api/v1/auth/login",
        "/api/v1/auth/login/otp",
        "/api/v1/auth/register",
        "/api/v1/auth/otp/generate",
        "/api/v1/auth/otp/verify",
        "/api/v1/auth/password/forgot",
        "/api/v1/auth/password/reset",
        "/api/v1/auth/account/status",
        "/api/v1/auth/stakeholder/login",
        "/api/v1/auth/stakeholder/login/otp",
        "/api/v1/auth/stakeholder/send-otp",
        "/api/v1/auth/stakeholder/reset-password",
        "/api/v1/stakeholder/check-email",
        "/api/v1/stakeholder/check-phone",
        "/api/v1/auth/external/login",
        "/api/v1/auth/external/login/otp",
        "/api/v1/auth/external/send-otp",
        "/api/v1/auth/external/reset-password",
        "/api/v1/auth/external/register",
        "/api/v1/sales/external-people/check-email",
        "/api/v1/sales/external-people/check-mobile",
        "/api/v1/auth/refresh",
        "/api/v1/users/check-email",
        "/api/v1/users/check-mobile",
        "/api/v1/gallery/**",
        "/api/v1/gallery/media/**",
        "/api/v1/gallery/temp/**",
        "/api/v1/health",
        "/swagger-ui",
        "/v3/api-docs"
    );
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
    	String path = request.getRequestURI();
        boolean shouldSkip = PUBLIC_ENDPOINTS.stream().anyMatch(endpoint ->
            path.startsWith(endpoint) || path.equals(endpoint)
        );
        
        // Add logging to debug
        logger.info("Path: {}, Should skip filter: " + path + " shouldSkip: " + shouldSkip);
        
        return shouldSkip;
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        try {
            String jwt = extractJwtFromRequest(request);
            
            if (StringUtils.hasText(jwt)) {
                String username = jwtUtil.extractUsername(jwt);
                
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    
                    if (jwtUtil.validateToken(jwt, userDetails.getUsername())) {
                        UsernamePasswordAuthenticationToken authenticationToken = 
                                new UsernamePasswordAuthenticationToken(
                                        userDetails, null, userDetails.getAuthorities());
                        
                        authenticationToken.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request));
                        
                        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: " + e.getMessage());
        }
        
        filterChain.doFilter(request, response);
    }
    
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}