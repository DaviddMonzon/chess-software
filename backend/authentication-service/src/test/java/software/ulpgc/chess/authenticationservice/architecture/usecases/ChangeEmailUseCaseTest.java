package software.ulpgc.chess.authenticationservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemoryAccountStore;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemorySessionStore;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ChangeEmailUseCaseTest {
    private static final String PASSWORD = "torre alfil caballo";
    private final Account pat = Account.of("PatElCartero", "pat@correos.es", "fake:" + PASSWORD);
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemorySessionStore sessions = new InMemorySessionStore();
    private final ChangeEmailUseCase changeEmail = new ChangeEmailUseCase(accounts, sessions, new FakePasswordHasher());

    ChangeEmailUseCaseTest() {
        accounts.save(pat);
        sessions.save(new Session("token", "PatElCartero", Instant.now().plusSeconds(3600)));
    }

    @Test
    void storesTheNewEmail() {
        changeEmail.execute("token", PASSWORD, "pat@gmail.com");
        assertEquals(Optional.of(pat.withEmail("pat@gmail.com")), accounts.loadByEmail("pat@gmail.com"));
    }

    @Test
    void returnsTheUpdatedAccount() {
        assertEquals(pat.withEmail("pat@gmail.com"), changeEmail.execute("token", PASSWORD, "pat@gmail.com"));
    }

    @Test
    void canChangeOnlyTheCaseOfItsOwnEmail() {
        assertEquals("Pat@Correos.es", changeEmail.execute("token", PASSWORD, "Pat@Correos.es").email());
    }

    @Test
    void rejectsAnEmailOfAnotherAccount() {
        accounts.save(Account.of("Jess", "jess@correos.es", "fake:x"));
        assertThrows(EmailAlreadyInUseException.class, () -> changeEmail.execute("token", PASSWORD, "Jess@Correos.es"));
    }

    @Test
    void rejectsAnInvalidEmail() {
        assertThrows(IllegalArgumentException.class, () -> changeEmail.execute("token", PASSWORD, "pat.gmail.com"));
    }

    @Test
    void wrongPasswordChangesNothing() {
        assertThrows(IncorrectPasswordException.class, () -> changeEmail.execute("token", "torre alfil peon!!", "pat@gmail.com"));
        assertEquals(Optional.of(pat), accounts.loadByNickname("PatElCartero"));
    }
}
