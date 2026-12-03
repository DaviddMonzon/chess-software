package software.ulpgc.chess.matchservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SqliteMatchStoreTest {
    private final Match match = new Match("id", "g1", "alice", Optional.empty(), LocalDate.of(2026, 12, 3));

    @TempDir
    File folder;

    @Test
    void unknownMatchIsNotFound() throws SQLException {
        try (SqliteMatchStore store = store()) {
            assertEquals(Optional.empty(), store.load("unknown"));
        }
    }

    @Test
    void savedMatchAwaitingOpponentIsLoaded() throws SQLException {
        try (SqliteMatchStore store = store()) {
            store.save(match);
            assertEquals(Optional.of(match), store.load("id"));
        }
    }

    @Test
    void savingAgainStoresTheOpponent() throws SQLException {
        try (SqliteMatchStore store = store()) {
            store.save(match);
            store.save(match.joinedBy("bob"));
            assertEquals(Optional.of(match.joinedBy("bob")), store.load("id"));
        }
    }

    @Test
    void savedMatchSurvivesReopeningTheDatabase() throws SQLException {
        try (SqliteMatchStore store = store()) {
            store.save(match);
        }
        try (SqliteMatchStore store = store()) {
            assertEquals(Optional.of(match), store.load("id"));
        }
    }

    private SqliteMatchStore store() throws SQLException {
        return new SqliteMatchStore(new File(folder, "matches.db"));
    }
}
