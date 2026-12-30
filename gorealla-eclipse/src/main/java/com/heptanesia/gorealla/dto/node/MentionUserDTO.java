package com.heptanesia.gorealla.dto.node;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MentionUserDTO {
    
    @NotBlank(message = "RecCode is required")
    private String recCode;
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @Pattern(regexp = "User|Stakeholder", message = "User role must be either 'User' or 'Stakeholder'")
    private String userRole;
    
    // Constructors
    public MentionUserDTO() {}
    
    public MentionUserDTO(String recCode, String name, String userRole) {
        this.recCode = recCode;
        this.name = name;
        this.userRole = userRole;
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getUserRole() {
        return userRole;
    }
    
    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }
    
    @Override
    public String toString() {
        return "MentionUserDTO{" +
                "recCode='" + recCode + '\'' +
                ", name='" + name + '\'' +
                ", userRole='" + userRole + '\'' +
                '}';
    }
}