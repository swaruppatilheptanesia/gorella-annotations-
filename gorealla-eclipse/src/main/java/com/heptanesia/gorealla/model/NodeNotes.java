package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "NodeNotes", indexes = {
    @Index(name = "idx_node_notes", columnList = "NodeId,NoteType,ActiveFlag"),
    @Index(name = "idx_note_thread", columnList = "ParentNoteId"),
    @Index(name = "idx_important_notes", columnList = "IsImportant,InsertDate DESC"),
    @Index(name = "idx_note_type", columnList = "NoteType,InsertDate DESC"),
    @Index(name = "idx_user_notes", columnList = "InsertUser,InsertDate DESC"),
    @Index(name = "idx_nodegallery_notes", columnList = "NodeId,NodeGalleryId")
})
public class NodeNotes extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeId", nullable = false)
    private TreeNodes node;
    
    @Column(name = "NodeGalleryId", length = 36)
    private String nodeGalleryId;
    
    @Column(name = "FlagId", length = 36)
    private String flagId;
    
    @Column(name = "NoteType", length = 50)
    private String noteType = "General";
    
    @Column(name = "Subject", length = 200)
    private String subject;
    
    @Column(name = "NoteContent", columnDefinition = "TEXT", nullable = false)
    private String noteContent;
    
    @Column(name = "IsImportant")
    private Boolean isImportant = false;
    
    @Column(name = "IsPrivate")
    private Boolean isPrivate = false;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentNoteId")
    private NodeNotes parentNote;
    
    @Column(name = "AttachmentCount")
    private Integer attachmentCount = 0;
    
    @Transient
    private String insertUserName;
    
    // Add getter and setter
    public String getInsertUserName() {
        return insertUserName;
    }
    
    public void setInsertUserName(String insertUserName) {
        this.insertUserName = insertUserName;
    }
    
    // Constructors
    public NodeNotes() {
        super();
    }
    
    // Helper methods
    public boolean isThreaded() {
        return parentNote != null;
    }
    
    // Getters and Setters
    public TreeNodes getNode() {
        return node;
    }
    
    public void setNode(TreeNodes node) {
        this.node = node;
    }
    
    public String getNodeGalleryId() {
        return nodeGalleryId;
    }
    
    public void setNodeGalleryId(String nodeGalleryId) {
        this.nodeGalleryId = nodeGalleryId;
    }
    
    public String getFlagId() {
        return flagId;
    }
    
    public void setFlagId(String flagId) {
        this.flagId = flagId;
    }
    
    public String getNoteType() {
        return noteType;
    }
    
    public void setNoteType(String noteType) {
        this.noteType = noteType;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getNoteContent() {
        return noteContent;
    }
    
    public void setNoteContent(String noteContent) {
        this.noteContent = noteContent;
    }
    
    public Boolean getIsImportant() {
        return isImportant;
    }
    
    public void setIsImportant(Boolean isImportant) {
        this.isImportant = isImportant;
    }
    
    public Boolean getIsPrivate() {
        return isPrivate;
    }
    
    public void setIsPrivate(Boolean isPrivate) {
        this.isPrivate = isPrivate;
    }
    
    public NodeNotes getParentNote() {
        return parentNote;
    }
    
    public void setParentNote(NodeNotes parentNote) {
        this.parentNote = parentNote;
    }
    
    public Integer getAttachmentCount() {
        return attachmentCount;
    }
    
    public void setAttachmentCount(Integer attachmentCount) {
        this.attachmentCount = attachmentCount;
    }
}