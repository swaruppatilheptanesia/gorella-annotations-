package com.heptanesia.gorealla.exception;

// OTP related exceptions
public class OTPException extends GoreallaException {
    private static final long serialVersionUID = 1L;

	public OTPException(String message) {
        super("OTP_ERROR", message);
    }
}
