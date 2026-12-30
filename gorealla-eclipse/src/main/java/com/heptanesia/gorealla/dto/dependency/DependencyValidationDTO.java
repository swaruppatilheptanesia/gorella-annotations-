package com.heptanesia.gorealla.dto.dependency;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DependencyValidationDTO {
    private Boolean isValid;
    private List<ValidationIssue> issues;
    private Boolean hasCircularDependency;
    private List<String> circularPath;
    
    // Inner class for validation issues
    public static class ValidationIssue {
        private String type; // CIRCULAR, CONFLICT, INVALID_STATE
        private String severity; // ERROR, WARNING
        private String message;
        private List<String> affectedNodes;
        
        // Getters and Setters
        public String getType() {
            return type;
        }
        
        public void setType(String type) {
            this.type = type;
        }
        
        public String getSeverity() {
            return severity;
        }
        
        public void setSeverity(String severity) {
            this.severity = severity;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
        
        public List<String> getAffectedNodes() {
            return affectedNodes;
        }
        
        public void setAffectedNodes(List<String> affectedNodes) {
            this.affectedNodes = affectedNodes;
        }
    }
    
    // Getters and Setters
    public Boolean getIsValid() {
        return isValid;
    }
    
    public void setIsValid(Boolean isValid) {
        this.isValid = isValid;
    }
    
    public List<ValidationIssue> getIssues() {
        return issues;
    }
    
    public void setIssues(List<ValidationIssue> issues) {
        this.issues = issues;
    }
    
    public Boolean getHasCircularDependency() {
        return hasCircularDependency;
    }
    
    public void setHasCircularDependency(Boolean hasCircularDependency) {
        this.hasCircularDependency = hasCircularDependency;
    }
    
    public List<String> getCircularPath() {
        return circularPath;
    }
    
    public void setCircularPath(List<String> circularPath) {
        this.circularPath = circularPath;
    }
}