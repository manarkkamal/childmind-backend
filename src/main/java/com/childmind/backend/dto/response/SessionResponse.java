package com.childmind.backend.dto.response;

import com.childmind.backend.enums.SessionStatus;
import com.childmind.backend.enums.SessionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class SessionResponse {

    private UUID id;
    private UUID parentId;
    private String parentName;
    private UUID specialistId;
    private String specialistName;
    private LocalDateTime scheduledAt;
    private SessionStatus status;
    private SessionType sessionType;
    private BigDecimal sessionPrice;
    private String meetingUrl;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    /** IANA id: {@code scheduledAt} is wall time in this zone. */
    private String specialistZoneId;

    public UUID getId() { return id; }
    public UUID getParentId() { return parentId; }
    public String getParentName() { return parentName; }
    public UUID getSpecialistId() { return specialistId; }
    public String getSpecialistName() { return specialistName; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public SessionStatus getStatus() { return status; }
    public SessionType getSessionType() { return sessionType; }
    public BigDecimal getSessionPrice() { return sessionPrice; }
    public String getMeetingUrl() { return meetingUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public String getSpecialistZoneId() { return specialistZoneId; }

    public void setId(UUID id) { this.id = id; }
    public void setParentId(UUID parentId) { this.parentId = parentId; }
    public void setParentName(String parentName) { this.parentName = parentName; }
    public void setSpecialistId(UUID specialistId) { this.specialistId = specialistId; }
    public void setSpecialistName(String specialistName) { this.specialistName = specialistName; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public void setStatus(SessionStatus status) { this.status = status; }
    public void setSessionType(SessionType sessionType) { this.sessionType = sessionType; }
    public void setSessionPrice(BigDecimal sessionPrice) { this.sessionPrice = sessionPrice; }
    public void setMeetingUrl(String meetingUrl) { this.meetingUrl = meetingUrl; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public void setSpecialistZoneId(String specialistZoneId) { this.specialistZoneId = specialistZoneId; }
}