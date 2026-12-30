package com.heptanesia.gorealla.dto.master;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocationSearchRequest {
    
    private String locationType;
    private String locationStatus;
    private String parentLocationId;
    private String projectNodeId;
    private String city;
    private String state;
    private String pinCode;
    private String securityLevel;
    private Boolean isInventoryLocation;
    private Boolean isReceivingLocation;
    private Boolean isIssuingLocation;
    private Boolean includeInactive;
    
    // Constructors
    public LocationSearchRequest() {
    }
    
    // Getters and Setters
    public String getLocationType() {
        return locationType;
    }
    
    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }
    
    public String getLocationStatus() {
        return locationStatus;
    }
    
    public void setLocationStatus(String locationStatus) {
        this.locationStatus = locationStatus;
    }
    
    public String getParentLocationId() {
        return parentLocationId;
    }
    
    public void setParentLocationId(String parentLocationId) {
        this.parentLocationId = parentLocationId;
    }
    
    public String getTreeNodeId() {
        return projectNodeId;
    }
    
    public void setTreeNodeId(String projectNodeId) {
        this.projectNodeId = projectNodeId;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getState() {
        return state;
    }
    
    public void setState(String state) {
        this.state = state;
    }
    
    public String getPinCode() {
        return pinCode;
    }
    
    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }
    
    public String getSecurityLevel() {
        return securityLevel;
    }
    
    public void setSecurityLevel(String securityLevel) {
        this.securityLevel = securityLevel;
    }
    
    public Boolean getIsInventoryLocation() {
        return isInventoryLocation;
    }
    
    public void setIsInventoryLocation(Boolean isInventoryLocation) {
        this.isInventoryLocation = isInventoryLocation;
    }
    
    public Boolean getIsReceivingLocation() {
        return isReceivingLocation;
    }
    
    public void setIsReceivingLocation(Boolean isReceivingLocation) {
        this.isReceivingLocation = isReceivingLocation;
    }
    
    public Boolean getIsIssuingLocation() {
        return isIssuingLocation;
    }
    
    public void setIsIssuingLocation(Boolean isIssuingLocation) {
        this.isIssuingLocation = isIssuingLocation;
    }
    
    public Boolean getIncludeInactive() {
        return includeInactive;
    }
    
    public void setIncludeInactive(Boolean includeInactive) {
        this.includeInactive = includeInactive;
    }
}