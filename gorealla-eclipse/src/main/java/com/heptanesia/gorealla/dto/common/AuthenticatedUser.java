package com.heptanesia.gorealla.dto.common;

public interface AuthenticatedUser {
    String getId();
    String getEmail(); 
    String getMobile();
    String getName();
    String getFullName();
    String getRole();
    String getUserType(); // "USER" or "STAKEHOLDER" or EXTERNALPERSON
    String getStatus();
    Boolean getActiveFlag();
}