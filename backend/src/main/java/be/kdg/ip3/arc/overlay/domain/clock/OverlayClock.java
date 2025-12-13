package be.kdg.ip3.arc.overlay.domain.clock;

import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.ValueObject;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Getter
@ValueObject
public class OverlayClock {
    private final ArcDateTime currentTime;
    private final ZoneId timezone;
    private final ArcDateTime formattedTime;
    private final ArcDateTime formattedDate;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy");

    public OverlayClock(ArcDateTime currentTime, ZoneId timezone) {
        this.currentTime = currentTime;
        this.timezone = timezone;
        this.formattedTime = ArcDateTime.format(currentTime, TIME_FORMATTER);
        this.formattedDate = ArcDateTime.format(currentTime, DATE_FORMATTER);
    }


    public static OverlayClock now(ZoneId timezone) {
        ArcDateTime now = ArcDateTime.now(timezone);
        return new OverlayClock(now, timezone);
    }

    public static OverlayClock now() {
        return now(ZoneId.systemDefault());
    }

    public ArcDateTime getFormattedTime12Hour() {
        return ArcDateTime.format(this.currentTime, DateTimeFormatter.ofPattern("h:mm a"));
    }

    public ArcDateTime getFormattedTime24Hour() {
        return formattedTime;
    }
}
