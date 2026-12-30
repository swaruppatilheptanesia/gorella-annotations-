package com.heptanesia.gorealla.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
* Entry point for JWT authentication failures with CORS support
*/
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
   
   private final ObjectMapper objectMapper = new ObjectMapper();
   
   @Override
   public void commence(HttpServletRequest request, HttpServletResponse response,
                        AuthenticationException authException) throws IOException, ServletException {
       
       // Add CORS headers to the response
       // String origin = request.getHeader("Origin");
       // if (origin != null) {
           // response.setHeader("Access-Control-Allow-Origin", origin);
           // response.setHeader("Access-Control-Allow-Credentials", "true");
       // } else {
           // response.setHeader("Access-Control-Allow-Origin", "*");
       // }
       // response.setHeader("Access-Control-Allow-Origin", "*");
       // response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, PATCH");
       // response.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type, X-Requested-With");
       // response.setHeader("Access-Control-Max-Age", "3600");
       
       // Handle preflight requests
       if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
           response.setStatus(HttpServletResponse.SC_OK);
           return;
       }
       
       // Set response status and content type
       response.setContentType(MediaType.APPLICATION_JSON_VALUE);
       response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
       
       Map<String, Object> errorDetails = new HashMap<>();
       errorDetails.put("timestamp", System.currentTimeMillis());
       errorDetails.put("status", HttpServletResponse.SC_UNAUTHORIZED);
       errorDetails.put("error", "Unauthorized");
       errorDetails.put("message", "Full authentication is required to access this resource");
       errorDetails.put("path", request.getRequestURI());
       
       objectMapper.writeValue(response.getOutputStream(), errorDetails);
   }
}