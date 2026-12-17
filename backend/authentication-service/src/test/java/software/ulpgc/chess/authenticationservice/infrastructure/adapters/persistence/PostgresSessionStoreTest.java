package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
public class PostgresSessionStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final Session session = new Session("abc123", "PatElCartero", Instant.parse("2099-01-12T10:00:00Z"));
    private final PGSimpleDataSource database = new PGSimpleDataSource();
    private PostgresSessionStore store;

    @BeforeEach
    void createEmptyStore() throws SQLException {
        database.setURL(POSTGRES.getJdbcUrl());
        database.setUser(POSTGRES.getUsername());
        database.setPassword(POSTGRES.getPassword());
        execute("DROP TABLE IF EXISTS sessions");
        store = new PostgresSessionStore(database);
    }

    @Test
    void unknownTokenLoadsNothing() {
        assertEquals(Optional.empty(), store.load("abc123"));
    }

    @Test
    void loadsASavedSession() {
        store.save(session);
        assertEquals(Optional.of(session), store.load("abc123"));
    }

    @Test
    void tokenIsCaseSensitive() {
        store.save(session);
        assertEquals(Optional.empty(), store.load("ABC123"));
    }

    @Test
    void onlyTheSha256OfTheTokenIsStored() throws SQLException, NoSuchAlgorithmException {
        store.save(session);
        byte[] expected = MessageDigest.getInstance("SHA-256").digest("abc123".getBytes(StandardCharsets.UTF_8));
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement();
             ResultSet cursor = statement.executeQuery("SELECT token_hash FROM sessions")) {
            cursor.next();
            assertArrayEquals(expected, cursor.getBytes("token_hash"));
        }
    }

    @Test
    void savingASessionDeletesTheExpiredOnes() {
        store.save(new Session("old", "Jess", Instant.parse("2020-01-01T00:00:00Z")));
        store.save(session);
        assertEquals(Optional.empty(), store.load("old"));
    }

    @Test
    void deletesASession() {
        store.save(session);
        store.delete("abc123");
        assertEquals(Optional.empty(), store.load("abc123"));
    }

    @Test
    void deletesAllSessionsOfANicknameIgnoringCase() {
        store.save(session);
        store.save(new Session("def456", "PatElCartero", Instant.parse("2099-01-12T10:00:00Z")));
        store.save(new Session("ghi789", "Jess", Instant.parse("2099-01-12T10:00:00Z")));
        store.deleteByNickname("patelcartero");
        assertEquals(Optional.empty(), store.load("abc123"));
        assertEquals(Optional.empty(), store.load("def456"));
        assertEquals("Jess", store.load("ghi789").orElseThrow().nickname());
    }

    @Test
    void savedSessionIsLoadedByAnotherStore() throws SQLException {
        store.save(session);
        assertEquals(Optional.of(session), new PostgresSessionStore(database).load("abc123"));
    }

    private void execute(String sql) throws SQLException {
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }
}
