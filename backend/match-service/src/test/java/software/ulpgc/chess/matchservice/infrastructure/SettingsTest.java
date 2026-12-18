package software.ulpgc.chess.matchservice.infrastructure;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SettingsTest {
    private final Settings empty = new Settings(Map.of());

    @Test
    void missingServiceKeyStopsTheService() {
        assertThrows(IllegalStateException.class, empty::serviceKey);
    }

    @Test
    void blankServiceKeyStopsTheService() {
        assertThrows(IllegalStateException.class, () -> new Settings(Map.of("SERVICE_KEY", " ")).serviceKey());
    }

    @Test
    void missingDatabasePasswordStopsTheService() {
        assertThrows(IllegalStateException.class, empty::database);
    }

    @Test
    void portIsReadFromTheEnvironment() {
        assertEquals(9000, new Settings(Map.of("PORT", "9000")).port());
    }

    @Test
    void optionalSettingsHaveLocalDefaults() {
        assertEquals(8081, empty.port());
        assertEquals("http://localhost:8080", empty.gameServiceUrl());
        assertEquals("http://localhost:8083", empty.authenticationServiceUrl());
        assertEquals("http://localhost:8084", empty.playerServiceUrl());
    }
}
