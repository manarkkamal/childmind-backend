package com.childmind.backend.time;

import com.childmind.backend.entity.Specialist;
import com.childmind.backend.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.time.ZoneId;

public final class ZoneIds {

    private ZoneIds() {}

    public static ZoneId ofSpecialist(Specialist specialist) {
        String id = specialist.getZoneId();
        if (id == null || id.isBlank()) {
            return ZoneId.of("UTC");
        }
        try {
            return ZoneId.of(id.trim());
        } catch (RuntimeException e) {
            throw new ApiException("Invalid specialist timezone: " + id, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
