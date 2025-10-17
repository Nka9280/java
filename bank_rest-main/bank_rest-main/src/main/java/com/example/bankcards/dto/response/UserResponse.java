package com.example.bankcards.dto.response;

import com.example.bankcards.entity.UserRole;

public class UserResponse {
    
    private Long id;
    private String username;
    private UserRole role;
    private boolean enabled;
    
    // Constructors
    public UserResponse() {}
    
    public UserResponse(Long id, String username, UserRole role, boolean enabled) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.enabled = enabled;
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
