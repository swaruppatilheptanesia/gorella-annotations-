package com.heptanesia.gorealla.exception;

// Validation exception
public class ValidationException extends GoreallaException {
    private static final long serialVersionUID = 1L;

	public ValidationException(String message) {
        super("VALIDATION_ERROR", message);
    }
    
    public ValidationException(String field, String message) {
        super("VALIDATION_ERROR", 
              String.format("Validation failed for field '%s': %s", field, message));
    }
}