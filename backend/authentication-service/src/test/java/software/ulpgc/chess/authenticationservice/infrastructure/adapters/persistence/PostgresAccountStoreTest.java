package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.chess.authenticationservice.architecture.model.Account;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
public class PostgresAccountStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final Account pat = Account.of("PatElCartero", "pat@correos.es", "pbkdf2-sha256$600000$salt$hash");
    private final PGSimpleDataSource database = new PGSimpleDataSource();
    private PostgresAccountStore store;

    @BeforeEach
    void createEmptyStore() throws SQLException {
        database.setURL(POSTGRES.getJdbcUrl());
        database.setUser(POSTGRES.getUsername());
        database.setPassword(POSTGRES.getPassword());
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS accounts");
        }
        store = new PostgresAccountStore(database);
    }

    @Test
    void unknownNicknameOrEmailLoadsNothing() {
        assertEquals(Optional.empty(), store.loadByNickname("PatElCartero"));
        assertEquals(Optional.empty(), store.loadByEmail("pat@correos.es"));
    }

    @Test
    void loadsASavedAccountByNicknameIgnoringCase() {
        store.save(pat);
        assertEquals(Optional.of(pat), store.loadByNickname("patelcartero"));
    }

    @Test
    void loadsASavedAccountByEmailIgnoringCase() {
        store.save(pat);
        assertEquals(Optional.of(pat), store.loadByEmail("Pat@Correos.ES"));
    }

    @Test
    void databaseRejectsANicknameAlreadyInUse() {
        store.save(pat);
        assertThrows(RuntimeException.class, () -> store.save(Account.of("PATELCARTERO", "other@correos.es", "pbkdf2-sha256$600000$salt$hash")));
    }

    @Test
    void rejectedAccountDoesNotReplaceTheSavedOne() {
        store.save(pat);
        assertThrows(RuntimeException.class, () -> store.save(Account.of("Jess", "PAT@correos.es", "pbkdf2-sha256$600000$salt$hash")));
        assertEquals(Optional.of(pat), store.loadByEmail("pat@correos.es"));
    }

    @Test
    void updateChangesEmailPasswordAndClosure() {
        store.save(pat);
        Account updated = pat.withEmail("new@correos.es").withPasswordHash("new-hash").close();
        store.update(updated);
        assertEquals(Optional.of(updated), store.loadByNickname("PatElCartero"));
        assertEquals(Optional.empty(), store.loadByEmail("pat@correos.es"));
    }

    @Test
    void savedAccountIsLoadedByAnotherStore() throws SQLException {
        store.save(pat);
        assertEquals(Optional.of(pat), new PostgresAccountStore(database).loadByNickname("PatElCartero"));
    }
}
