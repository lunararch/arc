package be.kdg.ip3.arc.overlay.api.dto;

import be.kdg.ip3.arc.overlay.domain.clock.OverlayClock;

public record OverlayClockDTO(
        String formattedTime24Hour,
        String formattedTime12Hour,
        String formattedDate,
        String timezone
) {
    public static OverlayClockDTO from(OverlayClock clock) {
        return new OverlayClockDTO(
                clock.getFormattedTime24Hour(),
                clock.getFormattedTime12Hour(),
                clock.getFormattedDate(),
                clock.getTimezone().getId()
        );
    }
}
