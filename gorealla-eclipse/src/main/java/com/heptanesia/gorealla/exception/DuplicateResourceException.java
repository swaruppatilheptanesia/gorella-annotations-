package com.heptanesia.gorealla.exception;

// Duplicate resource exception
public class DuplicateResourceException extends GoreallaException {
    private static final long serialVersionUID = 1L;

	public DuplicateResourceException(String resource, String field, String value) {
        super("DUPLICATE_RESOURCE", 
              String.format("%s already exists with %s: %s", resource, field, value));
    }
}