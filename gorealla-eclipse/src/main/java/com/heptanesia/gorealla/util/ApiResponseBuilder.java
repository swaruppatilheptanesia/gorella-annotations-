package com.heptanesia.gorealla.util;

import com.heptanesia.gorealla.dto.ApiResponse;
import org.springframework.stereotype.Component;

/**
 * Builder utility for creating ApiResponse objects
 */
@Component
public class ApiResponseBuilder {
    
    /**
     * Create a success response with data
     */
    public <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.success(message, data);
    }
    
    /**
     * Create a success response without data
     */
    public ApiResponse<Void> success(String message) {
        return ApiResponse.success(message);
    }
    
    /**
     * Create an error response
     */
    public ApiResponse<Object> error(String message) {
        return ApiResponse.error(message);
    }
}