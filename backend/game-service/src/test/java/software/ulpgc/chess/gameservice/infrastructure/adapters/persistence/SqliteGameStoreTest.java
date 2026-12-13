package software.ulpgc.chess.gameservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import java.io.File;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteQueen;

public class SqliteGameStoreTest {
    private final Game game = Game.initial().with(Move.of("e2", "e4")).with(Move.of("a7", "a8", WhiteQueen));

    @TempDir
    File folder;

    @Test
    void unknownGameIsNotFound() throws SQLException {
        try (SqliteGameStore store = store()) {
            assertEquals(Optional.empty(), store.load("unknown"));
        }
    }

    @Test
    void savedGameIsLoadedWithItsMoves() throws SQLException {
        try (SqliteGameStore store = store()) {
            store.save("id", game);
            assertEquals(Optional.of(game), store.load("id"));
        }
    }

    @Test
    void savingAgainReplacesTheGame() throws SQLException {
        try (SqliteGameStore store = store()) {
            store.save("id", Game.initial());
            store.save("id", game);
            assertEquals(Optional.of(game), store.load("id"));
        }
    }

    @Test
    void savedGameSurvivesReopeningTheDatabase() throws SQLException {
        try (SqliteGameStore store = store()) {
            store.save("id", game);
        }
        try (SqliteGameStore store = store()) {
            assertEquals(Optional.of(game), store.load("id"));
        }
    }

    @Test
    void resignedGameIsLoadedWithItsResignation() throws SQLException {
        try (SqliteGameStore store = store()) {
            store.save("id", game.resign(Black));
            assertEquals(Optional.of(game.resign(Black)), store.load("id"));
        }
    }

    private SqliteGameStore store() throws SQLException {
        return new SqliteGameStore(new File(folder, "games.db"));
    }
}
