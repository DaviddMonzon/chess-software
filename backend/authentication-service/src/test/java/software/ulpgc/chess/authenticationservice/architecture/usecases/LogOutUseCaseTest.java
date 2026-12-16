package software.ulpgc.chess.authenticationservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemorySessionStore;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LogOutUseCaseTest {
    private final InMemorySessionStore sessions = new InMemorySessionStore();
    private final LogOutUseCase logOut = new LogOutUseCase(sessions);

    @Test
    void loggingOutDeletesTheSession() {
        sessions.save(new Session("abc123", "PatElCartero", Instant.now().plusSeconds(60)));
        logOut.execute("abc123");
        assertTrue(sessions.load("abc123").isEmpty());
    }

    @Test
    void loggingOutAnUnknownTokenIsAnInvalidSession() {
        assertThrows(InvalidSessionException.class, () -> logOut.execute("abc123"));
    }

    @Test
    void loggingOutAnExpiredSessionIsAnInvalidSession() {
        sessions.save(new Session("abc123", "PatElCartero", Instant.now().minusSeconds(60)));
        assertThrows(InvalidSessionException.class, () -> logOut.execute("abc123"));
    }

    @Test
    void loggingOutTwiceIsAnInvalidSession() {
        sessions.save(new Session("abc123", "PatElCartero", Instant.now().plusSeconds(60)));
        logOut.execute("abc123");
        assertThrows(InvalidSessionException.class, () -> logOut.execute("abc123"));
    }
}
