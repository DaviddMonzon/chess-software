package software.ulpgc.chess.authenticationservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SessionTest {
    @Test
    void isNotExpiredBeforeItsExpiryTime() {
        assertFalse(sessionExpiringAt(Instant.now().plus(1, ChronoUnit.HOURS)).isExpired());
    }

    @Test
    void isExpiredAfterItsExpiryTime() {
        assertTrue(sessionExpiringAt(Instant.now().minus(1, ChronoUnit.SECONDS)).isExpired());
    }

    private static Session sessionExpiringAt(Instant expiresAt) {
        return new Session("token", "David_92", expiresAt);
    }
}
