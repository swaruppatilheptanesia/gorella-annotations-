package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "PdfPinNote", indexes = {
    @Index(name = "idx_pin_notes", columnList = "PinId,NoteOrder,ActiveFlag"),
    @Index(name = "idx_note_user", columnList = "InsertUser,InsertDate")
})
public class PdfPinNote extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PinId", nullable = false)
    private PdfDocumentPin pin;
    
    @Column(name = "NoteText", columnDefinition = "TEXT", nullable = false)
    private String noteText;
    
    @Column(name = "NoteOrder")
    private Integer noteOrder = 0;
    
    @Column(name = "IsEditable")
    private Boolean isEditable = true;
    
    // Constructors
    public PdfPinNote() {
        super();
    }
    
    public PdfPinNote(PdfDocumentPin pin, String noteText) {
        super();
        this.pin = pin;
        this.noteText = noteText;
    }
    
    // JPA Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (isEditable == null) isEditable = true;
        if (noteOrder == null) noteOrder = 0;
    }
    
    // Helper methods
    public String getPinId() {
        return pin != null ? pin.getRecCode() : null;
    }
    
    // Getters and Setters
    public PdfDocumentPin getPin() {
        return pin;
    }
    
    public void setPin(PdfDocumentPin pin) {
        this.pin = pin;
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
}