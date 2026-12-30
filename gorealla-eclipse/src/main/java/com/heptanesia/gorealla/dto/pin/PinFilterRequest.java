package com.heptanesia.gorealla.dto.pin;

import com.heptanesia.gorealla.enums.PinColor;
import com.heptanesia.gorealla.enums.PinStatus;
import com.heptanesia.gorealla.enums.PinType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

public class PinFilterRequest {
    
    private String nodeGalleryId;
    private Integer pageNumber;
    private List<PinColor> pinColors;
    private List<PinStatus> pinStatuses;
    private List<PinType> pinTypes;
    private List<String> userIds;
    
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateFrom;
    
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateTo;
    
    // Node-related filters
    private String affectedNodeId;
    private Boolean updateNodeStatus;
    
    // Constructors
    public PinFilterRequest() {}
    
    // Getters and Setters
    public String getNodeGalleryId() {
        return nodeGalleryId;
    }
    
    public void setNodeGalleryId(String nodeGalleryId) {
        this.nodeGalleryId = nodeGalleryId;
    }
    
    public Integer getPageNumber() {
        return pageNumber;
    }
    
    public void setPageNumber(Integer pageNumber) {
        this.pageNumber = pageNumber;
    }
    
    public List<PinColor> getPinColors() {
        return pinColors;
    }
    
    public void setPinColors(List<PinColor> pinColors) {
        this.pinColors = pinColors;
    }
    
    public List<PinStatus> getPinStatuses() {
        return pinStatuses;
    }
    
    public void setPinStatuses(List<PinStatus> pinStatuses) {
        this.pinStatuses = pinStatuses;
    }
    
    public List<PinType> getPinTypes() {
        return pinTypes;
    }
    
    public void setPinTypes(List<PinType> pinTypes) {
        this.pinTypes = pinTypes;
    }
    
    public List<String> getUserIds() {
        return userIds;
    }
    
    public void setUserIds(List<String> userIds) {
        this.userIds = userIds;
    }
    
    public LocalDateTime getDateFrom() {
        return dateFrom;
    }
    
    public void setDateFrom(LocalDateTime dateFrom) {
        this.dateFrom = dateFrom;
    }
    
    public LocalDateTime getDateTo() {
        return dateTo;
    }
    
    public void setDateTo(LocalDateTime dateTo) {
        this.dateTo = dateTo;
    }
    
    public String getAffectedNodeId() {
        return affectedNodeId;
    }
    
    public void setAffectedNodeId(String affectedNodeId) {
        this.affectedNodeId = affectedNodeId;
    }
    
    public Boolean getUpdateNodeStatus() {
        return updateNodeStatus;
    }
    
    public void setUpdateNodeStatus(Boolean updateNodeStatus) {
        this.updateNodeStatus = updateNodeStatus;
    }
}