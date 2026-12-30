package com.heptanesia.gorealla.enums;

public enum PinColor {
    RED("#FF0000"),
    YELLOW("#FFFF00"),
    ORANGE("#FFA500"),
    GREEN("#008000"),
    BLUE("#0000FF");
    
    private final String hexValue;
    
    PinColor(String hexValue) {
        this.hexValue = hexValue;
    }
    
    public String getHexValue() {
        return hexValue;
    }
    
    public static PinColor fromString(String color) {
        try {
            return PinColor.valueOf(color.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid pin color: " + color + 
                ". Valid colors are: " + java.util.Arrays.toString(PinColor.values()));
        }
    }
}