package com.childmind.backend.dto.response;

import java.time.Instant;

/**
 * One bookable window for the UI. Times are absolute ({@link Instant}); interpret with {@link #getZoneId()}.
 */
public class SlotResponse {

    private Instant start;
    private Instant end;
    private String zoneId;

    public Instant getStart() { return start; }
    public Instant getEnd() { return end; }
    public String getZoneId() { return zoneId; }

    public void setStart(Instant start) { this.start = start; }
    public void setEnd(Instant end) { this.end = end; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }
}
