package com.childmind.backend.controller;

import com.childmind.backend.dto.request.ReplaceAvailabilityRequest;
import com.childmind.backend.dto.request.SpecialistProfileRequest;
import com.childmind.backend.dto.response.AvailabilitySlotResponse;
import com.childmind.backend.dto.response.SlotResponse;
import com.childmind.backend.dto.response.SpecialistResponse;
import com.childmind.backend.security.CurrentUserService;
import com.childmind.backend.service.SpecialistAvailabilityService;
import com.childmind.backend.service.SpecialistService;
import com.childmind.backend.service.SpecialistSlotService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/specialists")
public class SpecialistController {

    private final SpecialistService specialistService;
    private final SpecialistAvailabilityService specialistAvailabilityService;
    private final SpecialistSlotService specialistSlotService;
    private final CurrentUserService currentUserService;

    public SpecialistController(SpecialistService specialistService,
                                SpecialistAvailabilityService specialistAvailabilityService,
                                SpecialistSlotService specialistSlotService,
                                CurrentUserService currentUserService) {
        this.specialistService = specialistService;
        this.specialistAvailabilityService = specialistAvailabilityService;
        this.specialistSlotService = specialistSlotService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/complete-profile/{userId}")
    public ResponseEntity<SpecialistResponse> completeProfile(
            @PathVariable UUID userId,
            @Valid @RequestBody SpecialistProfileRequest request) {
        currentUserService.requireCurrentUserId(userId);
        return ResponseEntity.ok(specialistService.completeProfile(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<SpecialistResponse>> getAllVerified() {
        return ResponseEntity.ok(specialistService.getAllVerified());
    }

    @GetMapping("/{specialistId}")
    public ResponseEntity<SpecialistResponse> getById(@PathVariable UUID specialistId) {
        return ResponseEntity.ok(specialistService.getById(specialistId));
    }

    @GetMapping("/{specialistId}/availability")
    public ResponseEntity<List<AvailabilitySlotResponse>> getAvailability(
            @PathVariable UUID specialistId) {
        return ResponseEntity.ok(specialistAvailabilityService.getBySpecialistId(specialistId));
    }

    /**
     * Bookable instants for the UI (excludes past times and sessions already blocking the slot).
     * {@code from} / {@code to} are calendar dates in the specialist's timezone context.
     */
    @GetMapping("/{specialistId}/slots")
    public ResponseEntity<List<SlotResponse>> listSlots(
            @PathVariable UUID specialistId,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to) {
        return ResponseEntity.ok(specialistSlotService.listSlots(specialistId, from, to));
    }

    @PutMapping("/availability/{userId}")
    public ResponseEntity<List<AvailabilitySlotResponse>> replaceAvailability(
            @PathVariable UUID userId,
            @Valid @RequestBody ReplaceAvailabilityRequest request) {
        currentUserService.requireCurrentUserId(userId);
        return ResponseEntity.ok(specialistAvailabilityService.replaceForSpecialistUser(userId, request));
    }
}