package com.heptanesia.gorealla.enums;

public enum PinType {
    ISSUE("Issue", "Blocked"),
    IN_PROGRESS("In Progress", "In Progress"),
    COMPLETE("Complete", "Completed"),
    NOTE("Note", null); // Notes don't update node status
    
    private final String displayName;
    private final String defaultNodeStatus;
    
    PinType(String displayName, String defaultNodeStatus) {
        this.displayName = displayName;
        this.defaultNodeStatus = defaultNodeStatus;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDefaultNodeStatus() {
        return defaultNodeStatus;
    }
    
    public boolean updatesNodeStatus() {
        return defaultNodeStatus != null;
    }
    
    public static PinType fromString(String type) {
        try {
            return PinType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid pin type: " + type + 
                ". Valid types are: " + java.util.Arrays.toString(PinType.values()));
        }
    }
}