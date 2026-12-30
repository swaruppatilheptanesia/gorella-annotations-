package com.heptanesia.gorealla.filter;

import com.heptanesia.gorealla.context.CustomerContextResolver;
import com.heptanesia.gorealla.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Order(1)
public class CustomerContextValidationFilter implements Filter {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomerContextValidationFilter.class);
    
    @Autowired
    private CustomerContextResolver customerContextResolver;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // Endpoints that should skip customer context validation
    private static final String[] SKIP_VALIDATION_PATHS = {
        "/api/v1/auth/",
        "/api/v1/config/health",
        "/api/v1/config/customer-info",
        "/swagger-ui/",
        "/v3/api-docs/"
    };
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestPath = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        
        // Skip validation for certain paths
        if (shouldSkipValidation(requestPath)) {
            chain.doFilter(request, response);
            return;
        }
        
        // Skip validation for OPTIONS requests (CORS preflight)
        if ("OPTIONS".equals(method)) {
            chain.doFilter(request, response);
            return;
        }
        
        try {
            // Get customer context from application configuration
            CustomerContextResolver.CustomerContext appCustomerContext = 
                customerContextResolver.getCurrentCustomerContext();
            
            // Validate JWT customer context if token is present
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = jwtUtil.getTokenFromHeader(authHeader);
                
                if (token != null && jwtUtil.validateToken(token)) {
                    String tokenCustomerId = jwtUtil.extractCustomerId(token);
                    
                    if (tokenCustomerId != null && !tokenCustomerId.equals(appCustomerContext.getCustomerId())) {
                        logger.warn("Customer context mismatch - Token: {}, App: {} for request: {}", 
                                   tokenCustomerId, appCustomerContext.getCustomerId(), requestPath);
                        
                        sendCustomerContextError(httpResponse, 
                            "Customer context mismatch. Token belongs to different customer.",
                            tokenCustomerId, appCustomerContext.getCustomerId());
                        return;
                    }
                }
            }
            
            // Add customer context to request attributes for downstream use
            httpRequest.setAttribute("customerContext", appCustomerContext);
            
            // Continue with request
            chain.doFilter(request, response);
            
        } catch (Exception e) {
            logger.error("Error validating customer context for request {}: {}", requestPath, e.getMessage());
            
            sendCustomerContextError(httpResponse, 
                "Failed to validate customer context: " + e.getMessage(),
                null, null);
        }
    }
    
    private boolean shouldSkipValidation(String requestPath) {
        for (String skipPath : SKIP_VALIDATION_PATHS) {
            if (requestPath.startsWith(skipPath)) {
                return true;
            }
        }
        return false;
    }
    
    private void sendCustomerContextError(HttpServletResponse response, String message, 
                                         String tokenCustomerId, String appCustomerId) 
            throws IOException {
        
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("error", "CUSTOMER_CONTEXT_MISMATCH");
        errorResponse.put("message", message);
        errorResponse.put("timestamp", java.time.LocalDateTime.now().toString());
        
        if (tokenCustomerId != null) {
            errorResponse.put("tokenCustomerId", tokenCustomerId);
        }
        if (appCustomerId != null) {
            errorResponse.put("applicationCustomerId", appCustomerId);
        }
        
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}