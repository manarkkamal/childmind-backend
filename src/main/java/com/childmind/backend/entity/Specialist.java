package com.childmind.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "specialists")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Specialist {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String specialization;

    private Integer yearsOfExperience;
    private BigDecimal sessionPrice;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    /**
     * IANA ID (e.g. Africa/Cairo). Availability windows and session times are wall-clock in this zone.
     */
    @Column(nullable = false)
    @Builder.Default
    private String zoneId = "UTC";

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (zoneId == null || zoneId.isBlank()) {
            zoneId = "UTC";
        }
    }

    public UUID getId() { return id; }
    public User getUser() { return user; }
    public String getSpecialization() { return specialization; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public BigDecimal getSessionPrice() { return sessionPrice; }
    public String getBio() { return bio; }
    public Boolean getIsVerified() { return isVerified; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getZoneId() { return zoneId; }

    public void setId(UUID id) { this.id = id; }
    public void setUser(User user) { this.user = user; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public void setSessionPrice(BigDecimal sessionPrice) { this.sessionPrice = sessionPrice; }
    public void setBio(String bio) { this.bio = bio; }
    public void setIsVerified(Boolean isVerified) { this.isVerified = isVerified; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }
}