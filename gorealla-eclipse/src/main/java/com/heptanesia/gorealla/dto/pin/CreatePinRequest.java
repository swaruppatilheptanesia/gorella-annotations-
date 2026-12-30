package com.heptanesia.gorealla.dto.pin;

import java.math.BigDecimal;
import java.util.Map;

import com.heptanesia.gorealla.enums.PinColor;
import com.heptanesia.gorealla.enums.PinType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreatePinRequest {
    
    @NotBlank(message = "Node Gallery ID is required")
    private String nodeGalleryId;
    
    @NotNull(message = "PDF coordinates are required")
    private Map<String, Object> pdfCoordinates;
    
    @NotNull(message = "Pin color is required")
    private PinColor pinColor;
    
    @NotNull(message = "Pin type is required")
    private PinType pinType;
    
    @NotBlank(message = "Initial note text is required")
    @Size(max = 2000, message = "Note text cannot exceed 2000 characters")
    private String noteText;
    
    // Node Status Update Fields (optional)
    private String affectedNodeId;
    private Boolean updateNodeStatus = false;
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
    public CreatePinRequest() {}
    
    // Getters and Setters
    public String getNodeGalleryId() {
        return nodeGalleryId;
    }
    
    public void setNodeGalleryId(String nodeGalleryId) {
        this.nodeGalleryId = nodeGalleryId;
    }
    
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
    
    public PinType getPinType() {
        return pinType;
    }
    
    public void setPinType(PinType pinType) {
        this.pinType = pinType;
    }
    
    public String getNoteText() {
        return noteText;
    }
    
    public void setNoteText(String noteText) {
        this.noteText = noteText;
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