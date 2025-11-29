package be.kdg.ip3.arc.overlay.api.dto;

import jakarta.validation.constraints.NotBlank;

public record SetTimezoneRequest(
        @NotBlank(message = "Timezone is required")
        String timezone
) {}
