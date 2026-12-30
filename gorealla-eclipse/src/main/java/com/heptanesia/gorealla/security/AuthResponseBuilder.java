package com.heptanesia.gorealla.security;

import com.heptanesia.gorealla.dto.LoginResponse;
import com.heptanesia.gorealla.dto.UserDTO;
import com.heptanesia.gorealla.dto.common.AuthenticatedUser;
import com.heptanesia.gorealla.dto.stakeholder.StakeholderDTO;
import com.heptanesia.gorealla.model.Stakeholders;
import com.heptanesia.gorealla.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AuthResponseBuilder {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * Build login response for User entity
     */
    public LoginResponse buildLoginResponse(User user, String refreshToken, String deviceId) {
        // Generate tokens
        String accessToken = jwtUtil.generateToken(
            user.getMobile() != null ? user.getMobile() : user.getEmail(), 
            user.getRecCode(), 
            user.getUserRole()
        );
        
        if (refreshToken == null) {
            refreshToken = jwtUtil.generateRefreshToken(
                user.getMobile() != null ? user.getMobile() : user.getEmail(), 
                user.getRecCode()
            );
        }
        
        // Convert to DTO
        UserDTO userDTO = convertToUserDTO(user);
        
        return new LoginResponse(accessToken, refreshToken, jwtUtil.getExpirationInSeconds(), userDTO);
    }
    
    /**
     * Build login response for Stakeholder entity
     */
    public LoginResponse buildStakeholderLoginResponse(Stakeholders stakeholder, String refreshToken, String deviceId) {
        // Generate tokens
        String accessToken = jwtUtil.generateToken(
            stakeholder.getPhone() != null ? stakeholder.getPhone() : stakeholder.getEmail(), 
            stakeholder.getRecCode(), 
            stakeholder.getStakeholderRole()
        );
        
        if (refreshToken == null) {
            refreshToken = jwtUtil.generateRefreshToken(
                stakeholder.getPhone() != null ? stakeholder.getPhone() : stakeholder.getEmail(), 
                stakeholder.getRecCode()
            );
        }
        
        // Convert to DTO
        StakeholderDTO stakeholderDTO = convertToStakeholderDTO(stakeholder);
        
        return new LoginResponse(accessToken, refreshToken, jwtUtil.getExpirationInSeconds(), stakeholderDTO);
    }
    
    /**
     * Unified method to build login response for any authenticated user
     */
    public LoginResponse buildUnifiedLoginResponse(AuthenticatedUser user, String refreshToken, String deviceId) {
        // Generate tokens
        String identifier = user.getMobile() != null ? user.getMobile() : user.getEmail();
        String accessToken = jwtUtil.generateToken(identifier, user.getId(), user.getRole());
        
        if (refreshToken == null) {
            refreshToken = jwtUtil.generateRefreshToken(identifier, user.getId());
        }
        
        return new LoginResponse(accessToken, refreshToken, jwtUtil.getExpirationInSeconds(), user);
    }
    
    /**
     * Convert User entity to UserDTO
     */
    public UserDTO convertToUserDTO(User user) {
        return UserDTO.builder()
                .recCode(user.getRecCode())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .shortName(user.getShortName())
                .fullName(user.getFullName())
                .userRole(user.getUserRole())
                .profilePicture(user.getProfilePicture())
                .isEmailVerified(user.getIsEmailVerified())
                .isMobileVerified(user.getIsMobileVerified())
                .userStatus(user.getUserStatus())
                .timezone(user.getTimezone())
                .language(user.getLanguage())
                .userPreferences(user.getUserPreferences())
                .lastLoginDate(user.getLastLoginDate())
                .activeFlag(user.getActiveFlag())
                .build();
    }
    
    /**
     * Convert Stakeholder entity to StakeholderDTO
     */
    public StakeholderDTO convertToStakeholderDTO(Stakeholders stakeholder) {
        StakeholderDTO dto = new StakeholderDTO();
        dto.setRecCode(stakeholder.getRecCode());
        dto.setStakeholderType(stakeholder.getStakeholderType());
        dto.setCompanyName(stakeholder.getCompanyName());
        dto.setContactPersonName(stakeholder.getContactPersonName());
        dto.setEmail(stakeholder.getEmail());
        dto.setPhone(stakeholder.getPhone());
        dto.setAddress(stakeholder.getAddress());
        dto.setSpecialization(stakeholder.getSpecialization());
        dto.setLicenseNumber(stakeholder.getLicenseNumber());
        dto.setRating(stakeholder.getRating());
        dto.setIsPreferred(stakeholder.getIsPreferred());
        dto.setPaymentTerms(stakeholder.getPaymentTerms());
        dto.setActiveFlag(stakeholder.getActiveFlag());
        dto.setInsertDate(stakeholder.getInsertDate());
        dto.setUpdateDate(stakeholder.getUpdateDate());
        
        // Set authentication-specific fields that should be in StakeholderDTO
        dto.setStakeholderRole(stakeholder.getStakeholderRole());
        dto.setUserStatus(stakeholder.getUserStatus());
        dto.setIsEmailVerified(stakeholder.getIsEmailVerified());
        dto.setIsMobileVerified(stakeholder.getIsMobileVerified());
        dto.setLastLoginDate(stakeholder.getLastLoginDate());
        
        return dto;
    }
}