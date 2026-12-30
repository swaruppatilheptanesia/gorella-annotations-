package com.heptanesia.gorealla.dto.pin;

import java.math.BigDecimal;
import java.util.Map;

import com.heptanesia.gorealla.enums.PinColor;
import com.heptanesia.gorealla.enums.PinStatus;
import com.heptanesia.gorealla.enums.PinType;

public class UpdatePinRequest {
    
    private Map<String, Object> pdfCoordinates;
    private PinColor pinColor;
    private PinStatus pinStatus;
    private PinType pinType;
    
    // Node Status Update Fields
    private String affectedNodeId;
    private Boolean updateNodeStatus;
    private String targetNodeStatus;
    
 // Image context for coordinate calculation
    @SuppressWarnings("unused")
	private Integer imageWidth;
    @SuppressWarnings("unused")
    private Integer imageHeight;

    // Zoom context
    @SuppressWarnings("unused")
    private BigDecimal zoomLevel;
    
    // Constructors
    public UpdatePinRequest() {}
    
    // Getters and Setters
    public Map<String, Object> getPdfCoordinates() {
        return pdfCoordinates;
    }
    
    public void setPdfCoordinates(Map<String, Object> pdfCoordinates) {
        this.pdfCoordinates = pdfCoordinates;
    }
    
    public PinColor getPinColor() {
        return pinColor;
    }
    
    public void setPinColor(PinColor pinColor) {
        this.pinColor = pinColor;
    }
    
    public PinStatus getPinStatus() {
        return pinStatus;
    }
    
    public void setPinStatus(PinStatus pinStatus) {
        this.pinStatus = pinStatus;
    }
    
    public PinType getPinType() {
        return pinType;
    }
    
    public void setPinType(PinType pinType) {
        this.pinType = pinType;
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
    
    public String getTargetNodeStatus() {
        return targetNodeStatus;
    }
    
    public void setTargetNodeStatus(String targetNodeStatus) {
        this.targetNodeStatus = targetNodeStatus;
    }
}