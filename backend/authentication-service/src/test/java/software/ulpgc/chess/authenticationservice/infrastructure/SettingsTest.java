package software.ulpgc.chess.authenticationservice.infrastructure;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SettingsTest {
    private final Settings empty = new Settings(Map.of());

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
        assertEquals(8083, empty.port());
    }
}
