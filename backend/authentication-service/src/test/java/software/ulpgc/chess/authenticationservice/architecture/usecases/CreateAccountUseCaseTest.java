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
    private final CreateAccountUseCase createAccount = new CreateAccountUseCase(store, new FakeUserGateway("PatElCartero", "Jess"), new FakePasswordHasher());

    @Test
    void createdAccountKeepsTheRegisteredNickname() {
        createAccount.execute("patelcartero", "pat@correos.es", PASSWORD);
        assertEquals("PatElCartero", store.loadByNickname("PatElCartero").map(Account::nickname).orElseThrow());
    }

    @Test
    void createdAccountStoresTheHashNotThePassword() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertEquals("fake:torre alfil caballo", store.loadByNickname("PatElCartero").map(Account::passwordHash).orElseThrow());
    }

    @Test
    void cannotCreateAnAccountForAnUnknownUser() {
        assertThrows(IllegalArgumentException.class, () -> createAccount.execute("Nobody", "nobody@correos.es", PASSWORD));
    }

    @Test
    void passwordCannotBeTheNickname() {
        CreateAccountUseCase createLongNamedAccount = new CreateAccountUseCase(store, new FakeUserGateway("PatElCartero123"), new FakePasswordHasher());
        assertThrows(IllegalArgumentException.class, () -> createLongNamedAccount.execute("PatElCartero123", "pat@correos.es", new Password("patelcartero123")));
    }

    @Test
    void cannotCreateTwoAccountsForTheSameNickname() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertThrows(IllegalStateException.class, () -> createAccount.execute("PatElCartero", "other@correos.es", PASSWORD));
    }

    @Test
    void cannotReuseAnEmailWithDifferentCase() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertThrows(IllegalStateException.class, () -> createAccount.execute("Jess", "Pat@Correos.es", PASSWORD));
    }

    @Test
    void rejectsAnInvalidEmail() {
        assertThrows(IllegalArgumentException.class, () -> createAccount.execute("PatElCartero", "pat.correos.es", PASSWORD));
    }

    @Test
    void unknownUserStoresNothing() {
        assertThrows(IllegalArgumentException.class, () -> createAccount.execute("Nobody", "nobody@correos.es", PASSWORD));
        assertTrue(store.loadByEmail("nobody@correos.es").isEmpty());
    }

    @Test
    void reusedEmailDoesNotStoreTheSecondAccount() {
        createAccount.execute("PatElCartero", "pat@correos.es", PASSWORD);
        assertThrows(IllegalStateException.class, () -> createAccount.execute("Jess", "pat@correos.es", PASSWORD));
        assertTrue(store.loadByNickname("Jess").isEmpty());
    }
}
