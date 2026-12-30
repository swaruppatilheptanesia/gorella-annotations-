package com.heptanesia.gorealla.security;

import com.heptanesia.gorealla.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

public class CustomUserDetails implements UserDetails {
    
    private static final long serialVersionUID = 1L;
	private final String id;
    private final String username; // This will be mobile number
    private final String password;
    private final String email;
    private final String role;
    private final boolean accountNonExpired;
    private final boolean accountNonLocked;
    private final boolean credentialsNonExpired;
    private final boolean enabled;
    
    public CustomUserDetails(User user) {
        this.id = user.getRecCode();
        this.username = user.getMobile();
        this.password = user.getPassword();
        this.email = user.getEmail();
        this.role = user.getUserRole();
        this.accountNonExpired = true;
        this.accountNonLocked = !user.getIsAccountLocked();
        this.credentialsNonExpired = true;
        this.enabled = user.isAccountActive();
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role));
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
        return accountNonExpired;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return credentialsNonExpired;
    }
    
    @Override
    public boolean isEnabled() {
        return enabled;
    }
    
    // Additional getters
    public String getId() {
        return id;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getRole() {
        return role;
    }
}