package com.example.bankcards.dto.request;

import com.example.bankcards.constants.ApplicationConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateUserRequest {
    
    @NotBlank(message = "Username is required")
    @Size(min = ApplicationConstants.MIN_USERNAME_LENGTH, 
          max = ApplicationConstants.MAX_USERNAME_LENGTH, 
          message = "Username must be between " + ApplicationConstants.MIN_USERNAME_LENGTH + 
                   " and " + ApplicationConstants.MAX_USERNAME_LENGTH + " characters")
    private String username;
    
    @NotBlank(message = "Password is required")
    @Size(min = ApplicationConstants.MIN_PASSWORD_LENGTH, 
          message = "Password must be at least " + ApplicationConstants.MIN_PASSWORD_LENGTH + " characters")
    private String password;
    
    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;
    
    // Constructors
    public CreateUserRequest() {}
    
    public CreateUserRequest(String username, String password, String confirmPassword) {
        this.username = username;
        this.password = password;
        this.confirmPassword = confirmPassword;
    }
    
    // Getters and setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    
    // Business logic
    public boolean isPasswordConfirmed() {
        return password != null && password.equals(confirmPassword);
    }
    
    public boolean isAdminUser() {
        return ApplicationConstants.ADMIN_USERNAME.equalsIgnoreCase(username);
    }
}
