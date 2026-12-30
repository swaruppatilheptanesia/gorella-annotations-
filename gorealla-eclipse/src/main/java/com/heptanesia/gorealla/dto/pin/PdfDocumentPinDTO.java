package com.heptanesia.gorealla.dto.pin;

import com.heptanesia.gorealla.enums.PinColor;
import com.heptanesia.gorealla.enums.PinStatus;
import com.heptanesia.gorealla.enums.PinType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PdfDocumentPinDTO {
    
    private String recCode;
    private String nodeGalleryId;
    private String nodeGalleryFileName;
    private String nodeId;
    private String nodeName;
    private Map<String, Object> pdfCoordinates;
    private PinColor pinColor;
    private PinStatus pinStatus;
    private PinType pinType;
    private Integer pageNumber;
    private Integer displayOrder;
    
    // Node Status Update Fields
    private String affectedNodeId;
    private String affectedNodeName;
    private Boolean updateNodeStatus;
    private String targetNodeStatus;
    
    // Notes in this pin
    private List<PdfPinNoteDTO> notes;
    private Integer noteCount;
    
    // Audit fields
    private String insertUser;
    private String insertUserName;
    private LocalDateTime insertDate;
    private Boolean activeFlag;
    private String updateUser;
    private String updateUserName;
    private LocalDateTime updateDate;
    
    // Constructors
    public PdfDocumentPinDTO() {}
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getNodeGalleryId() {
        return nodeGalleryId;
    }
    
    public void setNodeGalleryId(String nodeGalleryId) {
        this.nodeGalleryId = nodeGalleryId;
    }
    
    public String getNodeGalleryFileName() {
        return nodeGalleryFileName;
    }
    
    public void setNodeGalleryFileName(String nodeGalleryFileName) {
        this.nodeGalleryFileName = nodeGalleryFileName;
    }
    
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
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
    
    public Integer getPageNumber() {
        return pageNumber;
    }
    
    public void setPageNumber(Integer pageNumber) {
        this.pageNumber = pageNumber;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public String getAffectedNodeId() {
        return affectedNodeId;
    }
    
    public void setAffectedNodeId(String affectedNodeId) {
        this.affectedNodeId = affectedNodeId;
    }
    
    public String getAffectedNodeName() {
        return affectedNodeName;
    }
    
    public void setAffectedNodeName(String affectedNodeName) {
        this.affectedNodeName = affectedNodeName;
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
    
    public List<PdfPinNoteDTO> getNotes() {
        return notes;
    }
    
    public void setNotes(List<PdfPinNoteDTO> notes) {
        this.notes = notes;
    }
    
    public Integer getNoteCount() {
        return noteCount;
    }
    
    public void setNoteCount(Integer noteCount) {
        this.noteCount = noteCount;
    }
    
    public String getInsertUser() {
        return insertUser;
    }
    
    public void setInsertUser(String insertUser) {
        this.insertUser = insertUser;
    }
    
    public String getInsertUserName() {
        return insertUserName;
    }
    
    public void setInsertUserName(String insertUserName) {
        this.insertUserName = insertUserName;
    }
    
    public LocalDateTime getInsertDate() {
        return insertDate;
    }
    
    public void setInsertDate(LocalDateTime insertDate) {
        this.insertDate = insertDate;
    }
    
    public Boolean getActiveFlag() {
        return activeFlag;
    }
    
    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }
    
    public String getUpdateUser() {
        return updateUser;
    }
    
    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }
    
    public String getUpdateUserName() {
        return updateUserName;
    }
    
    public void setUpdateUserName(String updateUserName) {
        this.updateUserName = updateUserName;
    }
    
    public LocalDateTime getUpdateDate() {
        return updateDate;
    }
    
    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }
}