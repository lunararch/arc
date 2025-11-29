package be.kdg.ip3.arc.overlay.domain.clock;

import lombok.Getter;
import org.jmolecules.ddd.annotation.ValueObject;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Getter
@ValueObject
public class OverlayClock {
    private final LocalDateTime currentTime;
    private final ZoneId timezone;
    private final String formattedTime;
    private final String formattedDate;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy");

    public OverlayClock(LocalDateTime currentTime, ZoneId timezone) {
        this.currentTime = currentTime;
        this.timezone = timezone;
        this.formattedTime = currentTime.format(TIME_FORMATTER);
        this.formattedDate = currentTime.format(DATE_FORMATTER);
    }


    public static OverlayClock now(ZoneId timezone) {
        LocalDateTime now = LocalDateTime.now(timezone);
        return new OverlayClock(now, timezone);
    }

    public static OverlayClock now() {
        return now(ZoneId.systemDefault());
    }

    public String getFormattedTime12Hour() {
        return currentTime.format(DateTimeFormatter.ofPattern("h:mm a"));
    }

    public String getFormattedTime24Hour() {
        return formattedTime;
    }
}
