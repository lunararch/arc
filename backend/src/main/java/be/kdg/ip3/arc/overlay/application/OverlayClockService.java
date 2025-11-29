package be.kdg.ip3.arc.overlay.application;

import be.kdg.ip3.arc.overlay.domain.clock.OverlayClock;
import org.springframework.stereotype.Service;

import java.time.ZoneId;

@Service
public class OverlayClockService {

    public OverlayClock getCurrentTime(ZoneId timezone) {
        return OverlayClock.now(timezone);
    }

    public OverlayClock getCurrentTime() {
        return OverlayClock.now();
    }

    public OverlayClock getCurrentTime(String timezoneId) {
        ZoneId zone = ZoneId.of(timezoneId);
        return OverlayClock.now(zone);
    }
}
