package software.ulpgc.chess.gameservice.infrastructure.adapters.persistence;

import com.google.gson.Gson;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;
import software.ulpgc.chess.gameservice.infrastructure.adapters.dtos.MoveDto;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Optional;

public class SqliteGameStore implements GameStore, AutoCloseable {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS games (
                id TEXT PRIMARY KEY,
                moves TEXT NOT NULL
            )
            """;
    private static final String SELECT_BY_ID = "SELECT moves FROM games WHERE id = ?";
    private static final String UPSERT = """
            INSERT INTO games (id, moves)
            VALUES (?, ?)
            ON CONFLICT(id) DO UPDATE SET moves = excluded.moves
            """;

    private final Connection connection;

    public SqliteGameStore(File file) throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + file.getPath());
        createTable();
    }

    private void createTable() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        }
    }

    @Override
    public Optional<Game> load(String id) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setString(1, id);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(gameFrom(cursor.getString("moves"))) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load game " + id, e);
        }
    }

    @Override
    public void save(String id, Game game) {
        try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setString(1, id);
            statement.setString(2, movesOf(game));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save game " + id, e);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }

    private static String movesOf(Game game) {
        return new Gson().toJson(game.moves().stream().map(MoveDto::of).toList());
    }

    private static Game gameFrom(String moves) {
        return new Game(Arrays.stream(new Gson().fromJson(moves, MoveDto[].class)).map(MoveDto::toMove).toList());
    }
}
