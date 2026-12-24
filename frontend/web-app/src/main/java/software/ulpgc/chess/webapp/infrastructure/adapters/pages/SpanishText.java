package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public record SpanishText(ZoneId zone) {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String date(Instant instant) {
        return DATE.format(instant.atZone(zone));
    }

    public static String ago(Instant instant, Instant now) {
        long minutes = Math.max(0, Duration.between(instant, now).toMinutes());
        if (minutes < 1) return "ahora mismo";
        if (minutes < 60) return "hace " + minutes + " min";
        long hours = minutes / 60;
        return hours < 24 ? "hace " + hours + " h" : "hace " + hours / 24 + (hours < 48 ? " día" : " días");
    }

    public static String initialOf(String name) {
        return name.isBlank() ? "?" : name.substring(0, 1).toUpperCase();
    }
}
