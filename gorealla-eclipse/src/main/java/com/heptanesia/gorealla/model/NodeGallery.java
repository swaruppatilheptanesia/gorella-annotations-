package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "NodeGallery", indexes = {
    @Index(name = "idx_node_media", columnList = "NodeId,MediaType,ActiveFlag"),
    @Index(name = "idx_media_category", columnList = "MediaCategory,UploadedDate DESC"),
    @Index(name = "idx_public_media", columnList = "IsPublic,MediaType"),
    @Index(name = "idx_media_type", columnList = "MediaType,UploadedDate DESC"),
    @Index(name = "idx_uploaded_by", columnList = "InsertUser,UploadedDate DESC")
})
public class NodeGallery extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeId", nullable = false)
    private TreeNodes node;
    
    @Column(name = "MediaType", length = 20, nullable = false)
    private String mediaType;
    
    @Column(name = "FileName", length = 255, nullable = false)
    private String fileName;
    
    @Column(name = "OriginalFileName", length = 255)
    private String originalFileName;
    
    @Column(name = "FilePath", length = 500)
    private String filePath;
    
    @Column(name = "FileSize")
    private Long fileSize;
    
    @Column(name = "MimeType", length = 100)
    private String mimeType;
    
    @Column(name = "Caption", columnDefinition = "TEXT")
    private String caption;
    
    @Column(name = "MediaCategory", length = 50)
    private String mediaCategory;
    
    @Column(name = "ThumbnailPath", length = 500)
    private String thumbnailPath;
    
    @Column(name = "UploadedDate")
    private LocalDateTime uploadedDate = LocalDateTime.now();
    
    @Column(name = "IsPublic")
    private Boolean isPublic = true;
    
    @Column(name = "SortOrder")
    private Integer sortOrder = 0;
    
    @Column(name = "Metadata", columnDefinition = "JSON")
    private String metadata;
    
    // Constructors
    public NodeGallery() {
        super();
    }
    
    // Helper methods
    public boolean isImage() {
        return "Image".equals(mediaType) || 
               (mimeType != null && mimeType.startsWith("image/"));
    }
    
    public boolean isVideo() {
        return "Video".equals(mediaType) || 
               (mimeType != null && mimeType.startsWith("video/"));
    }
    
    public boolean isDocument() {
        return "Document".equals(mediaType);
    }
    
    // Getters and Setters
    public TreeNodes getNode() {
        return node;
    }
    
    public void setNode(TreeNodes node) {
        this.node = node;
    }
    
    public String getMediaType() {
        return mediaType;
    }
    
    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getOriginalFileName() {
        return originalFileName;
    }
    
    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getMimeType() {
        return mimeType;
    }
    
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    
    public String getCaption() {
        return caption;
    }
    
    public void setCaption(String caption) {
        this.caption = caption;
    }
    
    public String getMediaCategory() {
        return mediaCategory;
    }
    
    public void setMediaCategory(String mediaCategory) {
        this.mediaCategory = mediaCategory;
    }
    
    public String getThumbnailPath() {
        return thumbnailPath;
    }
    
    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }
    
    public LocalDateTime getUploadedDate() {
        return uploadedDate;
    }
    
    public void setUploadedDate(LocalDateTime uploadedDate) {
        this.uploadedDate = uploadedDate;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }
}