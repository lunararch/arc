package be.kdg.ip3.arc.overlay.api.dto;

import be.kdg.ip3.arc.overlay.application.OverlayQueryService;

public record OverlayStateDTO(
        OverlaySessionDTO session,
        OverlayClockDTO clock,
        OverlayGameInfoDTO gameInfo
) {
    public static OverlayStateDTO from(OverlayQueryService.OverlayState state) {
        return new OverlayStateDTO(
                OverlaySessionDTO.from(state.session()),
                OverlayClockDTO.from(state.clock()),
                OverlayGameInfoDTO.from(state.gameInfo())
        );
    }
}
