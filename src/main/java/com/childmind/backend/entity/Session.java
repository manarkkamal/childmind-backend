package com.childmind.backend.entity;

import com.childmind.backend.enums.SessionStatus;
import com.childmind.backend.enums.SessionType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sessions")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "parent_id", nullable = false)
    private User parent;

    @ManyToOne
    @JoinColumn(name = "specialist_id", nullable = false)
    private Specialist specialist;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    private SessionStatus status;

    @Enumerated(EnumType.STRING)
    private SessionType sessionType;

    private BigDecimal sessionPrice;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private String meetingUrl;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime createdAt;

    /** Pay before this instant or the provisional row is deleted (AWAITING_PAYMENT only). */
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public User getParent() { return parent; }
    public Specialist getSpecialist() { return specialist; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public SessionStatus getStatus() { return status; }
    public SessionType getSessionType() { return sessionType; }
    public BigDecimal getSessionPrice() { return sessionPrice; }
    public String getNotes() { return notes; }
    public String getMeetingUrl() { return meetingUrl; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }

    public void setId(UUID id) { this.id = id; }
    public void setParent(User parent) { this.parent = parent; }
    public void setSpecialist(Specialist specialist) { this.specialist = specialist; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public void setStatus(SessionStatus status) { this.status = status; }
    public void setSessionType(SessionType sessionType) { this.sessionType = sessionType; }
    public void setSessionPrice(BigDecimal sessionPrice) { this.sessionPrice = sessionPrice; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setMeetingUrl(String meetingUrl) { this.meetingUrl = meetingUrl; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}