package software.ulpgc.chess.authenticationservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemorySessionStore;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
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
    void loggingOutAnUnknownTokenDoesNothing() {
        assertDoesNotThrow(() -> logOut.execute("abc123"));
    }
}
