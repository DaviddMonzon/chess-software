package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InMemorySessionStoreTest {
    private final Session session = new Session("abc123", "PatElCartero", Instant.parse("2027-01-12T10:00:00Z"));
    private final InMemorySessionStore store = new InMemorySessionStore();

    @Test
    void loadsASavedSession() {
        store.save(session);
        assertEquals(Optional.of(session), store.load("abc123"));
    }

    @Test
    void tokenIsCaseSensitive() {
        store.save(session);
        assertTrue(store.load("ABC123").isEmpty());
    }

    @Test
    void unknownTokenLoadsNothing() {
        assertTrue(store.load("abc123").isEmpty());
    }

    @Test
    void deletesAllSessionsOfANicknameIgnoringCase() {
        store.save(session);
        store.save(new Session("def456", "PatElCartero", Instant.parse("2027-01-12T10:00:00Z")));
        store.save(new Session("ghi789", "Jess", Instant.parse("2027-01-12T10:00:00Z")));
        store.deleteByNickname("patelcartero");
        assertTrue(store.load("abc123").isEmpty());
        assertTrue(store.load("def456").isEmpty());
        assertTrue(store.load("ghi789").isPresent());
    }

    @Test
    void deletesASession() {
        store.save(session);
        store.delete("abc123");
        assertTrue(store.load("abc123").isEmpty());
    }
}
