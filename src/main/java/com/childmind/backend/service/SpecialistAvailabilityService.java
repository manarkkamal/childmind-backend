package com.childmind.backend.service;

import com.childmind.backend.dto.request.AvailabilitySlotRequest;
import com.childmind.backend.dto.request.ReplaceAvailabilityRequest;
import com.childmind.backend.dto.response.AvailabilitySlotResponse;
import com.childmind.backend.entity.Specialist;
import com.childmind.backend.entity.SpecialistAvailability;
import com.childmind.backend.exception.ApiException;
import com.childmind.backend.repository.SpecialistAvailabilityRepository;
import com.childmind.backend.repository.SpecialistRepository;
import com.childmind.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SpecialistAvailabilityService {

    private final SpecialistAvailabilityRepository availabilityRepository;
    private final SpecialistRepository specialistRepository;
    private final UserRepository userRepository;

    public SpecialistAvailabilityService(SpecialistAvailabilityRepository availabilityRepository,
                                         SpecialistRepository specialistRepository,
                                         UserRepository userRepository) {
        this.availabilityRepository = availabilityRepository;
        this.specialistRepository = specialistRepository;
        this.userRepository = userRepository;
    }

    public List<AvailabilitySlotResponse> getBySpecialistId(UUID specialistId) {
        specialistRepository.findById(specialistId)
                .orElseThrow(() -> new ApiException("Specialist not found", HttpStatus.NOT_FOUND));
        return availabilityRepository.findBySpecialistIdOrderByDayOfWeekAscStartTimeAsc(specialistId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<AvailabilitySlotResponse> replaceForSpecialistUser(UUID userId, ReplaceAvailabilityRequest request) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        Specialist specialist = specialistRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException("Specialist profile not found", HttpStatus.NOT_FOUND));

        List<AvailabilitySlotRequest> slots = request.getSlots();
        validateSlots(slots);

        availabilityRepository.deleteBySpecialistId(specialist.getId());

        List<SpecialistAvailability> saved = new ArrayList<>();
        for (AvailabilitySlotRequest slot : slots) {
            SpecialistAvailability row = new SpecialistAvailability();
            row.setSpecialist(specialist);
            row.setDayOfWeek(slot.getDayOfWeek());
            row.setStartTime(slot.getStartTime());
            row.setEndTime(slot.getEndTime());
            saved.add(availabilityRepository.save(row));
        }

        return saved.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * {@code scheduledAtWallTime} is interpreted in {@code specialistZone} (same as specialist availability rules).
     */
    public boolean isScheduledWithinAvailability(UUID specialistId, LocalDateTime scheduledAtWallTime,
                                                 ZoneId specialistZone) {
        List<SpecialistAvailability> rows =
                availabilityRepository.findBySpecialistIdOrderByDayOfWeekAscStartTimeAsc(specialistId);
        if (rows.isEmpty()) {
            return false;
        }
        ZonedDateTime zdt = scheduledAtWallTime.atZone(specialistZone);
        DayOfWeek dow = zdt.getDayOfWeek();
        LocalTime t = zdt.toLocalTime();
        return rows.stream()
                .filter(r -> r.getDayOfWeek() == dow)
                .anyMatch(r -> !t.isBefore(r.getStartTime()) && t.isBefore(r.getEndTime()));
    }

    private void validateSlots(List<AvailabilitySlotRequest> slots) {
        for (AvailabilitySlotRequest s : slots) {
            if (!s.getEndTime().isAfter(s.getStartTime())) {
                throw new ApiException(
                        "End time must be after start time for " + s.getDayOfWeek(),
                        HttpStatus.BAD_REQUEST);
            }
        }

        var byDay = slots.stream().collect(Collectors.groupingBy(AvailabilitySlotRequest::getDayOfWeek));
        for (var entry : byDay.entrySet()) {
            List<AvailabilitySlotRequest> daySlots = new ArrayList<>(entry.getValue());
            daySlots.sort(Comparator.comparing(AvailabilitySlotRequest::getStartTime));
            for (int i = 1; i < daySlots.size(); i++) {
                if (daySlots.get(i).getStartTime().isBefore(daySlots.get(i - 1).getEndTime())) {
                    throw new ApiException(
                            "Overlapping availability on " + entry.getKey(),
                            HttpStatus.BAD_REQUEST);
                }
            }
        }
    }

    private AvailabilitySlotResponse mapToResponse(SpecialistAvailability row) {
        AvailabilitySlotResponse r = new AvailabilitySlotResponse();
        r.setId(row.getId());
        r.setDayOfWeek(row.getDayOfWeek());
        r.setStartTime(row.getStartTime());
        r.setEndTime(row.getEndTime());
        return r;
    }
}
