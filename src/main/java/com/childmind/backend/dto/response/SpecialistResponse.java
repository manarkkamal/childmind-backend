package com.childmind.backend.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public class SpecialistResponse {

    private UUID id;
    private UUID userId;
    private String fullName;
    private String email;
    private String specialization;
    private Integer yearsOfExperience;
    private BigDecimal sessionPrice;
    private String bio;
    private boolean isVerified;
    private String zoneId;

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getSpecialization() { return specialization; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public BigDecimal getSessionPrice() { return sessionPrice; }
    public String getBio() { return bio; }
    public boolean getIsVerified() { return isVerified; }
    public String getZoneId() { return zoneId; }

    public void setId(UUID id) { this.id = id; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public void setSessionPrice(BigDecimal sessionPrice) { this.sessionPrice = sessionPrice; }
    public void setBio(String bio) { this.bio = bio; }
    public void setIsVerified(boolean isVerified) { this.isVerified = isVerified; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }
}