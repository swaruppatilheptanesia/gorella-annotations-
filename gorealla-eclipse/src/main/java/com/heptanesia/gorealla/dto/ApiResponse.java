package com.heptanesia.gorealla.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard API response wrapper for all endpoints
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
	private boolean success;
    private String status;
    private String message;
    private T data;
    private LocalDateTime timestamp;
    private String path;
    private Map<String, String> errors;
    
    // Private constructor to enforce factory method usage
    private ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Create a success response with data
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.status = "SUCCESS";
        response.message = message;
        response.data = data;
        return response;
    }
    
    /**
     * Create a success response without data
     */
    public static ApiResponse<Void> success(String message) {
        ApiResponse<Void> response = new ApiResponse<>();
        response.success = true;
        response.status = "SUCCESS";
        response.message = message;
        return response;
    }
    
    /**
     * Create an error response
     */
    public static ApiResponse<Object> error(String message) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.success = true;
        response.status = "ERROR";
        response.message = message;
        return response;
    }
    
    /**
     * Create an error response with data
     */
    public static <T> ApiResponse<T> error(String message, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.status = "ERROR";
        response.message = message;
        response.data = data;
        return response;
    }
    
    /**
     * Add request path to response
     */
    public ApiResponse<T> withPath(String path) {
        this.path = path;
        return this;
    }
    
    /**
     * Add validation errors to response
     */
    public ApiResponse<T> withErrors(Map<String, String> errors) {
        this.errors = errors;
        return this;
    }
    
    // Getters
    public boolean getSuccess() {
    	return success;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public T getData() {
        return data;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public String getPath() {
        return path;
    }
    
    public Map<String, String> getErrors() {
        return errors;
    }
    
    // Setters (if needed for serialization)
    public void setSuccess(boolean success) {
    	this.success = success;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public void setData(T data) {
        this.data = data;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
    
    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }
}