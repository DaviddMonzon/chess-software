package software.ulpgc.chess.playerservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.playerservice.architecture.model.Player;

import java.io.File;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SqlitePlayerStoreTest {
    private final Player magnus = new Player("Magnus", 1210, 1250, 3, 2, 1);
    private final Player hikaru = new Player("Hikaru", 1190, 1200, 2, 2, 2);

    @TempDir
    File folder;

    @Test
    void unknownPlayerIsNotFound() throws SQLException {
        try (SqlitePlayerStore store = store()) {
            assertEquals(Optional.empty(), store.load("Magnus"));
        }
    }

    @Test
    void savedPlayerIsLoaded() throws SQLException {
        try (SqlitePlayerStore store = store()) {
            store.save(magnus);
            assertEquals(Optional.of(magnus), store.load("Magnus"));
        }
    }

    @Test
    void loadIgnoresCase() throws SQLException {
        try (SqlitePlayerStore store = store()) {
            store.save(magnus);
            assertEquals(Optional.of(magnus), store.load("MAGNUS"));
        }
    }

    @Test
    void savingAgainReplacesThePlayer() throws SQLException {
        try (SqlitePlayerStore store = store()) {
            store.save(magnus);
            Player updated = new Player("Magnus", 1220, 1250, 4, 2, 1);
            store.save(updated);
            assertEquals(Optional.of(updated), store.load("Magnus"));
        }
    }

    @Test
    void savedPlayerSurvivesReopeningTheDatabase() throws SQLException {
        try (SqlitePlayerStore store = store()) {
            store.save(magnus);
        }
        try (SqlitePlayerStore store = store()) {
            assertEquals(Optional.of(magnus), store.load("Magnus"));
        }
    }

    @Test
    void unknownMatchIsNotRecorded() throws SQLException {
        try (SqlitePlayerStore store = store()) {
            assertFalse(store.isRecorded("match-1"));
        }
    }

    @Test
    void recordedMatchSavesBothPlayers() throws SQLException {
        try (SqlitePlayerStore store = store()) {
            store.record("match-1", magnus, hikaru);
            assertTrue(store.isRecorded("match-1"));
            assertEquals(Optional.of(magnus), store.load("Magnus"));
            assertEquals(Optional.of(hikaru), store.load("Hikaru"));
        }
    }

    @Test
    void repeatedMatchChangesNoPlayer() throws SQLException {
        try (SqlitePlayerStore store = store()) {
            store.record("match-1", magnus, hikaru);
            Player updated = new Player("Magnus", 1220, 1250, 4, 2, 1);
            assertThrows(RuntimeException.class, () -> store.record("match-1", updated, hikaru));
            assertEquals(Optional.of(magnus), store.load("Magnus"));
        }
    }

    @Test
    void recordedMatchSurvivesReopeningTheDatabase() throws SQLException {
        try (SqlitePlayerStore store = store()) {
            store.record("match-1", magnus, hikaru);
        }
        try (SqlitePlayerStore store = store()) {
            assertTrue(store.isRecorded("match-1"));
        }
    }

    private SqlitePlayerStore store() throws SQLException {
        return new SqlitePlayerStore(new File(folder, "players.db"));
    }
}
