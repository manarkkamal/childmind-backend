package com.childmind.backend.dto.response;

import com.childmind.backend.enums.UserRole;
import java.util.UUID;

public class AuthResponse {
    private String token;
    private UUID userId;
    private String fullName;
    private String email;
    private UserRole role;

    public String getToken() { return token; }
    public UUID getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public UserRole getRole() { return role; }

    public void setToken(String token) { this.token = token; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(UserRole role) { this.role = role; }
}