package com.heptanesia.gorealla.util;

import java.security.SecureRandom;

public class OTPGenerator {
    
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final String NUMERIC_CHARS = "0123456789";
    private static final String ALPHANUMERIC_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    
    private OTPGenerator() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Generates a numeric OTP of specified length
     * @param length Length of OTP
     * @return Numeric OTP string
     */
    public static String generateNumericOTP(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("OTP length must be greater than 0");
        }
        
        StringBuilder otp = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            otp.append(NUMERIC_CHARS.charAt(secureRandom.nextInt(NUMERIC_CHARS.length())));
        }
        return otp.toString();
    }
    
    /**
     * Generates an alphanumeric OTP of specified length
     * @param length Length of OTP
     * @return Alphanumeric OTP string
     */
    public static String generateAlphanumericOTP(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("OTP length must be greater than 0");
        }
        
        StringBuilder otp = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            otp.append(ALPHANUMERIC_CHARS.charAt(secureRandom.nextInt(ALPHANUMERIC_CHARS.length())));
        }
        return otp.toString();
    }
    
    /**
     * Generates a 6-digit numeric OTP (default)
     * @return 6-digit numeric OTP
     */
    public static String generateDefaultOTP() {
        return generateNumericOTP(6);
    }
    
    /**
     * Validates if the provided string is a valid numeric OTP
     * @param otp OTP string to validate
     * @param expectedLength Expected length of OTP
     * @return true if valid, false otherwise
     */
    public static boolean isValidNumericOTP(String otp, int expectedLength) {
        if (otp == null || otp.length() != expectedLength) {
            return false;
        }
        
        return otp.matches("\\d{" + expectedLength + "}");
    }
}