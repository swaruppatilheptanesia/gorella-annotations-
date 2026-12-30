package com.heptanesia.gorealla.dto.master;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocationDTO extends BaseDTO {
    
    @NotBlank(message = "Location code is required")
    @Size(max = 50, message = "Location code must not exceed 50 characters")
    private String locationCode;
    
    @NotBlank(message = "Location name is required")
    @Size(max = 200, message = "Location name must not exceed 200 characters")
    private String locationName;
    
    @NotBlank(message = "Location type is required")
    @Size(max = 30, message = "Location type must not exceed 30 characters")
    private String locationType; // Project, Office, Department, Warehouse
    
    // Hierarchy
    private String parentLocationId;
    private String parentLocationName;
    private String projectNodeId;
    private String projectNodeName;
    
    // Address Information
    @Size(max = 5000, message = "Address must not exceed 5000 characters")
    private String address;
    
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;
    
    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;
    
    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;
    
    @Size(max = 10, message = "Pin code must not exceed 10 characters")
    @Pattern(regexp = "^[0-9]{6}$", message = "Pin code must be 6 digits")
    private String pinCode;
    
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private BigDecimal latitude;
    
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private BigDecimal longitude;
    
    // Contact Information
    @Size(max = 100, message = "Contact person name must not exceed 100 characters")
    private String contactPersonName;
    
    @Size(max = 20, message = "Contact phone must not exceed 20 characters")
    @Pattern(regexp = "^[+]?[0-9\\s\\-()]+$", message = "Invalid phone number format")
    private String contactPhone;
    
    @Size(max = 100, message = "Contact email must not exceed 100 characters")
    @Email(message = "Invalid email format")
    private String contactEmail;
    
    // Operational Details
    private Boolean isInventoryLocation;
    private Boolean isReceivingLocation;
    private Boolean isIssuingLocation;
    
    @DecimalMin(value = "0.0", message = "Storage capacity cannot be negative")
    private BigDecimal storageCapacity;
    
    @Size(max = 20, message = "Security level must not exceed 20 characters")
    private String securityLevel; // High, Standard, Basic
    
    // Operational Hours (JSON as Map)
    private Map<String, Object> workingHours;
    
    @Size(max = 50, message = "Timezone ID must not exceed 50 characters")
    private String timezoneId;
    
    // Status
    @Size(max = 20, message = "Location status must not exceed 20 characters")
    private String locationStatus; // Active, Inactive, UnderConstruction
    
    // Metadata
    @Size(max = 5000, message = "Location notes must not exceed 5000 characters")
    private String locationNotes;
    
    @Size(max = 5000, message = "Facilities available must not exceed 5000 characters")
    private String facilitiesAvailable;
    
    @Size(max = 5000, message = "Access restrictions must not exceed 5000 characters")
    private String accessRestrictions;
    
    // Computed fields
    private Boolean hasChildren;
    private Integer childCount;
    
    // Constructors
    public LocationDTO() {
        super();
    }
    
    // Getters and Setters
    public String getLocationCode() {
        return locationCode;
    }
    
    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }
    
    public String getLocationName() {
        return locationName;
    }
    
    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }
    
    public String getLocationType() {
        return locationType;
    }
    
    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }
    
    public String getParentLocationId() {
        return parentLocationId;
    }
    
    public void setParentLocationId(String parentLocationId) {
        this.parentLocationId = parentLocationId;
    }
    
    public String getParentLocationName() {
        return parentLocationName;
    }
    
    public void setParentLocationName(String parentLocationName) {
        this.parentLocationName = parentLocationName;
    }
    
    public String getTreeNodeId() {
        return projectNodeId;
    }
    
    public void setTreeNodeId(String projectNodeId) {
        this.projectNodeId = projectNodeId;
    }
    
    public String getTreeNodeName() {
        return projectNodeName;
    }
    
    public void setTreeNodeName(String projectNodeName) {
        this.projectNodeName = projectNodeName;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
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
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getPinCode() {
        return pinCode;
    }
    
    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }
    
    public BigDecimal getLatitude() {
        return latitude;
    }
    
    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }
    
    public BigDecimal getLongitude() {
        return longitude;
    }
    
    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }
    
    public String getContactPersonName() {
        return contactPersonName;
    }
    
    public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }
    
    public String getContactPhone() {
        return contactPhone;
    }
    
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
    
    public String getContactEmail() {
        return contactEmail;
    }
    
    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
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
    
    public BigDecimal getStorageCapacity() {
        return storageCapacity;
    }
    
    public void setStorageCapacity(BigDecimal storageCapacity) {
        this.storageCapacity = storageCapacity;
    }
    
    public String getSecurityLevel() {
        return securityLevel;
    }
    
    public void setSecurityLevel(String securityLevel) {
        this.securityLevel = securityLevel;
    }
    
    public Map<String, Object> getWorkingHours() {
        return workingHours;
    }
    
    public void setWorkingHours(Map<String, Object> workingHours) {
        this.workingHours = workingHours;
    }
    
    public String getTimezoneId() {
        return timezoneId;
    }
    
    public void setTimezoneId(String timezoneId) {
        this.timezoneId = timezoneId;
    }
    
    public String getLocationStatus() {
        return locationStatus;
    }
    
    public void setLocationStatus(String locationStatus) {
        this.locationStatus = locationStatus;
    }
    
    public String getLocationNotes() {
        return locationNotes;
    }
    
    public void setLocationNotes(String locationNotes) {
        this.locationNotes = locationNotes;
    }
    
    public String getFacilitiesAvailable() {
        return facilitiesAvailable;
    }
    
    public void setFacilitiesAvailable(String facilitiesAvailable) {
        this.facilitiesAvailable = facilitiesAvailable;
    }
    
    public String getAccessRestrictions() {
        return accessRestrictions;
    }
    
    public void setAccessRestrictions(String accessRestrictions) {
        this.accessRestrictions = accessRestrictions;
    }
    
    public Boolean getHasChildren() {
        return hasChildren;
    }
    
    public void setHasChildren(Boolean hasChildren) {
        this.hasChildren = hasChildren;
    }
    
    public Integer getChildCount() {
        return childCount;
    }
    
    public void setChildCount(Integer childCount) {
        this.childCount = childCount;
    }
}