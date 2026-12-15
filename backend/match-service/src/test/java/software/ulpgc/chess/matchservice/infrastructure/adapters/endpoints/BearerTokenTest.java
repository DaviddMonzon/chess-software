package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.infrastructure.adapters.gateways.InvalidSessionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BearerTokenTest {
    @Test
    void tokenIsTakenFromTheHeader() {
        assertEquals("abc", BearerToken.of("Bearer abc"));
    }

    @Test
    void schemeIgnoresCase() {
        assertEquals("abc", BearerToken.of("bearer abc"));
    }

    @Test
    void missingHeaderIsRejected() {
        assertThrows(InvalidSessionException.class, () -> BearerToken.of(null));
    }

    @Test
    void otherSchemeIsRejected() {
        assertThrows(InvalidSessionException.class, () -> BearerToken.of("Basic abc"));
    }

    @Test
    void emptyTokenIsRejected() {
        assertThrows(InvalidSessionException.class, () -> BearerToken.of("Bearer "));
    }
}
