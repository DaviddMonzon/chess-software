package software.ulpgc.chess.userservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
public class PostgresUserStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final User pat = new User("PatElCartero", "Pat", LocalDate.of(1990, 3, 8), Gender.Male, Optional.empty());
    private final User judit = new User("Judit_P", "Judit", LocalDate.of(1976, 7, 23), Gender.Female, Optional.of("https://example.com/judit.png"));
    private final PGSimpleDataSource database = new PGSimpleDataSource();
    private PostgresUserStore store;

    @BeforeEach
    void createEmptyStore() throws SQLException {
        database.setURL(POSTGRES.getJdbcUrl());
        database.setUser(POSTGRES.getUsername());
        database.setPassword(POSTGRES.getPassword());
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS users");
        }
        store = new PostgresUserStore(database);
    }

    @Test
    void unknownUserIsNotFound() {
        assertEquals(Optional.empty(), store.load("PatElCartero"));
    }

    @Test
    void savedUserWithoutPhotoIsLoaded() {
        store.save(pat);
        assertEquals(Optional.of(pat), store.load("PatElCartero"));
    }

    @Test
    void savedUserWithPhotoIsLoaded() {
        store.save(judit);
        assertEquals(Optional.of(judit), store.load("Judit_P"));
    }

    @Test
    void savingAgainReplacesTheUser() {
        store.save(pat);
        User updated = new User("PatElCartero", "Patricio", LocalDate.of(1990, 3, 8), Gender.Male, Optional.of("https://example.com/pat.png"));
        store.save(updated);
        assertEquals(Optional.of(updated), store.load("PatElCartero"));
    }

    @Test
    void loadIgnoresCase() {
        store.save(pat);
        assertEquals(Optional.of(pat), store.load("patelcartero"));
    }

    @Test
    void deleteIgnoresCase() {
        store.save(pat);
        store.delete("PATELCARTERO");
        assertEquals(Optional.empty(), store.load("PatElCartero"));
    }

    @Test
    void savedUserIsLoadedByAnotherStore() throws SQLException {
        store.save(pat);
        assertEquals(Optional.of(pat), new PostgresUserStore(database).load("PatElCartero"));
    }
}
