package com.childmind.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Replaces the specialist's entire weekly availability template.
 * An empty {@code slots} list clears all windows (no bookable hours until set again).
 */
public class ReplaceAvailabilityRequest {

    @NotNull(message = "Slots are required")
    @Valid
    private List<AvailabilitySlotRequest> slots;

    public List<AvailabilitySlotRequest> getSlots() { return slots; }
    public void setSlots(List<AvailabilitySlotRequest> slots) { this.slots = slots; }
}
