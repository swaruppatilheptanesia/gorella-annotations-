package com.heptanesia.gorealla.enums;

public enum PinStatus {
    ACTIVE("Active"),
    RESOLVED("Resolved"),
    ARCHIVED("Archived");
    
    private final String displayName;
    
    PinStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public static PinStatus fromString(String status) {
        try {
            return PinStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid pin status: " + status + 
                ". Valid statuses are: " + java.util.Arrays.toString(PinStatus.values()));
        }
    }
}