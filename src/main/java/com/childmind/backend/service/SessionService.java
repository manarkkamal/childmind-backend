package com.childmind.backend.service;

import com.childmind.backend.dto.request.SessionRequest;
import com.childmind.backend.dto.response.SessionResponse;
import com.childmind.backend.entity.Session;
import com.childmind.backend.entity.Specialist;
import com.childmind.backend.entity.User;
import com.childmind.backend.enums.SessionStatus;
import com.childmind.backend.exception.ApiException;
import com.childmind.backend.repository.SessionRepository;
import com.childmind.backend.repository.SpecialistRepository;
import com.childmind.backend.repository.UserRepository;
import com.childmind.backend.time.ZoneIds;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final SpecialistRepository specialistRepository;
    private final SpecialistAvailabilityService specialistAvailabilityService;
    private final int paymentTimeoutMinutes;
    private final int sessionDurationMinutes;

    public SessionService(SessionRepository sessionRepository,
                          UserRepository userRepository,
                          SpecialistRepository specialistRepository,
                          SpecialistAvailabilityService specialistAvailabilityService,
                          @Value("${session.payment.timeout-minutes:10}") int paymentTimeoutMinutes,
                          @Value("${session.duration-minutes:60}") int sessionDurationMinutes) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.specialistRepository = specialistRepository;
        this.specialistAvailabilityService = specialistAvailabilityService;
        this.paymentTimeoutMinutes = paymentTimeoutMinutes;
        this.sessionDurationMinutes = sessionDurationMinutes;
    }

    public SessionResponse bookSession(UUID parentId, SessionRequest request) {
        User parent = userRepository.findById(parentId)
                .orElseThrow(() -> new ApiException("Parent not found", HttpStatus.NOT_FOUND));

        Specialist specialist = specialistRepository.findById(request.getSpecialistId())
                .orElseThrow(() -> new ApiException("Specialist not found", HttpStatus.NOT_FOUND));

        ZoneId zone = ZoneIds.ofSpecialist(specialist);

        if (!specialistAvailabilityService.isScheduledWithinAvailability(
                specialist.getId(), request.getScheduledAt(), zone)) {
            throw new ApiException(
                    "Selected time is not within this specialist's available hours",
                    HttpStatus.BAD_REQUEST);
        }

        if (hasBlockingOverlap(specialist.getId(), request.getScheduledAt(), zone, null)) {
            throw new ApiException(
                    "This time slot is no longer available for the selected specialist",
                    HttpStatus.CONFLICT);
        }

        Session session = new Session();
        session.setParent(parent);
        session.setSpecialist(specialist);
        session.setScheduledAt(request.getScheduledAt());
        session.setSessionType(request.getSessionType());
        session.setSessionPrice(specialist.getSessionPrice());
        session.setStatus(SessionStatus.AWAITING_PAYMENT);
        session.setExpiresAt(LocalDateTime.now().plusMinutes(paymentTimeoutMinutes));

        sessionRepository.save(session);

        return mapToResponse(session);
    }

    public List<SessionResponse> getSessionsByParent(UUID parentId) {
        return sessionRepository.findByParentId(parentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<SessionResponse> getSessionsBySpecialist(UUID specialistId) {
        return sessionRepository.findBySpecialistId(specialistId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public SessionResponse updateStatus(UUID sessionId, SessionStatus status) {
        if (status == SessionStatus.CONFIRMED) {
            throw new ApiException(
                    "Session can only be confirmed after successful payment",
                    HttpStatus.BAD_REQUEST);
        }

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException("Session not found", HttpStatus.NOT_FOUND));

        session.setStatus(status);
        sessionRepository.save(session);

        return mapToResponse(session);
    }

    /**
     * Half-open intervals [start, start + duration). Overlap if existingStart &lt; newEnd &amp;&amp; existingEnd &gt; newStart.
     * Blocks on CONFIRMED and AWAITING_PAYMENT (ignores overdue unpaid rows not yet deleted by the scheduler).
     */
    private boolean hasBlockingOverlap(UUID specialistId, LocalDateTime newStartWall, ZoneId specialistZone,
                                       UUID excludeSessionId) {
        Instant newStartI = newStartWall.atZone(specialistZone).toInstant();
        Instant newEndI = newStartWall.atZone(specialistZone).plusMinutes(sessionDurationMinutes).toInstant();
        LocalDateTime now = LocalDateTime.now();

        List<Session> others = sessionRepository.findBySpecialistIdAndStatusIn(
                specialistId,
                EnumSet.of(SessionStatus.CONFIRMED, SessionStatus.AWAITING_PAYMENT));

        for (Session s : others) {
            if (excludeSessionId != null && excludeSessionId.equals(s.getId())) {
                continue;
            }
            if (s.getStatus() == SessionStatus.AWAITING_PAYMENT && now.isAfter(s.getExpiresAt())) {
                continue;
            }
            Instant sStartI = s.getScheduledAt().atZone(specialistZone).toInstant();
            Instant sEndI = s.getScheduledAt().atZone(specialistZone).plusMinutes(sessionDurationMinutes).toInstant();
            if (sStartI.isBefore(newEndI) && sEndI.isAfter(newStartI)) {
                return true;
            }
        }
        return false;
    }

    private SessionResponse mapToResponse(Session session) {
        SessionResponse response = new SessionResponse();
        response.setId(session.getId());
        response.setParentId(session.getParent().getId());
        response.setParentName(session.getParent().getFullName());
        response.setSpecialistId(session.getSpecialist().getId());
        response.setSpecialistName(session.getSpecialist().getUser().getFullName());
        response.setScheduledAt(session.getScheduledAt());
        response.setStatus(session.getStatus());
        response.setSessionType(session.getSessionType());
        response.setSessionPrice(session.getSessionPrice());
        response.setMeetingUrl(session.getMeetingUrl());
        response.setCreatedAt(session.getCreatedAt());
        response.setExpiresAt(session.getExpiresAt());
        response.setSpecialistZoneId(session.getSpecialist().getZoneId());
        return response;
    }
}