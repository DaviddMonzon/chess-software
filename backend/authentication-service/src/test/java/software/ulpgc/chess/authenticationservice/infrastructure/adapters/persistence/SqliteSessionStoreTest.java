package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;

import java.io.File;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SqliteSessionStoreTest {
    private final Session session = new Session("abc123", "PatElCartero", Instant.parse("2027-01-12T10:00:00Z"));

    @TempDir
    File folder;

    @Test
    void unknownTokenLoadsNothing() throws SQLException {
        try (SqliteSessionStore store = store()) {
            assertEquals(Optional.empty(), store.load("abc123"));
        }
    }

    @Test
    void loadsASavedSession() throws SQLException {
        try (SqliteSessionStore store = store()) {
            store.save(session);
            assertEquals(Optional.of(session), store.load("abc123"));
        }
    }

    @Test
    void tokenIsCaseSensitive() throws SQLException {
        try (SqliteSessionStore store = store()) {
            store.save(session);
            assertEquals(Optional.empty(), store.load("ABC123"));
        }
    }

    @Test
    void deletesASession() throws SQLException {
        try (SqliteSessionStore store = store()) {
            store.save(session);
            store.delete("abc123");
            assertEquals(Optional.empty(), store.load("abc123"));
        }
    }

    @Test
    void deletesAllSessionsOfANicknameIgnoringCase() throws SQLException {
        try (SqliteSessionStore store = store()) {
            store.save(session);
            store.save(new Session("def456", "PatElCartero", Instant.parse("2027-01-12T10:00:00Z")));
            store.save(new Session("ghi789", "Jess", Instant.parse("2027-01-12T10:00:00Z")));
            store.deleteByNickname("patelcartero");
            assertEquals(Optional.empty(), store.load("abc123"));
            assertEquals(Optional.empty(), store.load("def456"));
            assertEquals("Jess", store.load("ghi789").orElseThrow().nickname());
        }
    }

    @Test
    void savedSessionSurvivesReopeningTheDatabase() throws SQLException {
        try (SqliteSessionStore store = store()) {
            store.save(session);
        }
        try (SqliteSessionStore store = store()) {
            assertEquals(Optional.of(session), store.load("abc123"));
        }
    }

    @Test
    void sharesTheDatabaseFileWithTheAccounts() throws SQLException {
        try (SqliteAccountStore accounts = new SqliteAccountStore(new File(folder, "authentication.db")); SqliteSessionStore store = store()) {
            store.save(session);
            assertEquals(Optional.of(session), store.load("abc123"));
            assertEquals(Optional.empty(), accounts.loadByNickname("PatElCartero"));
        }
    }

    private SqliteSessionStore store() throws SQLException {
        return new SqliteSessionStore(new File(folder, "authentication.db"));
    }
}
