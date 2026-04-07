package com.childmind.backend.dto.request;

import com.childmind.backend.enums.GenderType;
import com.childmind.backend.enums.UserRole;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class RegisterRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).+$",
            message = "Password must contain uppercase, lowercase and number")
    private String password;

    private String phoneNumber;
    private String country;
    private GenderType gender;
    private LocalDate dateOfBirth;

    @NotNull(message = "Role is required")
    private UserRole role;

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getCountry() { return country; }
    public GenderType getGender() { return gender; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public UserRole getRole() { return role; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setCountry(String country) { this.country = country; }
    public void setGender(GenderType gender) { this.gender = gender; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public void setRole(UserRole role) { this.role = role; }
}