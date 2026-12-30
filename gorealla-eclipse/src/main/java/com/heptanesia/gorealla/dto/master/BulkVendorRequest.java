package com.heptanesia.gorealla.dto.master;

import java.util.List;

public class BulkVendorRequest {
    private List<VendorDTO> vendors;
    private String deviceId;
    private String ipAddress;
    
    // Default constructor
    public BulkVendorRequest() {}
    
    // Constructor with parameters
    public BulkVendorRequest(List<VendorDTO> vendors, String deviceId, String ipAddress) {
        this.vendors = vendors;
        this.deviceId = deviceId;
        this.ipAddress = ipAddress;
    }
    
    // Getters and setters
    public List<VendorDTO> getVendors() {
        return vendors;
    }
    
    public void setVendors(List<VendorDTO> vendors) {
        this.vendors = vendors;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}