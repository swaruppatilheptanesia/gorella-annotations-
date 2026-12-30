package com.heptanesia.gorealla.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.AuthenticatedUser;
import com.heptanesia.gorealla.dto.common.BaseDTO;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDTO extends BaseDTO implements AuthenticatedUser {
    
    private String recCode;
    private String email;
    private String mobile;
    private String password;
    private String shortName;
    private String fullName;
    private String userRole;
    private String profilePicture;
    private Boolean isEmailVerified;
    private Boolean isMobileVerified;
    private String userStatus;
    private String timezone;
    private String language;
    private String userPreferences;
    private LocalDateTime lastLoginDate;
    private Boolean activeFlag;
    
    // Constructors
    public UserDTO() {
    }
    
    @Override
    public String getId() {
        return this.getRecCode();
    }
    
    @Override
    public String getName() {
        return this.getShortName();
    }
    
    @Override
    public String getUserType() {
        return "USER";
    }
    
    @Override
    public String getRole() {
        return this.getUserRole();
    }
        
    @Override
    public String getStatus() {
        return this.getUserStatus();
    }
    
    // Builder pattern for easy construction
    public static UserDTOBuilder builder() {
        return new UserDTOBuilder();
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getMobile() {
        return mobile;
    }
    
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getShortName() {
        return shortName;
    }
    
    public void setShortName(String shortName) {
        this.shortName = shortName;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getUserRole() {
        return userRole;
    }
    
    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }
    
    public String getProfilePicture() {
        return profilePicture;
    }
    
    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
    
    public Boolean getIsEmailVerified() {
        return isEmailVerified;
    }
    
    public void setIsEmailVerified(Boolean isEmailVerified) {
        this.isEmailVerified = isEmailVerified;
    }
    
    public Boolean getIsMobileVerified() {
        return isMobileVerified;
    }
    
    public void setIsMobileVerified(Boolean isMobileVerified) {
        this.isMobileVerified = isMobileVerified;
    }
    
    public String getUserStatus() {
        return userStatus;
    }
    
    public void setUserStatus(String userStatus) {
        this.userStatus = userStatus;
    }
    
    public String getTimezone() {
        return timezone;
    }
    
    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
    }
    
    public String getUserPreferences() {
        return userPreferences;
    }
    
    public void setUserPreferences(String userPreferences) {
        this.userPreferences = userPreferences;
    }
    
    public LocalDateTime getLastLoginDate() {
        return lastLoginDate;
    }
    
    public void setLastLoginDate(LocalDateTime lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }
    
    public Boolean getActiveFlag() {
        return activeFlag;
    }
    
    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }
    
    // Builder class
    public static class UserDTOBuilder {
        private UserDTO userDTO;
        
        UserDTOBuilder() {
            userDTO = new UserDTO();
        }
        
        public UserDTOBuilder recCode(String recCode) {
            userDTO.recCode = recCode;
            return this;
        }
        
        public UserDTOBuilder email(String email) {
            userDTO.email = email;
            return this;
        }
        
        public UserDTOBuilder mobile(String mobile) {
            userDTO.mobile = mobile;
            return this;
        }
        
        public UserDTOBuilder password(String password) {
            userDTO.password = password;
            return this;
        }
        
        public UserDTOBuilder shortName(String shortName) {
            userDTO.shortName = shortName;
            return this;
        }
        
        public UserDTOBuilder fullName(String fullName) {
            userDTO.fullName = fullName;
            return this;
        }
        
        public UserDTOBuilder userRole(String userRole) {
            userDTO.userRole = userRole;
            return this;
        }
        
        public UserDTOBuilder profilePicture(String profilePicture) {
            userDTO.profilePicture = profilePicture;
            return this;
        }
        
        public UserDTOBuilder isEmailVerified(Boolean isEmailVerified) {
            userDTO.isEmailVerified = isEmailVerified;
            return this;
        }
        
        public UserDTOBuilder isMobileVerified(Boolean isMobileVerified) {
            userDTO.isMobileVerified = isMobileVerified;
            return this;
        }
        
        public UserDTOBuilder userStatus(String userStatus) {
            userDTO.userStatus = userStatus;
            return this;
        }
        
        public UserDTOBuilder timezone(String timezone) {
            userDTO.timezone = timezone;
            return this;
        }
        
        public UserDTOBuilder language(String language) {
            userDTO.language = language;
            return this;
        }
        
        public UserDTOBuilder userPreferences(String userPreferences) {
            userDTO.userPreferences = userPreferences;
            return this;
        }
        
        public UserDTOBuilder lastLoginDate(LocalDateTime lastLoginDate) {
            userDTO.lastLoginDate = lastLoginDate;
            return this;
        }
        
        public UserDTOBuilder activeFlag(Boolean activeFlag) {
            userDTO.activeFlag = activeFlag;
            return this;
        }
        
        public UserDTO build() {
            return userDTO;
        }
    }
}