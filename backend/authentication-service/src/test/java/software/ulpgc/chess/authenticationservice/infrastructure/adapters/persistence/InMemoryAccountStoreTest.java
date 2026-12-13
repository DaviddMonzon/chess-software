package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Account;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InMemoryAccountStoreTest {
    private final Account account = Account.of("PatElCartero", "pat@correos.es", "pbkdf2-sha256$600000$salt$hash");
    private final InMemoryAccountStore store = new InMemoryAccountStore();

    @Test
    void loadsASavedAccountByNickname() {
        store.save(account);
        assertEquals(Optional.of(account), store.loadByNickname("PatElCartero"));
    }

    @Test
    void loadByNicknameIgnoresCase() {
        store.save(account);
        assertEquals(Optional.of(account), store.loadByNickname("patelcartero"));
    }

    @Test
    void loadsASavedAccountByEmail() {
        store.save(account);
        assertEquals(Optional.of(account), store.loadByEmail("pat@correos.es"));
    }

    @Test
    void loadByEmailIgnoresCase() {
        store.save(account);
        assertEquals(Optional.of(account), store.loadByEmail("Pat@Correos.ES"));
    }

    @Test
    void updateReplacesTheAccount() {
        store.save(account);
        store.update(account.withEmail("new@correos.es").close());
        assertEquals(Optional.of(account.withEmail("new@correos.es").close()), store.loadByNickname("PatElCartero"));
        assertTrue(store.loadByEmail("pat@correos.es").isEmpty());
    }

    @Test
    void unknownNicknameOrEmailLoadsNothing() {
        assertTrue(store.loadByNickname("PatElCartero").isEmpty());
        assertTrue(store.loadByEmail("pat@correos.es").isEmpty());
    }
}
