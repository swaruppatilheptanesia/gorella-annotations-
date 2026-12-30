package com.heptanesia.gorealla.dto.pin;

import java.time.LocalDateTime;

public class PdfPinNoteDTO {
    
    private String recCode;
    private String pinId;
    private String noteText;
    private Integer noteOrder;
    private Boolean isEditable;
    
    // Audit fields
    private String insertUser;
    private String insertUserName;
    private LocalDateTime insertDate;
    private Boolean activeFlag;
    private String updateUser;
    private String updateUserName;
    private LocalDateTime updateDate;
    
    // Constructors
    public PdfPinNoteDTO() {}
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getPinId() {
        return pinId;
    }
    
    public void setPinId(String pinId) {
        this.pinId = pinId;
    }
    
    public String getNoteText() {
        return noteText;
    }
    
    public void setNoteText(String noteText) {
        this.noteText = noteText;
    }
    
    public Integer getNoteOrder() {
        return noteOrder;
    }
    
    public void setNoteOrder(Integer noteOrder) {
        this.noteOrder = noteOrder;
    }
    
    public Boolean getIsEditable() {
        return isEditable;
    }
    
    public void setIsEditable(Boolean isEditable) {
        this.isEditable = isEditable;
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