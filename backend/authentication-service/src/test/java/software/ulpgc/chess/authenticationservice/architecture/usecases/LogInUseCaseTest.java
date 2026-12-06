package software.ulpgc.chess.authenticationservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemoryAccountStore;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemorySessionStore;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LogInUseCaseTest {
    private static final String PASSWORD = "torre alfil caballo";
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemorySessionStore sessions = new InMemorySessionStore();
    private final LogInUseCase logIn = new LogInUseCase(accounts, sessions, new FakePasswordHasher());

    LogInUseCaseTest() {
        accounts.save(new Account("PatElCartero", "pat@correos.es", "fake:" + PASSWORD));
    }

    @Test
    void logsInWithTheNicknameAndStoresTheSession() {
        Session session = logIn.execute("PatElCartero", PASSWORD);
        assertEquals("PatElCartero", session.nickname());
        assertEquals(Optional.of(session), sessions.load(session.token()));
    }

    @Test
    void logsInWithTheEmail() {
        assertEquals("PatElCartero", logIn.execute("Pat@Correos.es", PASSWORD).nickname());
    }

    @Test
    void sessionKeepsTheRegisteredNicknameWhateverTheCase() {
        assertEquals("PatElCartero", logIn.execute("patelcartero", PASSWORD).nickname());
    }

    @Test
    void rejectsAWrongPassword() {
        assertThrows(InvalidCredentialsException.class, () -> logIn.execute("PatElCartero", "torre alfil peon!!"));
    }

    @Test
    void rejectsAnUnknownLogin() {
        assertThrows(InvalidCredentialsException.class, () -> logIn.execute("Nobody", PASSWORD));
        assertThrows(InvalidCredentialsException.class, () -> logIn.execute("nobody@correos.es", PASSWORD));
    }

    @Test
    void sessionLastsTwentyFourHours() {
        Instant expiresAt = logIn.execute("PatElCartero", PASSWORD).expiresAt();
        assertTrue(expiresAt.isAfter(Instant.now().plus(Duration.ofHours(23))));
        assertTrue(expiresAt.isBefore(Instant.now().plus(Duration.ofHours(24)).plusSeconds(1)));
    }

    @Test
    void eachLogInGetsADifferentToken() {
        assertNotEquals(logIn.execute("PatElCartero", PASSWORD).token(), logIn.execute("PatElCartero", PASSWORD).token());
    }
}
