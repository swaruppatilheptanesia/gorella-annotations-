package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkOperationResult<T> {
    
    private Boolean success;
    private Integer totalProcessed;
    private Integer successCount;
    private Integer failureCount;
    private List<T> successItems;
    private List<BulkOperationError> errors;
    private String message;
    
    // Getters and Setters
    public Boolean getSuccess() {
        return success;
    }
    
    public void setSuccess(Boolean success) {
        this.success = success;
    }
    
    public Integer getTotalProcessed() {
        return totalProcessed;
    }
    
    public void setTotalProcessed(Integer totalProcessed) {
        this.totalProcessed = totalProcessed;
    }
    
    public Integer getSuccessCount() {
        return successCount;
    }
    
    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }
    
    public Integer getFailureCount() {
        return failureCount;
    }
    
    public void setFailureCount(Integer failureCount) {
        this.failureCount = failureCount;
    }
    
    public List<T> getSuccessItems() {
        return successItems;
    }
    
    public void setSuccessItems(List<T> successItems) {
        this.successItems = successItems;
    }
    
    public List<BulkOperationError> getErrors() {
        return errors;
    }
    
    public void setErrors(List<BulkOperationError> errors) {
        this.errors = errors;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}