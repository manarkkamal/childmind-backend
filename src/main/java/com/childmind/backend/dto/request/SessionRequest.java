package com.childmind.backend.dto.request;

import com.childmind.backend.enums.SessionType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public class SessionRequest {

    @NotNull(message = "Specialist is required")
    private UUID specialistId;

    @NotNull(message = "Session date is required")
    private LocalDateTime scheduledAt;

    @NotNull(message = "Session type is required")
    private SessionType sessionType;

    public UUID getSpecialistId() { return specialistId; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public SessionType getSessionType() { return sessionType; }

    public void setSpecialistId(UUID specialistId) { this.specialistId = specialistId; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public void setSessionType(SessionType sessionType) { this.sessionType = sessionType; }
}