package software.ulpgc.chess.authenticationservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemorySessionStore;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RetrieveSessionUseCaseTest {
    private final InMemorySessionStore sessions = new InMemorySessionStore();
    private final RetrieveSessionUseCase retrieveSession = new RetrieveSessionUseCase(sessions);

    @Test
    void retrievesAValidSession() {
        Session session = new Session("abc123", "PatElCartero", Instant.now().plusSeconds(60));
        sessions.save(session);
        assertEquals(session, retrieveSession.execute("abc123"));
    }

    @Test
    void rejectsAnUnknownToken() {
        assertThrows(InvalidSessionException.class, () -> retrieveSession.execute("abc123"));
    }

    @Test
    void rejectsAnExpiredSession() {
        sessions.save(new Session("abc123", "PatElCartero", Instant.now().minusSeconds(1)));
        assertThrows(InvalidSessionException.class, () -> retrieveSession.execute("abc123"));
    }
}
