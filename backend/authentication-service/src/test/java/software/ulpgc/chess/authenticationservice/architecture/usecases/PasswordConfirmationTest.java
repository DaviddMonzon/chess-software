package software.ulpgc.chess.authenticationservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemoryAccountStore;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemorySessionStore;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PasswordConfirmationTest {
    private static final String PASSWORD = "torre alfil caballo";
    private final Account pat = Account.of("PatElCartero", "pat@correos.es", "fake:" + PASSWORD);
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemorySessionStore sessions = new InMemorySessionStore();
    private final PasswordConfirmation confirmation = new PasswordConfirmation(accounts, sessions, new FakePasswordHasher());

    PasswordConfirmationTest() {
        accounts.save(pat);
        sessions.save(new Session("token", "PatElCartero", Instant.now().plusSeconds(3600)));
    }

    @Test
    void returnsTheAccountOfTheSessionWithTheRightPassword() {
        assertEquals(pat, confirmation.accountOf("token", PASSWORD));
    }

    @Test
    void rejectsAWrongPassword() {
        assertThrows(IncorrectPasswordException.class, () -> confirmation.accountOf("token", "torre alfil peon!!"));
    }

    @Test
    void rejectsAnUnknownToken() {
        assertThrows(InvalidSessionException.class, () -> confirmation.accountOf("unknown", PASSWORD));
    }

    @Test
    void rejectsAnExpiredSession() {
        sessions.save(new Session("old", "PatElCartero", Instant.now().minusSeconds(1)));
        assertThrows(InvalidSessionException.class, () -> confirmation.accountOf("old", PASSWORD));
    }
}
