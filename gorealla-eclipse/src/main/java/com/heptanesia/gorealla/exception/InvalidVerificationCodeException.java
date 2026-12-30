package com.heptanesia.gorealla.exception;

public class InvalidVerificationCodeException extends ValidationException {
    
    private static final long serialVersionUID = 1L;

	public InvalidVerificationCodeException() {
        super("Invalid verification code");
    }
    
    public InvalidVerificationCodeException(String message) {
        super(message);
    }
}
