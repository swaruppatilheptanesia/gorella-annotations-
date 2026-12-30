package com.heptanesia.gorealla.dto.node;

import org.springframework.core.io.Resource;

public class MediaDownloadDTO {
    
    private Resource resource;
    private String fileName;
    private String contentType;
    private long fileSize;
    
    // Constructors
    public MediaDownloadDTO() {
    }
    
    public MediaDownloadDTO(Resource resource, String fileName, String contentType, long fileSize) {
        this.resource = resource;
        this.fileName = fileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
    }
    
    // Getters and setters
    public Resource getResource() {
        return resource;
    }
    
    public void setResource(Resource resource) {
        this.resource = resource;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getContentType() {
        return contentType;
    }
    
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
    
    public long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
}