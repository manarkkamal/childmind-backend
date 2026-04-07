package com.childmind.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SpecialistProfileRequest {

    @NotBlank(message = "Specialization is required")
    private String specialization;

    @NotNull(message = "Session price is required")
    @Positive(message = "Session price must be positive")
    private java.math.BigDecimal sessionPrice;

    private Integer yearsOfExperience;
    private String bio;

    /** IANA timezone for availability and sessions (e.g. Africa/Cairo). Defaults to UTC if omitted. */
    private String zoneId;

    public String getSpecialization() { return specialization; }
    public java.math.BigDecimal getSessionPrice() { return sessionPrice; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public String getBio() { return bio; }
    public String getZoneId() { return zoneId; }

    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setSessionPrice(java.math.BigDecimal sessionPrice) { this.sessionPrice = sessionPrice; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public void setBio(String bio) { this.bio = bio; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }
}