package com.heptanesia.gorealla.dto.node;

import org.springframework.core.io.Resource;

public class MediaStreamDTO {
    
    private Resource resource;
    private String contentType;
    private long fileSize;
    private long contentLength;
    private String contentRange;
    
    // Constructors
    public MediaStreamDTO() {
    }
    
    public MediaStreamDTO(Resource resource, String contentType, long fileSize) {
        this.resource = resource;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.contentLength = fileSize;
    }
    
    // Getters and setters
    public Resource getResource() {
        return resource;
    }
    
    public void setResource(Resource resource) {
        this.resource = resource;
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
    
    public long getContentLength() {
        return contentLength;
    }
    
    public void setContentLength(long contentLength) {
        this.contentLength = contentLength;
    }
    
    public String getContentRange() {
        return contentRange;
    }
    
    public void setContentRange(String contentRange) {
        this.contentRange = contentRange;
    }
}