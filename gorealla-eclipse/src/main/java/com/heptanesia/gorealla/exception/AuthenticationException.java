package com.heptanesia.gorealla.exception;

// Authentication exception
public class AuthenticationException extends GoreallaException {
    private static final long serialVersionUID = 1L;

	public AuthenticationException(String message) {
        super("AUTHENTICATION_ERROR", message);
    }
}
