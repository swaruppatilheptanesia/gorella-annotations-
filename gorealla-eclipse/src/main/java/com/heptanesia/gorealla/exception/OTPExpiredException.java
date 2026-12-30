package com.heptanesia.gorealla.exception;

public class OTPExpiredException extends OTPException {
    private static final long serialVersionUID = 1L;

	public OTPExpiredException() {
        super("OTP has expired. Please request a new OTP.");
    }
}