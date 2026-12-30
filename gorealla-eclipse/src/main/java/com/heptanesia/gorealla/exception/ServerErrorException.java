package com.heptanesia.gorealla.exception;
/**
 * Exception thrown for server errors
 */
public class ServerErrorException extends BaseException {
    
    private static final long serialVersionUID = 1L;

	public ServerErrorException(String message) {
        super(message);
    }
    
    public ServerErrorException(String message, Throwable cause) {
        super(message, cause);
    }
}
