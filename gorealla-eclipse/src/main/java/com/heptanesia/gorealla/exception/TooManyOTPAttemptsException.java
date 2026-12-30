package com.heptanesia.gorealla.exception;

public class TooManyOTPAttemptsException extends OTPException {
    private static final long serialVersionUID = 1L;

	public TooManyOTPAttemptsException(int cooldownMinutes) {
        super(String.format("Too many OTP attempts. Please try again after %d minutes.", cooldownMinutes));
    }
}
