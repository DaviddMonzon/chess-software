package software.ulpgc.chess.authenticationservice.architecture.usecases;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SessionTokenTest {
    @Test
    void tokenHasThirtyTwoRandomBytesInBase64() {
        assertEquals(43, SessionToken.random().length());
    }

    @Test
    void tokenIsSafeInUrlsAndHeaders() {
        assertTrue(SessionToken.random().matches("[A-Za-z0-9_-]+"));
    }

    @Test
    void everyTokenIsDifferent() {
        assertNotEquals(SessionToken.random(), SessionToken.random());
    }
}
