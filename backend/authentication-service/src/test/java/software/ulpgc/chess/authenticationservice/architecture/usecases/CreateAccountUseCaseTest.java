package software.ulpgc.chess.authenticationservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.model.Password;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.InMemoryAccountStore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CreateAccountUseCaseTest {
    private static final Password PASSWORD = new Password("torre alfil caballo");
    private final InMemoryAccountStore store = new InMemoryAccountStore();
    private final CreateAccountUseCase createAccount = new CreateAccountUseCase(store, new FakePasswordHasher());

    @Test
    void createdAccountKeepsTheNicknameAsWritten() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertEquals("PatElCartero", store.loadByNickname("patelcartero").map(Account::nickname).orElseThrow());
    }

    @Test
    void createdAccountStoresTheHashNotThePassword() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertEquals("fake:torre alfil caballo", store.loadByNickname("PatElCartero").map(Account::passwordHash).orElseThrow());
    }

    @Test
    void passwordCannotBeTheNickname() {
        assertThrows(IllegalArgumentException.class, () -> createAccount.execute("PatElCartero123", "pat@correos.es", new Password("patelcartero123")));
    }

    @Test
    void cannotCreateTwoAccountsForTheSameNickname() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertThrows(AccountAlreadyExistsException.class, () -> createAccount.execute("PatElCartero", "other@correos.es", PASSWORD));
    }

    @Test
    void cannotReuseANicknameWithDifferentCase() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertThrows(AccountAlreadyExistsException.class, () -> createAccount.execute("PATELCARTERO", "other@correos.es", PASSWORD));
    }

    @Test
    void cannotReuseAnEmailWithDifferentCase() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertThrows(EmailAlreadyInUseException.class, () -> createAccount.execute("Jess", "Pat@Correos.es", PASSWORD));
    }

    @Test
    void closedAccountKeepsItsNicknameReserved() {
        store.save(Account.of("PatElCartero", "pat@correos.es", "fake:x").close());
        assertThrows(AccountAlreadyExistsException.class, () -> createAccount.execute("PatElCartero", "other@correos.es", PASSWORD));
    }

    @Test
    void rejectsAnInvalidEmail() {
        assertThrows(IllegalArgumentException.class, () -> createAccount.execute("PatElCartero", "pat.correos.es", PASSWORD));
    }

    @Test
    void invalidEmailStoresNothing() {
        assertThrows(IllegalArgumentException.class, () -> createAccount.execute("PatElCartero", "pat.correos.es", PASSWORD));
        assertTrue(store.loadByNickname("PatElCartero").isEmpty());
    }

    @Test
    void reusedEmailDoesNotStoreTheSecondAccount() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertThrows(EmailAlreadyInUseException.class, () -> createAccount.execute("Jess", "pat@correos.es", PASSWORD));
        assertTrue(store.loadByNickname("Jess").isEmpty());
    }
}
