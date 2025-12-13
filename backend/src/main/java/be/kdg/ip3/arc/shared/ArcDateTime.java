package be.kdg.ip3.arc.shared;


import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public record ArcDateTime(LocalDateTime dateTime) {

    public ArcDateTime {
        if (dateTime == null) {
            throw new IllegalArgumentException("dateTime cannot be null");
        }
    }

    public static ArcDateTime now() {
        return new ArcDateTime(LocalDateTime.now());
    }

    public static ArcDateTime now(ZoneId zone) {
        return new ArcDateTime(LocalDateTime.now(zone));
    }

    public static ArcDateTime of(LocalDateTime dateTime) {
        return new ArcDateTime(dateTime);
    }

    public static ArcDateTime addSeconds(ArcDateTime arcDateTime, long seconds) {
        return new ArcDateTime(arcDateTime.dateTime.plusSeconds(seconds));
    }

    public static ArcDateTime addMinutes(ArcDateTime arcDateTime, long minutes) {
        return new ArcDateTime(arcDateTime.dateTime.plusMinutes(minutes));
    }

    public static boolean isAfter(ArcDateTime first, ArcDateTime second) {
        return first.dateTime.isAfter(second.dateTime);
    }

    public static boolean isBefore(ArcDateTime first, ArcDateTime second) {
        return first.dateTime.isBefore(second.dateTime);
    }

    public static ArcDateTime format(ArcDateTime time, DateTimeFormatter pattern) {
        String formattedString = time.dateTime.format(pattern);
        LocalDateTime parsedDateTime = LocalDateTime.parse(formattedString, pattern);
        return new ArcDateTime(parsedDateTime);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ArcDateTime that = (ArcDateTime) o;
        return Objects.equals(dateTime, that.dateTime);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(dateTime);
    }

    @Override
    public String toString() {
        return dateTime.toString();
    }


}
