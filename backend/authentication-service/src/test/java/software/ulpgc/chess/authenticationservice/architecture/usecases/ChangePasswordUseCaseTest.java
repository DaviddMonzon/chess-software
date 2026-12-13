package software.ulpgc.chess.authenticationservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.model.Password;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemoryAccountStore;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemorySessionStore;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ChangePasswordUseCaseTest {
    private static final String PASSWORD = "torre alfil caballo";
    private final Account pat = Account.of("PatElCartero123", "pat@correos.es", "fake:" + PASSWORD);
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemorySessionStore sessions = new InMemorySessionStore();
    private final ChangePasswordUseCase changePassword = new ChangePasswordUseCase(accounts, sessions, new FakePasswordHasher());

    ChangePasswordUseCaseTest() {
        accounts.save(pat);
        sessions.save(new Session("token", "PatElCartero123", Instant.now().plusSeconds(3600)));
    }

    @Test
    void storesTheHashOfTheNewPassword() {
        changePassword.execute("token", PASSWORD, new Password("dama rey peon caballo"));
        assertEquals("fake:dama rey peon caballo", accounts.loadByNickname("PatElCartero123").orElseThrow().passwordHash());
    }

    @Test
    void endsEverySessionOfTheAccount() {
        sessions.save(new Session("other", "PatElCartero123", Instant.now().plusSeconds(3600)));
        changePassword.execute("token", PASSWORD, new Password("dama rey peon caballo"));
        assertEquals(Optional.empty(), sessions.load("token"));
        assertEquals(Optional.empty(), sessions.load("other"));
    }

    @Test
    void wrongCurrentPasswordChangesNothing() {
        assertThrows(IncorrectPasswordException.class, () -> changePassword.execute("token", "torre alfil peon!!", new Password("dama rey peon caballo")));
        assertEquals(Optional.of(pat), accounts.loadByNickname("PatElCartero123"));
    }

    @Test
    void newPasswordCannotBeTheNickname() {
        assertThrows(IllegalArgumentException.class, () -> changePassword.execute("token", PASSWORD, new Password("patelcartero123")));
    }
}
