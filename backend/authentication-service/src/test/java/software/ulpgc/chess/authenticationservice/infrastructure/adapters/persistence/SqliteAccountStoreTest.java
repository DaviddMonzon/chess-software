package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.authenticationservice.architecture.model.Account;

import java.io.File;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SqliteAccountStoreTest {
    private final Account pat = Account.of("PatElCartero", "pat@correos.es", "pbkdf2-sha256$600000$salt$hash");

    @TempDir
    File folder;

    @Test
    void unknownNicknameOrEmailLoadsNothing() throws SQLException {
        try (SqliteAccountStore store = store()) {
            assertEquals(Optional.empty(), store.loadByNickname("PatElCartero"));
            assertEquals(Optional.empty(), store.loadByEmail("pat@correos.es"));
        }
    }

    @Test
    void loadsASavedAccountByNicknameIgnoringCase() throws SQLException {
        try (SqliteAccountStore store = store()) {
            store.save(pat);
            assertEquals(Optional.of(pat), store.loadByNickname("patelcartero"));
        }
    }

    @Test
    void loadsASavedAccountByEmailIgnoringCase() throws SQLException {
        try (SqliteAccountStore store = store()) {
            store.save(pat);
            assertEquals(Optional.of(pat), store.loadByEmail("Pat@Correos.ES"));
        }
    }

    @Test
    void databaseRejectsANicknameAlreadyInUse() throws SQLException {
        try (SqliteAccountStore store = store()) {
            store.save(pat);
            assertThrows(RuntimeException.class, () -> store.save(Account.of("PATELCARTERO", "other@correos.es", "pbkdf2-sha256$600000$salt$hash")));
        }
    }

    @Test
    void rejectedAccountDoesNotReplaceTheSavedOne() throws SQLException {
        try (SqliteAccountStore store = store()) {
            store.save(pat);
            assertThrows(RuntimeException.class, () -> store.save(Account.of("Jess", "pat@correos.es", "pbkdf2-sha256$600000$salt$hash")));
            assertEquals(Optional.of(pat), store.loadByEmail("pat@correos.es"));
        }
    }

    @Test
    void updateChangesEmailPasswordAndClosure() throws SQLException {
        try (SqliteAccountStore store = store()) {
            store.save(pat);
            Account updated = pat.withEmail("new@correos.es").withPasswordHash("new-hash").close();
            store.update(updated);
            assertEquals(Optional.of(updated), store.loadByNickname("PatElCartero"));
            assertEquals(Optional.empty(), store.loadByEmail("pat@correos.es"));
        }
    }

    @Test
    void savedAccountSurvivesReopeningTheDatabase() throws SQLException {
        try (SqliteAccountStore store = store()) {
            store.save(pat);
        }
        try (SqliteAccountStore store = store()) {
            assertEquals(Optional.of(pat), store.loadByNickname("PatElCartero"));
        }
    }

    private SqliteAccountStore store() throws SQLException {
        return new SqliteAccountStore(new File(folder, "authentication.db"));
    }
}
