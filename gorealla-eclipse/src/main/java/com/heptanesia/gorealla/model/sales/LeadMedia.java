package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "LeadMedia",
    indexes = {
        @Index(name = "idx_event_lead_media", columnList = "EventLeadId,MediaType,UploadedTimestamp"),
        @Index(name = "idx_interaction_media", columnList = "InteractionId,MediaType"),
        @Index(name = "idx_media_category", columnList = "MediaCategory,MediaType"),
        @Index(name = "idx_ocr_status", columnList = "IsOCRProcessed,OCRStatus"),
        @Index(name = "idx_media_type", columnList = "MediaType,UploadedTimestamp")
    })
public class LeadMedia extends BaseEntity {
    
    @Column(name = "EventLeadId", length = 36, nullable = false)
    private String eventLeadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EventLeadId", insertable = false, updatable = false)
    private EventLeads eventLead;
    
    @Column(name = "InteractionId", length = 36)
    private String interactionId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "InteractionId", insertable = false, updatable = false)
    private LeadInteractions interaction;
    
    @Column(name = "MediaType", length = 20, nullable = false)
    private String mediaType;
    
    @Column(name = "MediaCategory", length = 50)
    private String mediaCategory = "General";
    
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
    
    @Column(name = "ThumbnailPath", length = 500)
    private String thumbnailPath;
    
    @Column(name = "UploadedTimestamp")
    private LocalDateTime uploadedTimestamp;
    
    @Column(name = "MediaDuration")
    private Integer mediaDuration;
    
    @Column(name = "MediaDimensions", length = 50)
    private String mediaDimensions;
    
    @Column(name = "MediaMetadata", columnDefinition = "JSON")
    private String mediaMetadata;
    
    @Column(name = "IsOCRProcessed")
    private Boolean isOCRProcessed = false;
    
    @Column(name = "OCRProcessedDate")
    private LocalDateTime ocrProcessedDate;
    
    @Column(name = "OCRStatus", length = 20)
    private String ocrStatus;
    
    @Column(name = "OCRConfidence", precision = 5, scale = 2)
    private BigDecimal ocrConfidence;
    
    @Column(name = "OCRExtractedData", columnDefinition = "JSON")
    private String ocrExtractedData;
    
    @Column(name = "OCRRawText", columnDefinition = "TEXT")
    private String ocrRawText;
    
    @Column(name = "IsManuallyVerified")
    private Boolean isManuallyVerified = false;
    
    @Column(name = "ManualVerificationDate")
    private LocalDateTime manualVerificationDate;
    
    @Column(name = "ManualOverrideData", columnDefinition = "JSON")
    private String manualOverrideData;
    
    @Column(name = "Caption", columnDefinition = "TEXT")
    private String caption;
    
    @Column(name = "MediaNotes", columnDefinition = "TEXT")
    private String mediaNotes;
    
    public LeadMedia() {
        super();
        this.uploadedTimestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getEventLeadId() { return eventLeadId; }
    public void setEventLeadId(String eventLeadId) { this.eventLeadId = eventLeadId; }
    
    public EventLeads getEventLead() { return eventLead; }
    public void setEventLead(EventLeads eventLead) { this.eventLead = eventLead; }
    
    public String getInteractionId() { return interactionId; }
    public void setInteractionId(String interactionId) { this.interactionId = interactionId; }
    
    public LeadInteractions getInteraction() { return interaction; }
    public void setInteraction(LeadInteractions interaction) { this.interaction = interaction; }
    
    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }
    
    public String getMediaCategory() { return mediaCategory; }
    public void setMediaCategory(String mediaCategory) { this.mediaCategory = mediaCategory; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }
    
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    
    public String getThumbnailPath() { return thumbnailPath; }
    public void setThumbnailPath(String thumbnailPath) { this.thumbnailPath = thumbnailPath; }
    
    public LocalDateTime getUploadedTimestamp() { return uploadedTimestamp; }
    public void setUploadedTimestamp(LocalDateTime uploadedTimestamp) { this.uploadedTimestamp = uploadedTimestamp; }
    
    public Integer getMediaDuration() { return mediaDuration; }
    public void setMediaDuration(Integer mediaDuration) { this.mediaDuration = mediaDuration; }
    
    public String getMediaDimensions() { return mediaDimensions; }
    public void setMediaDimensions(String mediaDimensions) { this.mediaDimensions = mediaDimensions; }
    
    public String getMediaMetadata() { return mediaMetadata; }
    public void setMediaMetadata(String mediaMetadata) { this.mediaMetadata = mediaMetadata; }
    
    public Boolean getIsOCRProcessed() { return isOCRProcessed; }
    public void setIsOCRProcessed(Boolean isOCRProcessed) { this.isOCRProcessed = isOCRProcessed; }
    
    public LocalDateTime getOcrProcessedDate() { return ocrProcessedDate; }
    public void setOcrProcessedDate(LocalDateTime ocrProcessedDate) { this.ocrProcessedDate = ocrProcessedDate; }
    
    public String getOcrStatus() { return ocrStatus; }
    public void setOcrStatus(String ocrStatus) { this.ocrStatus = ocrStatus; }
    
    public BigDecimal getOcrConfidence() { return ocrConfidence; }
    public void setOcrConfidence(BigDecimal ocrConfidence) { this.ocrConfidence = ocrConfidence; }
    
    public String getOcrExtractedData() { return ocrExtractedData; }
    public void setOcrExtractedData(String ocrExtractedData) { this.ocrExtractedData = ocrExtractedData; }
    
    public String getOcrRawText() { return ocrRawText; }
    public void setOcrRawText(String ocrRawText) { this.ocrRawText = ocrRawText; }
    
    public Boolean getIsManuallyVerified() { return isManuallyVerified; }
    public void setIsManuallyVerified(Boolean isManuallyVerified) { this.isManuallyVerified = isManuallyVerified; }
    
    public LocalDateTime getManualVerificationDate() { return manualVerificationDate; }
    public void setManualVerificationDate(LocalDateTime manualVerificationDate) { this.manualVerificationDate = manualVerificationDate; }
    
    public String getManualOverrideData() { return manualOverrideData; }
    public void setManualOverrideData(String manualOverrideData) { this.manualOverrideData = manualOverrideData; }
    
    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
    
    public String getMediaNotes() { return mediaNotes; }
    public void setMediaNotes(String mediaNotes) { this.mediaNotes = mediaNotes; }
}