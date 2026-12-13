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

public class CloseAccountUseCaseTest {
    private static final String PASSWORD = "torre alfil caballo";
    private final Account pat = Account.of("PatElCartero", "pat@correos.es", "fake:" + PASSWORD);
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemorySessionStore sessions = new InMemorySessionStore();
    private final CloseAccountUseCase closeAccount = new CloseAccountUseCase(accounts, sessions, new FakePasswordHasher());

    CloseAccountUseCaseTest() {
        accounts.save(pat);
        sessions.save(new Session("token", "PatElCartero", Instant.now().plusSeconds(3600)));
    }

    @Test
    void accountIsClosedNotDeleted() {
        closeAccount.execute("token", PASSWORD);
        assertEquals(Optional.of(pat.close()), accounts.loadByNickname("PatElCartero"));
    }

    @Test
    void endsEverySessionOfTheAccount() {
        sessions.save(new Session("other", "PatElCartero", Instant.now().plusSeconds(3600)));
        closeAccount.execute("token", PASSWORD);
        assertEquals(Optional.empty(), sessions.load("token"));
        assertEquals(Optional.empty(), sessions.load("other"));
    }

    @Test
    void wrongPasswordKeepsTheAccountOpen() {
        assertThrows(IncorrectPasswordException.class, () -> closeAccount.execute("token", "torre alfil peon!!"));
        assertEquals(Optional.of(pat), accounts.loadByNickname("PatElCartero"));
    }

    @Test
    void closedAccountCannotLogInAgain() {
        closeAccount.execute("token", PASSWORD);
        LogInUseCase logIn = new LogInUseCase(accounts, sessions, new FakePasswordHasher());
        assertThrows(InvalidCredentialsException.class, () -> logIn.execute("PatElCartero", PASSWORD));
    }
}
