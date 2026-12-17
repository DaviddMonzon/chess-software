package software.ulpgc.chess.gameservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteQueen;

@Testcontainers
public class PostgresGameStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final Game game = Game.initial().with(Move.of("e2", "e4")).with(Move.of("a7", "a8", WhiteQueen));
    private final PGSimpleDataSource database = new PGSimpleDataSource();
    private PostgresGameStore store;

    @BeforeEach
    void createEmptyStore() throws SQLException {
        database.setURL(POSTGRES.getJdbcUrl());
        database.setUser(POSTGRES.getUsername());
        database.setPassword(POSTGRES.getPassword());
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS games");
        }
        store = new PostgresGameStore(database);
    }

    @Test
    void unknownGameIsNotFound() {
        assertEquals(Optional.empty(), store.load("unknown"));
    }

    @Test
    void savedGameIsLoadedWithItsMoves() {
        store.save("id", game);
        assertEquals(Optional.of(game), store.load("id"));
    }

    @Test
    void savingAgainReplacesTheGame() {
        store.save("id", Game.initial());
        store.save("id", game);
        assertEquals(Optional.of(game), store.load("id"));
    }

    @Test
    void resignedGameIsLoadedWithItsResignation() {
        store.save("id", game.resign(Black));
        assertEquals(Optional.of(game.resign(Black)), store.load("id"));
    }

    @Test
    void savedGameIsLoadedByAnotherStore() throws SQLException {
        store.save("id", game);
        assertEquals(Optional.of(game), new PostgresGameStore(database).load("id"));
    }
}
