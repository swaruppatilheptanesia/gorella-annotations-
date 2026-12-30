package com.heptanesia.gorealla.exception;

public class GoreallaException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
	private final String errorCode;
    private final Object[] args;
    
    public GoreallaException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.args = null;
    }
    
    public GoreallaException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.args = null;
    }
    
    public GoreallaException(String errorCode, String message, Object... args) {
        super(message);
        this.errorCode = errorCode;
        this.args = args;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public Object[] getArgs() {
        return args;
    }
}