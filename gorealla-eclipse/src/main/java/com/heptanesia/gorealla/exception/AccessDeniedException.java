package com.heptanesia.gorealla.exception;

// Access denied exception
public class AccessDeniedException extends GoreallaException {
    private static final long serialVersionUID = 1L;

	public AccessDeniedException(String message) {
        super("ACCESS_DENIED", message);
    }
    
    public AccessDeniedException() {
        super("ACCESS_DENIED", "You don't have permission to access this resource");
    }
}