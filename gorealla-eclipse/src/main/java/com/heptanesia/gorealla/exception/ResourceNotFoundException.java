package com.heptanesia.gorealla.exception;

// Resource not found exception
public class ResourceNotFoundException extends GoreallaException {
    private static final long serialVersionUID = 1L;

	public ResourceNotFoundException(String resource, String identifier) {
        super("RESOURCE_NOT_FOUND", 
              String.format("%s not found with identifier: %s", resource, identifier));
    }
}
