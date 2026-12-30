package com.heptanesia.gorealla.dto.node;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Min;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MentionDTO {
    
    private String id; // Frontend mention chip ID
    
    @NotBlank(message = "RecCode is required")
    private String recCode; // User/Stakeholder recCode
    
    @NotBlank(message = "Name is required")
    private String name; // Display name
    
    @Pattern(regexp = "User|Stakeholder", message = "User role must be either 'User' or 'Stakeholder'")
    private String userRole; // "User" or "Stakeholder"
    
    @Min(value = 0, message = "Mention position must be non-negative")
    private Integer mentionPosition; // Character position in HTML content
    
    // Constructors
    public MentionDTO() {}
    
    public MentionDTO(String id, String recCode, String name, String userRole, Integer mentionPosition) {
        this.id = id;
        this.recCode = recCode;
        this.name = name;
        this.userRole = userRole;
        this.mentionPosition = mentionPosition;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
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
    
    public Integer getMentionPosition() {
        return mentionPosition;
    }
    
    public void setMentionPosition(Integer mentionPosition) {
        this.mentionPosition = mentionPosition;
    }
    
    @Override
    public String toString() {
        return "MentionDTO{" +
                "id='" + id + '\'' +
                ", recCode='" + recCode + '\'' +
                ", name='" + name + '\'' +
                ", userRole='" + userRole + '\'' +
                ", mentionPosition=" + mentionPosition +
                '}';
    }
}