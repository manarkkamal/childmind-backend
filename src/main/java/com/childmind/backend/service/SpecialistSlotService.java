package com.childmind.backend.service;

import com.childmind.backend.dto.response.SlotResponse;
import com.childmind.backend.entity.Session;
import com.childmind.backend.entity.Specialist;
import com.childmind.backend.entity.SpecialistAvailability;
import com.childmind.backend.enums.SessionStatus;
import com.childmind.backend.exception.ApiException;
import com.childmind.backend.repository.SessionRepository;
import com.childmind.backend.repository.SpecialistAvailabilityRepository;
import com.childmind.backend.repository.SpecialistRepository;
import com.childmind.backend.time.ZoneIds;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

@Service
public class SpecialistSlotService {

    private final SpecialistRepository specialistRepository;
    private final SpecialistAvailabilityRepository availabilityRepository;
    private final SessionRepository sessionRepository;
    private final int sessionDurationMinutes;
    private final int slotStepMinutes;
    private final int maxSlotRangeDays;

    public SpecialistSlotService(SpecialistRepository specialistRepository,
                                 SpecialistAvailabilityRepository availabilityRepository,
                                 SessionRepository sessionRepository,
                                 @Value("${session.duration-minutes:60}") int sessionDurationMinutes,
                                 @Value("${session.slot.step-minutes:30}") int slotStepMinutes,
                                 @Value("${session.slot.max-range-days:60}") int maxSlotRangeDays) {
        this.specialistRepository = specialistRepository;
        this.availabilityRepository = availabilityRepository;
        this.sessionRepository = sessionRepository;
        this.sessionDurationMinutes = sessionDurationMinutes;
        this.slotStepMinutes = slotStepMinutes;
        this.maxSlotRangeDays = maxSlotRangeDays;
    }

    public List<SlotResponse> listSlots(UUID specialistId, LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ApiException("from and to dates are required", HttpStatus.BAD_REQUEST);
        }
        if (to.isBefore(from)) {
            throw new ApiException("'to' must be on or after 'from'", HttpStatus.BAD_REQUEST);
        }
        if (ChronoUnit.DAYS.between(from, to) > maxSlotRangeDays) {
            throw new ApiException("Date range too large (max " + maxSlotRangeDays + " days)", HttpStatus.BAD_REQUEST);
        }

        Specialist specialist = specialistRepository.findById(specialistId)
                .orElseThrow(() -> new ApiException("Specialist not found", HttpStatus.NOT_FOUND));

        ZoneId zone = ZoneIds.ofSpecialist(specialist);
        List<SpecialistAvailability> rules =
                availabilityRepository.findBySpecialistIdOrderByDayOfWeekAscStartTimeAsc(specialistId);
        if (rules.isEmpty()) {
            return List.of();
        }

        List<Session> blocking = sessionRepository.findBySpecialistIdAndStatusIn(
                specialistId,
                EnumSet.of(SessionStatus.CONFIRMED, SessionStatus.AWAITING_PAYMENT));

        Instant now = Instant.now();
        List<SlotResponse> out = new ArrayList<>();

        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            for (SpecialistAvailability rule : rules) {
                if (rule.getDayOfWeek() != d.getDayOfWeek()) {
                    continue;
                }
                for (LocalTime t = rule.getStartTime(); ; t = t.plusMinutes(slotStepMinutes)) {
                    LocalTime slotEndTime = t.plusMinutes(sessionDurationMinutes);
                    if (slotEndTime.isAfter(rule.getEndTime())) {
                        break;
                    }
                    ZonedDateTime zStart;
                    try {
                        zStart = ZonedDateTime.of(d, t, zone);
                    } catch (Exception e) {
                        break;
                    }
                    Instant startI = zStart.toInstant();
                    Instant endI = startI.plusSeconds(sessionDurationMinutes * 60L);
                    if (!startI.isBefore(now)) {
                        if (!blocksSlot(blocking, startI, endI, zone)) {
                            SlotResponse slot = new SlotResponse();
                            slot.setStart(startI);
                            slot.setEnd(endI);
                            slot.setZoneId(zone.getId());
                            out.add(slot);
                        }
                    }
                }
            }
        }

        return out;
    }

    private boolean blocksSlot(List<Session> blocking, Instant startI, Instant endI,
                               ZoneId specialistZone) {
        LocalDateTime now = LocalDateTime.now();
        for (Session s : blocking) {
            if (s.getStatus() == SessionStatus.AWAITING_PAYMENT && now.isAfter(s.getExpiresAt())) {
                continue;
            }
            Instant sStart = s.getScheduledAt().atZone(specialistZone).toInstant();
            Instant sEnd = sStart.plusSeconds(sessionDurationMinutes * 60L);
            if (sStart.isBefore(endI) && sEnd.isAfter(startI)) {
                return true;
            }
        }
        return false;
    }
}
