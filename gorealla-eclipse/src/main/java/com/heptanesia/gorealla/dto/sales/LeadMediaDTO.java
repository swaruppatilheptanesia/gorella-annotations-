package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadMediaDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event lead ID is required")
    private String eventLeadId;
    
    private String interactionId;
    
    @NotBlank(message = "Media type is required")
    @Size(max = 20, message = "Media type must not exceed 20 characters")
    private String mediaType;
    
    @Size(max = 50, message = "Media category must not exceed 50 characters")
    private String mediaCategory;
    
    @NotBlank(message = "File name is required")
    @Size(max = 255, message = "File name must not exceed 255 characters")
    private String fileName;
    
    @Size(max = 255, message = "Original file name must not exceed 255 characters")
    private String originalFileName;
    
    @Size(max = 500, message = "File path must not exceed 500 characters")
    private String filePath;
    
    private Long fileSize;
    
    @Size(max = 100, message = "MIME type must not exceed 100 characters")
    private String mimeType;
    
    @Size(max = 500, message = "Thumbnail path must not exceed 500 characters")
    private String thumbnailPath;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadedTimestamp;
    
    private Integer mediaDuration;
    
    @Size(max = 50, message = "Media dimensions must not exceed 50 characters")
    private String mediaDimensions;
    
    private String mediaMetadata;
    
    private Boolean isOCRProcessed;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime ocrProcessedDate;
    
    @Size(max = 20, message = "OCR status must not exceed 20 characters")
    private String ocrStatus;
    
    private BigDecimal ocrConfidence;
    
    private String ocrExtractedData;
    
    private String ocrRawText;
    
    private Boolean isManuallyVerified;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime manualVerificationDate;
    
    private String manualOverrideData;
    
    private String caption;
    
    private String mediaNotes;
    
    // Audit fields
    private String insertUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime insertDate;
    
    private String deviceId;
    private String ipAddress;
    private Boolean activeFlag;
    private String updateUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateDate;
    
    // Constructors
    public LeadMediaDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getEventLeadId() {
        return eventLeadId;
    }
    
    public void setEventLeadId(String eventLeadId) {
        this.eventLeadId = eventLeadId;
    }
    
    public String getInteractionId() {
        return interactionId;
    }
    
    public void setInteractionId(String interactionId) {
        this.interactionId = interactionId;
    }
    
    public String getMediaType() {
        return mediaType;
    }
    
    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }
    
    public String getMediaCategory() {
        return mediaCategory;
    }
    
    public void setMediaCategory(String mediaCategory) {
        this.mediaCategory = mediaCategory;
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
    
    public String getThumbnailPath() {
        return thumbnailPath;
    }
    
    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }
    
    public LocalDateTime getUploadedTimestamp() {
        return uploadedTimestamp;
    }
    
    public void setUploadedTimestamp(LocalDateTime uploadedTimestamp) {
        this.uploadedTimestamp = uploadedTimestamp;
    }
    
    public Integer getMediaDuration() {
        return mediaDuration;
    }
    
    public void setMediaDuration(Integer mediaDuration) {
        this.mediaDuration = mediaDuration;
    }
    
    public String getMediaDimensions() {
        return mediaDimensions;
    }
    
    public void setMediaDimensions(String mediaDimensions) {
        this.mediaDimensions = mediaDimensions;
    }
    
    public String getMediaMetadata() {
        return mediaMetadata;
    }
    
    public void setMediaMetadata(String mediaMetadata) {
        this.mediaMetadata = mediaMetadata;
    }
    
    public Boolean getIsOCRProcessed() {
        return isOCRProcessed;
    }
    
    public void setIsOCRProcessed(Boolean isOCRProcessed) {
        this.isOCRProcessed = isOCRProcessed;
    }
    
    public LocalDateTime getOcrProcessedDate() {
        return ocrProcessedDate;
    }
    
    public void setOcrProcessedDate(LocalDateTime ocrProcessedDate) {
        this.ocrProcessedDate = ocrProcessedDate;
    }
    
    public String getOcrStatus() {
        return ocrStatus;
    }
    
    public void setOcrStatus(String ocrStatus) {
        this.ocrStatus = ocrStatus;
    }
    
    public BigDecimal getOcrConfidence() {
        return ocrConfidence;
    }
    
    public void setOcrConfidence(BigDecimal ocrConfidence) {
        this.ocrConfidence = ocrConfidence;
    }
    
    public String getOcrExtractedData() {
        return ocrExtractedData;
    }
    
    public void setOcrExtractedData(String ocrExtractedData) {
        this.ocrExtractedData = ocrExtractedData;
    }
    
    public String getOcrRawText() {
        return ocrRawText;
    }
    
    public void setOcrRawText(String ocrRawText) {
        this.ocrRawText = ocrRawText;
    }
    
    public Boolean getIsManuallyVerified() {
        return isManuallyVerified;
    }
    
    public void setIsManuallyVerified(Boolean isManuallyVerified) {
        this.isManuallyVerified = isManuallyVerified;
    }
    
    public LocalDateTime getManualVerificationDate() {
        return manualVerificationDate;
    }
    
    public void setManualVerificationDate(LocalDateTime manualVerificationDate) {
        this.manualVerificationDate = manualVerificationDate;
    }
    
    public String getManualOverrideData() {
        return manualOverrideData;
    }
    
    public void setManualOverrideData(String manualOverrideData) {
        this.manualOverrideData = manualOverrideData;
    }
    
    public String getCaption() {
        return caption;
    }
    
    public void setCaption(String caption) {
        this.caption = caption;
    }
    
    public String getMediaNotes() {
        return mediaNotes;
    }
    
    public void setMediaNotes(String mediaNotes) {
        this.mediaNotes = mediaNotes;
    }
    
    public String getInsertUser() {
        return insertUser;
    }
    
    public void setInsertUser(String insertUser) {
        this.insertUser = insertUser;
    }
    
    public LocalDateTime getInsertDate() {
        return insertDate;
    }
    
    public void setInsertDate(LocalDateTime insertDate) {
        this.insertDate = insertDate;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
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
    
    public LocalDateTime getUpdateDate() {
        return updateDate;
    }
    
    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }
}
