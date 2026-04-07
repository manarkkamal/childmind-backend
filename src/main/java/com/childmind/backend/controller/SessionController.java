package com.childmind.backend.controller;

import com.childmind.backend.dto.request.SessionRequest;
import com.childmind.backend.dto.response.SessionResponse;
import com.childmind.backend.enums.SessionStatus;
import com.childmind.backend.security.CurrentUserService;
import com.childmind.backend.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;
    private final CurrentUserService currentUserService;

    public SessionController(SessionService sessionService, CurrentUserService currentUserService) {
        this.sessionService = sessionService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/book/{parentId}")
    public ResponseEntity<SessionResponse> bookSession(
            @PathVariable UUID parentId,
            @Valid @RequestBody SessionRequest request) {
        currentUserService.requireCurrentUserId(parentId);
        return ResponseEntity.ok(sessionService.bookSession(parentId, request));
    }

    @GetMapping("/parent/{parentId}")
    public ResponseEntity<List<SessionResponse>> getSessionsByParent(
            @PathVariable UUID parentId) {
        currentUserService.requireCurrentUserId(parentId);
        return ResponseEntity.ok(sessionService.getSessionsByParent(parentId));
    }

    @GetMapping("/specialist/{specialistId}")
    public ResponseEntity<List<SessionResponse>> getSessionsBySpecialist(
            @PathVariable UUID specialistId) {
        return ResponseEntity.ok(sessionService.getSessionsBySpecialist(specialistId));
    }

    @PutMapping("/{sessionId}/status")
    public ResponseEntity<SessionResponse> updateStatus(
            @PathVariable UUID sessionId,
            @RequestParam SessionStatus status) {
        return ResponseEntity.ok(sessionService.updateStatus(sessionId, status));
    }
}