package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Locations", indexes = {
    @Index(name = "uk_location_code", columnList = "LocationCode", unique = true),
    @Index(name = "idx_location_type", columnList = "LocationType,LocationStatus"),
    @Index(name = "idx_parent_location", columnList = "ParentLocationId"),
    @Index(name = "idx_project_node", columnList = "TreeNodeId"),
    @Index(name = "idx_inventory_capabilities", columnList = "IsInventoryLocation,IsReceivingLocation,IsIssuingLocation"),
    @Index(name = "idx_location_coordinates", columnList = "Latitude,Longitude"),
    @Index(name = "idx_location_search", columnList = "LocationName,LocationStatus,ActiveFlag"),
    @Index(name = "idx_location_address", columnList = "City,State,PinCode")
})
public class Locations extends BaseEntity {
    
    @Column(name = "LocationCode", length = 50, nullable = false, unique = true)
    private String locationCode;
    
    @Column(name = "LocationName", length = 200, nullable = false)
    private String locationName;
    
    @Column(name = "LocationType", length = 30, nullable = false)
    private String locationType; // Project, Office, Department, Warehouse
    
    // Hierarchy
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentLocationId")
    private Locations parentLocation;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TreeNodeId")
    private TreeNodes projectNode;
    
    // Address Information
    @Column(name = "Address", columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "City", length = 100)
    private String city;
    
    @Column(name = "State", length = 100)
    private String state;
    
    @Column(name = "Country", length = 100)
    private String country = "India";
    
    @Column(name = "PinCode", length = 10)
    private String pinCode;
    
    @Column(name = "Latitude", precision = 10, scale = 8)
    private BigDecimal latitude;
    
    @Column(name = "Longitude", precision = 11, scale = 8)
    private BigDecimal longitude;
    
    // Contact Information
    @Column(name = "ContactPersonName", length = 100)
    private String contactPersonName;
    
    @Column(name = "ContactPhone", length = 20)
    private String contactPhone;
    
    @Column(name = "ContactEmail", length = 100)
    private String contactEmail;
    
    // Operational Details
    @Column(name = "IsInventoryLocation")
    private Boolean isInventoryLocation = true;
    
    @Column(name = "IsReceivingLocation")
    private Boolean isReceivingLocation = true;
    
    @Column(name = "IsIssuingLocation")
    private Boolean isIssuingLocation = true;
    
    @Column(name = "StorageCapacity", precision = 10, scale = 2)
    private BigDecimal storageCapacity;
    
    @Column(name = "SecurityLevel", length = 20)
    private String securityLevel = "Standard"; // High, Standard, Basic
    
    // Operational Hours (stored as JSON)
    @Column(name = "WorkingHours", columnDefinition = "JSON")
    private String workingHours;
    
    @Column(name = "TimezoneId", length = 50)
    private String timezoneId = "Asia/Kolkata";
    
    // Status
    @Column(name = "LocationStatus", length = 20)
    private String locationStatus = "Active"; // Active, Inactive, UnderConstruction
    
    // Metadata
    @Column(name = "LocationNotes", columnDefinition = "TEXT")
    private String locationNotes;
    
    @Column(name = "FacilitiesAvailable", columnDefinition = "TEXT")
    private String facilitiesAvailable;
    
    @Column(name = "AccessRestrictions", columnDefinition = "TEXT")
    private String accessRestrictions;
    
    // Constructors
    public Locations() {
        super();
    }
    
    // Helper methods
    public String getParentLocationId() {
        return parentLocation != null ? parentLocation.getRecCode() : null;
    }
    
    public String getTreeNodeId() {
        return projectNode != null ? projectNode.getRecCode() : null;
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
    
    public Locations getParentLocation() {
        return parentLocation;
    }
    
    public void setParentLocation(Locations parentLocation) {
        this.parentLocation = parentLocation;
    }
    
    public TreeNodes getTreeNode() {
        return projectNode;
    }
    
    public void setTreeNode(TreeNodes projectNode) {
        this.projectNode = projectNode;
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
    
    public String getWorkingHours() {
        return workingHours;
    }
    
    public void setWorkingHours(String workingHours) {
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
}