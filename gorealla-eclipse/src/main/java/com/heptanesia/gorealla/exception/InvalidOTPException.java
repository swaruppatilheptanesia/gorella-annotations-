package com.heptanesia.gorealla.exception;

public class InvalidOTPException extends OTPException {
    private static final long serialVersionUID = 1L;

	public InvalidOTPException() {
        super("Invalid OTP. Please check and try again.");
    }
}