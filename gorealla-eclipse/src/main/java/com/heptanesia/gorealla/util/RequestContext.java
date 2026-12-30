package com.heptanesia.gorealla.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class RequestContext {
    
    private static final String DEVICE_ID_HEADER = "X-Device-Id";
    private static final String[] IP_HEADER_CANDIDATES = {
        "X-Forwarded-For",
        "Proxy-Client-IP",
        "WL-Proxy-Client-IP",
        "HTTP_X_FORWARDED_FOR",
        "HTTP_X_FORWARDED",
        "HTTP_X_CLUSTER_CLIENT_IP",
        "HTTP_CLIENT_IP",
        "HTTP_FORWARDED_FOR",
        "HTTP_FORWARDED",
        "HTTP_VIA",
        "REMOTE_ADDR"
    };
    
    private RequestContext() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Get current HTTP request
     * @return HttpServletRequest or null if not in web context
     */
    public static HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = 
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        
        if (attributes != null) {
            return attributes.getRequest();
        }
        return null;
    }
    
    /**
     * Get device ID from request header
     * @return Device ID or null
     */
    public static String getDeviceId() {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            return request.getHeader(DEVICE_ID_HEADER);
        }
        return null;
    }
    
    /**
     * Get client IP address considering proxy headers
     * @return IP address or null
     */
    public static String getClientIpAddress() {
        HttpServletRequest request = getCurrentRequest();
        if (request == null) {
            return null;
        }
        
        // Check proxy headers first
        for (String header : IP_HEADER_CANDIDATES) {
            String ipList = request.getHeader(header);
            if (ipList != null && !ipList.isEmpty() && !"unknown".equalsIgnoreCase(ipList)) {
                // Handle comma-separated list of IPs
                String ip = ipList.split(",")[0].trim();
                if (isValidIpAddress(ip)) {
                    return ip;
                }
            }
        }
        
        // Fall back to remote address
        return request.getRemoteAddr();
    }
    
    /**
     * Validate IP address format (basic validation)
     * @param ip IP address to validate
     * @return true if valid format
     */
    private static boolean isValidIpAddress(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        
        // Basic validation for IPv4 and IPv6
        return ip.matches("^(?:[0-9]{1,3}\\.){3}[0-9]{1,3}$") || // IPv4
               ip.matches("^(?:[0-9a-fA-F]{0,4}:){7}[0-9a-fA-F]{0,4}$"); // IPv6 simplified
    }
    
    /**
     * Get request URL
     * @return Request URL or null
     */
    public static String getRequestUrl() {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            StringBuffer url = request.getRequestURL();
            String queryString = request.getQueryString();
            if (queryString != null) {
                url.append('?').append(queryString);
            }
            return url.toString();
        }
        return null;
    }
    
    /**
     * Get request URI
     * @return Request URI or null
     */
    public static String getRequestUri() {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            return request.getRequestURI();
        }
        return null;
    }
}