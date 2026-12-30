package com.heptanesia.gorealla.util;

import java.util.regex.Pattern;

public class MobileNumberValidator {
    
    // Indian mobile number pattern (10 digits starting with 6, 7, 8, or 9)
    private static final Pattern INDIAN_MOBILE_PATTERN = 
        Pattern.compile("^[6-9]\\d{9}$");
    
    // Pattern with country code
    private static final Pattern INDIAN_MOBILE_WITH_CODE_PATTERN = 
        Pattern.compile("^(\\+91|91)?[6-9]\\d{9}$");
    
    // Generic international pattern (E.164 format)
    private static final Pattern INTERNATIONAL_MOBILE_PATTERN = 
        Pattern.compile("^\\+[1-9]\\d{1,14}$");
    
    private MobileNumberValidator() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Validates Indian mobile number (10 digits)
     * @param mobile Mobile number to validate
     * @return true if valid Indian mobile number
     */
    public static boolean isValidIndianMobile(String mobile) {
        if (mobile == null) {
            return false;
        }
        
        // Remove spaces, hyphens, and other formatting
        String cleaned = mobile.replaceAll("[\\s\\-().]", "");
        
        return INDIAN_MOBILE_PATTERN.matcher(cleaned).matches();
    }
    
    /**
     * Validates Indian mobile number with optional country code
     * @param mobile Mobile number to validate
     * @return true if valid
     */
    public static boolean isValidIndianMobileWithCode(String mobile) {
        if (mobile == null) {
            return false;
        }
        
        // Remove spaces, hyphens, and other formatting
        String cleaned = mobile.replaceAll("[\\s\\-().]", "");
        
        return INDIAN_MOBILE_WITH_CODE_PATTERN.matcher(cleaned).matches();
    }
    
    /**
     * Validates international mobile number in E.164 format
     * @param mobile Mobile number to validate
     * @return true if valid
     */
    public static boolean isValidInternationalMobile(String mobile) {
        if (mobile == null) {
            return false;
        }
        
        // Remove spaces, hyphens, and other formatting
        String cleaned = mobile.replaceAll("[\\s\\-().]", "");
        
        return INTERNATIONAL_MOBILE_PATTERN.matcher(cleaned).matches();
    }
    
    /**
     * Formats mobile number to standard format (removes country code if present)
     * @param mobile Mobile number to format
     * @return Formatted mobile number (10 digits) or null if invalid
     */
    public static String formatIndianMobile(String mobile) {
        if (mobile == null) {
            return null;
        }
        
        // Remove all non-digit characters
        String digitsOnly = mobile.replaceAll("\\D", "");
        
        // Handle different cases
        if (digitsOnly.length() == 10 && digitsOnly.matches("^[6-9]\\d{9}$")) {
            return digitsOnly;
        } else if (digitsOnly.length() == 11 && digitsOnly.startsWith("0")) {
            // Remove leading 0
            String withoutZero = digitsOnly.substring(1);
            if (withoutZero.matches("^[6-9]\\d{9}$")) {
                return withoutZero;
            }
        } else if (digitsOnly.length() == 12 && digitsOnly.startsWith("91")) {
            // Remove country code
            String withoutCode = digitsOnly.substring(2);
            if (withoutCode.matches("^[6-9]\\d{9}$")) {
                return withoutCode;
            }
        }
        
        return null;
    }
    
    /**
     * Formats mobile number with country code
     * @param mobile Mobile number
     * @param countryCode Country code (e.g., "+91")
     * @return Formatted mobile number with country code
     */
    public static String formatWithCountryCode(String mobile, String countryCode) {
        String formatted = formatIndianMobile(mobile);
        if (formatted == null) {
            return null;
        }
        
        // Ensure country code starts with +
        if (!countryCode.startsWith("+")) {
            countryCode = "+" + countryCode;
        }
        
        return countryCode + formatted;
    }
    
    /**
     * Masks mobile number for display (e.g., 98765***** or +91 98765*****)
     * @param mobile Mobile number to mask
     * @return Masked mobile number
     */
    public static String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 10) {
            return mobile;
        }
        
        // Check if it has country code
        if (mobile.startsWith("+")) {
            // Keep country code and first 5 digits of number
            int numberStart = mobile.lastIndexOf(" ") + 1;
            if (numberStart == 0) {
                numberStart = mobile.length() - 10;
            }
            
            String prefix = mobile.substring(0, numberStart + 5);
            String suffix = "*".repeat(mobile.length() - prefix.length());
            return prefix + suffix;
        } else {
            // Show first 5 digits only
            String cleaned = mobile.replaceAll("\\D", "");
            if (cleaned.length() >= 10) {
                return cleaned.substring(0, 5) + "*".repeat(5);
            }
        }
        
        return mobile;
    }
}