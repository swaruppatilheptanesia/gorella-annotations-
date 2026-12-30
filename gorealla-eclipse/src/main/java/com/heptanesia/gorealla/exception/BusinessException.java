package com.heptanesia.gorealla.exception;

// Business logic exception
public class BusinessException extends GoreallaException {
    private static final long serialVersionUID = 1L;

	public BusinessException(String message) {
        super("BUSINESS_ERROR", message);
    }
    
    public BusinessException(String errorCode, String message) {
        super(errorCode, message);
    }
}