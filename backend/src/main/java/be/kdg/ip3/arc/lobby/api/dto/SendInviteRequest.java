package be.kdg.ip3.arc.lobby.api.dto;

import jakarta.validation.constraints.NotBlank;

public record SendInviteRequest(
        @NotBlank(message = "Invitee ID is required")
        String inviteeId
) {
}
