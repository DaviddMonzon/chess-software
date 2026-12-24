package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpanishTextTest {
    private static final Instant NOW = Instant.parse("2026-12-24T12:00:00Z");

    @Test
    void dateUsesTheLocalZone() {
        assertEquals("24/12/2026", new SpanishText(ZoneId.of("Atlantic/Canary")).date(Instant.parse("2026-12-24T23:30:00Z")));
        assertEquals("25/12/2026", new SpanishText(ZoneId.of("Europe/Madrid")).date(Instant.parse("2026-12-24T23:30:00Z")));
    }

    @Test
    void waitingTimeIsShort() {
        assertEquals("ahora mismo", SpanishText.ago(NOW.minusSeconds(20), NOW));
        assertEquals("hace 3 min", SpanishText.ago(NOW.minusSeconds(180), NOW));
        assertEquals("hace 2 h", SpanishText.ago(NOW.minusSeconds(7300), NOW));
        assertEquals("hace 1 día", SpanishText.ago(NOW.minusSeconds(90000), NOW));
        assertEquals("hace 3 días", SpanishText.ago(NOW.minusSeconds(260000), NOW));
    }

    @Test
    void initialIsTheFirstLetterInCapitals() {
        assertEquals("D", SpanishText.initialOf("david_ms"));
        assertEquals("?", SpanishText.initialOf(""));
    }
}
