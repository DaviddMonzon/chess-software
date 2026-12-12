package software.ulpgc.chess.playerservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.playerservice.architecture.model.Player;

import java.io.File;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SqlitePlayerStoreTest {
    private final Player magnus = new Player("Magnus", 1210, 1250, 3, 2, 1);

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

    private SqlitePlayerStore store() throws SQLException {
        return new SqlitePlayerStore(new File(folder, "players.db"));
    }
}
