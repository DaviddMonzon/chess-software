package software.ulpgc.chess.webapp.infrastructure;

import java.time.Duration;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;

public record Settings(Map<String, String> environment) {
    public static final Duration TIMEOUT = Duration.ofSeconds(10);

    public Settings {
        environment = Map.copyOf(environment);
    }

    public int port() {
        return Integer.parseInt(valueOf("PORT", "8085"));
    }

    public ZoneId zone() {
        return ZoneId.of(valueOf("TIME_ZONE", "Atlantic/Canary"));
    }

    public String serviceUrl(String service, String fallback) {
        return valueOf(service + "_SERVICE_URL", fallback);
    }

    public String lichessUrl() {
        return valueOf("LICHESS_URL", "https://lichess.org");
    }

    private String valueOf(String name, String fallback) {
        return Optional.ofNullable(environment.get(name)).filter(value -> !value.isBlank()).orElse(fallback);
    }
}
