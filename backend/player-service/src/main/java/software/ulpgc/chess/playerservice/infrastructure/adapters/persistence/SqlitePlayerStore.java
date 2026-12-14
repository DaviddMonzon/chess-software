package software.ulpgc.chess.playerservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class SqlitePlayerStore implements PlayerStore, AutoCloseable {
    private static final String CREATE_PLAYERS_TABLE = """
            CREATE TABLE IF NOT EXISTS players (
                nickname TEXT PRIMARY KEY COLLATE NOCASE,
                rating INTEGER NOT NULL,
                peak_rating INTEGER NOT NULL,
                wins INTEGER NOT NULL,
                draws INTEGER NOT NULL,
                losses INTEGER NOT NULL
            )
            """;
    private static final String CREATE_RESULTS_TABLE = "CREATE TABLE IF NOT EXISTS results (match_id TEXT PRIMARY KEY)";
    private static final String SELECT_BY_NICKNAME = "SELECT nickname, rating, peak_rating, wins, draws, losses FROM players WHERE nickname = ?";
    private static final String INSERT_OR_REPLACE = "INSERT OR REPLACE INTO players (nickname, rating, peak_rating, wins, draws, losses) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_RESULT = "SELECT 1 FROM results WHERE match_id = ?";
    private static final String INSERT_RESULT = "INSERT INTO results (match_id) VALUES (?)";

    private final Connection connection;

    public SqlitePlayerStore(File file) throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + file.getPath());
        createTables();
    }

    private void createTables() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_PLAYERS_TABLE);
            statement.execute(CREATE_RESULTS_TABLE);
        }
    }

    @Override
    public Optional<Player> load(String nickname) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_NICKNAME)) {
            statement.setString(1, nickname);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(playerFrom(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load player " + nickname, e);
        }
    }

    private Player playerFrom(ResultSet cursor) throws SQLException {
        return new Player(cursor.getString("nickname"), cursor.getInt("rating"), cursor.getInt("peak_rating"),
                cursor.getInt("wins"), cursor.getInt("draws"), cursor.getInt("losses"));
    }

    @Override
    public void save(Player player) {
        try {
            write(player);
        } catch (SQLException e) {
            throw new RuntimeException("Could not save player " + player.nickname(), e);
        }
    }

    private void write(Player player) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_OR_REPLACE)) {
            statement.setString(1, player.nickname());
            statement.setInt(2, player.rating());
            statement.setInt(3, player.peakRating());
            statement.setInt(4, player.wins());
            statement.setInt(5, player.draws());
            statement.setInt(6, player.losses());
            statement.executeUpdate();
        }
    }

    @Override
    public boolean isRecorded(String matchId) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_RESULT)) {
            statement.setString(1, matchId);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not check match " + matchId, e);
        }
    }

    @Override
    public void record(String matchId, Player white, Player black) {
        try {
            connection.setAutoCommit(false);
            writeResult(matchId, white, black);
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException("Could not record match " + matchId, e);
        } finally {
            enableAutoCommit();
        }
    }

    private void writeResult(String matchId, Player white, Player black) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_RESULT)) {
            statement.setString(1, matchId);
            statement.executeUpdate();
        }
        write(white);
        write(black);
    }

    private void rollback() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException("Could not roll back", e);
        }
    }

    private void enableAutoCommit() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException("Could not restore auto-commit", e);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
