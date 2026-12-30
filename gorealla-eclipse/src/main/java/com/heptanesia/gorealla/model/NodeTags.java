package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "NodeTags", indexes = {
    @Index(name = "idx_node_tags", columnList = "NodeId,TagType,ActiveFlag"),
    @Index(name = "idx_structured_tags", columnList = "TagDefinitionId,TaggedDate DESC"),
    @Index(name = "idx_freeform_tags", columnList = "FreeFormTagValue,TaggedDate DESC"),
    @Index(name = "idx_tagged_by", columnList = "TaggedBy,TaggedDate DESC")
})
public class NodeTags extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeId", nullable = false)
    private TreeNodes node;
    
    @Column(name = "TagType", length = 20, nullable = false)
    private String tagType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TagCategoryId")
    private TagCategories tagCategory;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TagDefinitionId")
    private TagDefinitions tagDefinition;
    
    @Column(name = "FreeFormTagValue", length = 200)
    private String freeFormTagValue;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TaggedBy", nullable = false)
    private User taggedBy;
    
    @Column(name = "TaggedDate")
    private LocalDateTime taggedDate = LocalDateTime.now();
    
    @Column(name = "TagNotes", columnDefinition = "TEXT")
    private String tagNotes;
    
    // Constructors
    public NodeTags() {
        super();
    }
    
    // Helper methods
    public String getTagValue() {
        if ("Structured".equals(tagType) && tagDefinition != null) {
            return tagDefinition.getTagValue();
        } else if ("FreeForm".equals(tagType)) {
            return freeFormTagValue;
        }
        return null;
    }
    
    // Getters and Setters
    public TreeNodes getNode() {
        return node;
    }
    
    public void setNode(TreeNodes node) {
        this.node = node;
    }
    
    public String getTagType() {
        return tagType;
    }
    
    public void setTagType(String tagType) {
        this.tagType = tagType;
    }
    
    public TagCategories getTagCategory() {
        return tagCategory;
    }
    
    public void setTagCategory(TagCategories tagCategory) {
        this.tagCategory = tagCategory;
    }
    
    public TagDefinitions getTagDefinition() {
        return tagDefinition;
    }
    
    public void setTagDefinition(TagDefinitions tagDefinition) {
        this.tagDefinition = tagDefinition;
    }
    
    public String getFreeFormTagValue() {
        return freeFormTagValue;
    }
    
    public void setFreeFormTagValue(String freeFormTagValue) {
        this.freeFormTagValue = freeFormTagValue;
    }
    
    public User getTaggedBy() {
        return taggedBy;
    }
    
    public void setTaggedBy(User taggedBy) {
        this.taggedBy = taggedBy;
    }
    
    public LocalDateTime getTaggedDate() {
        return taggedDate;
    }
    
    public void setTaggedDate(LocalDateTime taggedDate) {
        this.taggedDate = taggedDate;
    }
    
    public String getTagNotes() {
        return tagNotes;
    }
    
    public void setTagNotes(String tagNotes) {
        this.tagNotes = tagNotes;
    }
}