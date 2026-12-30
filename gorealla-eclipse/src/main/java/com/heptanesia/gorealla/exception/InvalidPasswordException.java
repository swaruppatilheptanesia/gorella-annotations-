package com.heptanesia.gorealla.exception;

/**
 * Exception thrown for invalid password
 */
public class InvalidPasswordException extends AuthenticationException {
    
    private static final long serialVersionUID = 1L;

	public InvalidPasswordException() {
        super("Invalid password");
    }
    
    public InvalidPasswordException(String message) {
        super(message);
    }
}