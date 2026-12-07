package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.usecases.InvalidSessionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BearerTokenTest {
    @Test
    void readsTheToken() {
        assertEquals("abc123", BearerToken.of("Bearer abc123"));
    }

    @Test
    void schemeIgnoresCase() {
        assertEquals("abc123", BearerToken.of("bearer abc123"));
    }

    @Test
    void missingHeaderIsRejected() {
        assertThrows(InvalidSessionException.class, () -> BearerToken.of(null));
    }

    @Test
    void otherSchemeIsRejected() {
        assertThrows(InvalidSessionException.class, () -> BearerToken.of("Basic abc123"));
    }

    @Test
    void emptyTokenIsRejected() {
        assertThrows(InvalidSessionException.class, () -> BearerToken.of("Bearer "));
    }
}
