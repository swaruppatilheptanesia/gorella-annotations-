package com.heptanesia.gorealla.security;

import com.heptanesia.gorealla.model.User;
import com.heptanesia.gorealla.model.Stakeholders;
import com.heptanesia.gorealla.model.sales.ExternalPeople;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class CustomUserPrincipal implements UserDetails {
    
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String email;
    private String mobile;
    private String username;
    private String password;
    private String displayName;
    private String fullName;
    private String role;
    private String userType; // "USER" or "STAKEHOLDER"
    private String status;
    private Boolean isEmailVerified;
    private Boolean isMobileVerified;
    private Collection<? extends GrantedAuthority> authorities;
    private Boolean isAccountLocked;
    private Boolean isEnabled;
    
    // Additional stakeholder fields
    private String companyName;
    private String stakeholderType;
    
    private CustomUserPrincipal() {}
    
    // Factory method for User
    public static CustomUserPrincipal createFromUser(User user) {
        CustomUserPrincipal principal = new CustomUserPrincipal();
        
        principal.id = user.getRecCode();
        principal.email = user.getEmail();
        principal.mobile = user.getMobile();
        principal.username = user.getMobile() != null ? user.getMobile() : user.getEmail();
        principal.password = user.getPassword();
        principal.displayName = user.getShortName();
        principal.fullName = user.getFullName();
        principal.role = user.getUserRole();
        principal.userType = "User"; // HITS 2025.11.04 from UPPERCASE
        principal.status = user.getUserStatus();
        principal.isEmailVerified = user.getIsEmailVerified();
        principal.isMobileVerified = user.getIsMobileVerified();
        principal.isAccountLocked = user.getIsAccountLocked();
        principal.isEnabled = user.isAccountActive();
        
        // Create authorities from user role
        List<GrantedAuthority> authorities = Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_" + user.getUserRole())
        );
        principal.authorities = authorities;
        
        return principal;
    }
    
    // Factory method for Stakeholder
    public static CustomUserPrincipal createFromStakeholder(Stakeholders stakeholder) {
        CustomUserPrincipal principal = new CustomUserPrincipal();
        
        principal.id = stakeholder.getRecCode();
        principal.email = stakeholder.getEmail();
        principal.mobile = stakeholder.getPhone();
        principal.username = stakeholder.getPhone() != null ? stakeholder.getPhone() : stakeholder.getEmail();
        principal.password = stakeholder.getPassword();
        principal.displayName = stakeholder.getContactPersonName();
        principal.fullName = stakeholder.getCompanyName();
        principal.role = stakeholder.getStakeholderRole();
        principal.userType = "Stakeholder"; // HITS 2025.11.04 from UPPERCASE
        principal.status = stakeholder.getUserStatus();
        principal.isEmailVerified = stakeholder.getIsEmailVerified();
        principal.isMobileVerified = stakeholder.getIsMobileVerified();
        principal.isAccountLocked = stakeholder.getIsAccountLocked();
        principal.isEnabled = stakeholder.isAccountActive();
        
        // Stakeholder specific fields
        principal.companyName = stakeholder.getCompanyName();
        principal.stakeholderType = stakeholder.getStakeholderType();
        
        // Create authorities from stakeholder role with STAKEHOLDER_ prefix
        List<GrantedAuthority> authorities = Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_STAKEHOLDER_" + stakeholder.getStakeholderRole().toUpperCase())
        );
        principal.authorities = authorities;
        
        return principal;
    }
    
    public static CustomUserPrincipal createFromExternalPerson(ExternalPeople externalPerson) {
        CustomUserPrincipal principal = new CustomUserPrincipal();
        
        principal.id = externalPerson.getRecCode();
        principal.email = externalPerson.getEmail();
        principal.mobile = externalPerson.getMobile();
        principal.username = externalPerson.getMobile() != null ? 
            externalPerson.getMobile() : externalPerson.getEmail();
        principal.password = externalPerson.getPassword();
        principal.displayName = externalPerson.getShortName() != null ? 
            externalPerson.getShortName() : externalPerson.getFullName();
        principal.fullName = externalPerson.getFullName();
        principal.role = "ExternalPerson";
        principal.userType = "ExternalPerson";
        principal.status = externalPerson.getPersonStatus();
        principal.isEmailVerified = externalPerson.getIsEmailVerified();
        principal.isMobileVerified = externalPerson.getIsMobileVerified();
        principal.isAccountLocked = externalPerson.getIsAccountLocked();
        principal.isEnabled = externalPerson.isAccountActive();
        
        // ExternalPerson specific fields
        principal.companyName = externalPerson.getCompanyName();
        
        List<GrantedAuthority> authorities = Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_ExternalPerson")
        );
        principal.authorities = authorities;
        
        return principal;
    }
    
    // Helper methods
    public boolean isUser() {
        return "USER".equals(userType);
    }
    
    public boolean isStakeholder() {
        return "STAKEHOLDER".equals(userType);
    }
    
    public boolean isExternalPerson() {
        return "ExternalPerson".equals(userType);
    }
    
    public String getDisplayName() {
        if (isStakeholder() && companyName != null) {
            return companyName;
        }
        return displayName != null ? displayName : fullName;
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }
    
    @Override
    public String getPassword() {
        return password;
    }
    
    @Override
    public String getUsername() {
        return username;
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return !isAccountLocked;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return isEnabled;
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getMobile() {
        return mobile;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public String getRole() {
        return role;
    }
    
    public String getUserType() {
        return userType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public Boolean getIsEmailVerified() {
        return isEmailVerified;
    }
    
    public Boolean getIsMobileVerified() {
        return isMobileVerified;
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public String getStakeholderType() {
        return stakeholderType;
    }
}