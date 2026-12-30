package com.heptanesia.gorealla.model;

import com.heptanesia.gorealla.enums.PinColor;
import com.heptanesia.gorealla.enums.PinStatus;
import com.heptanesia.gorealla.enums.PinType;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "PdfDocumentPin", indexes = {
    @Index(name = "idx_node_gallery_pin", columnList = "NodeGalleryId,PageNumber,ActiveFlag"),
    @Index(name = "idx_pin_status", columnList = "PinStatus,InsertDate"),
    @Index(name = "idx_pin_type", columnList = "PinType,InsertDate"),
    @Index(name = "idx_pin_color", columnList = "PinColor,InsertDate"),
    @Index(name = "idx_pin_user", columnList = "InsertUser,InsertDate"),
    @Index(name = "idx_pin_page", columnList = "PageNumber,DisplayOrder"),
    @Index(name = "idx_affected_node", columnList = "AffectedNodeId,PinType")
})
public class PdfDocumentPin extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeGalleryId", nullable = false)
    private NodeGallery nodeGallery;
    
    @Column(name = "PdfCoordinates", columnDefinition = "JSON", nullable = false)
    private String pdfCoordinates;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "PinColor", length = 20, nullable = false)
    private PinColor pinColor;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "PinStatus", length = 20, nullable = false)
    private PinStatus pinStatus = PinStatus.ACTIVE;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "PinType", length = 20, nullable = false)
    private PinType pinType;
    
    @Column(name = "PageNumber", nullable = false)
    private Integer pageNumber;
    
    @Column(name = "DisplayOrder")
    private Integer displayOrder = 0;
    
    // Node Status Update Fields
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AffectedNodeId")
    private TreeNodes affectedNode;
    
    @Column(name = "UpdateNodeStatus")
    private Boolean updateNodeStatus = false;
    
    @Column(name = "TargetNodeStatus", length = 50)
    private String targetNodeStatus;
    
    @OneToMany(mappedBy = "pin", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("noteOrder ASC")
    private List<PdfPinNote> notes;
    
    // Constructors
    public PdfDocumentPin() {
        super();
    }
    
    public PdfDocumentPin(NodeGallery nodeGallery, String pdfCoordinates, PinColor pinColor, 
                         PinType pinType, Integer pageNumber) {
        super();
        this.nodeGallery = nodeGallery;
        this.pdfCoordinates = pdfCoordinates;
        this.pinColor = pinColor;
        this.pinType = pinType;
        this.pageNumber = pageNumber;
    }
    
    // JPA Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (updateNodeStatus == null) updateNodeStatus = false;
        if (pinStatus == null) pinStatus = PinStatus.ACTIVE;
        if (displayOrder == null) displayOrder = 0;
    }
    
    // Helper methods
    public String getNodeGalleryId() {
        return nodeGallery != null ? nodeGallery.getRecCode() : null;
    }
    
    public String getAffectedNodeId() {
        return affectedNode != null ? affectedNode.getRecCode() : null;
    }
    
    // Getters and Setters
    public NodeGallery getNodeGallery() {
        return nodeGallery;
    }
    
    public void setNodeGallery(NodeGallery nodeGallery) {
        this.nodeGallery = nodeGallery;
    }
    
    public String getPdfCoordinates() {
        return pdfCoordinates;
    }
    
    public void setPdfCoordinates(String pdfCoordinates) {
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
    
    public List<PdfPinNote> getNotes() {
        return notes;
    }
    
    public void setNotes(List<PdfPinNote> notes) {
        this.notes = notes;
    }
    
    public TreeNodes getAffectedNode() {
        return affectedNode;
    }
    
    public void setAffectedNode(TreeNodes affectedNode) {
        this.affectedNode = affectedNode;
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