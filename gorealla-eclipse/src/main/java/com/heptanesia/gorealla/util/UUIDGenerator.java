package com.heptanesia.gorealla.util;

import java.util.UUID;

public class UUIDGenerator {
    
    private UUIDGenerator() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Generates a new UUID as String
     * @return UUID string
     */
    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Generates a new UUID without hyphens
     * @return UUID string without hyphens
     */
    public static String generateCompactUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }
    
    /**
     * Validates if a string is a valid UUID
     * @param uuid String to validate
     * @return true if valid UUID, false otherwise
     */
    public static boolean isValidUUID(String uuid) {
        if (uuid == null) {
            return false;
        }
        try {
            UUID.fromString(uuid);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Generates a short 8-character unique ID (less secure, for display purposes)
     * @return 8-character string
     */
    public static String generateShortId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}