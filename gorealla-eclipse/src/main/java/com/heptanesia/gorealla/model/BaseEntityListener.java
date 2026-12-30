package com.heptanesia.gorealla.model;

import com.heptanesia.gorealla.util.RequestContext;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

public class BaseEntityListener {
    
    @PrePersist
    public void prePersist(BaseEntity entity) {
        // Set device ID and IP address from request context
        entity.setDeviceId(RequestContext.getDeviceId());
        entity.setIpAddress(RequestContext.getClientIpAddress());
    }
    
    @PreUpdate
    public void preUpdate(BaseEntity entity) {
        // Update device ID and IP address on updates
        entity.setDeviceId(RequestContext.getDeviceId());
        entity.setIpAddress(RequestContext.getClientIpAddress());
    }
}