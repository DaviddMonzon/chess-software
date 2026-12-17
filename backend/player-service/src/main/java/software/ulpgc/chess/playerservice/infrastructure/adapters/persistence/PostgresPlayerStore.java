package software.ulpgc.chess.playerservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresPlayerStore implements PlayerStore {
    private static final String CREATE_COLLATION = "CREATE COLLATION IF NOT EXISTS ignore_case (provider = icu, locale = 'und-u-ks-level2', deterministic = false)";
    private static final String CREATE_PLAYERS_TABLE = """
            CREATE TABLE IF NOT EXISTS players (
                nickname TEXT COLLATE ignore_case PRIMARY KEY,
                rating INTEGER NOT NULL,
                peak_rating INTEGER NOT NULL,
                wins INTEGER NOT NULL,
                draws INTEGER NOT NULL,
                losses INTEGER NOT NULL
            )
            """;
    private static final String CREATE_RESULTS_TABLE = "CREATE TABLE IF NOT EXISTS results (match_id TEXT PRIMARY KEY)";
    private static final String SELECT_BY_NICKNAME = "SELECT nickname, rating, peak_rating, wins, draws, losses FROM players WHERE nickname = ?";
    private static final String SELECT_ALL = "SELECT nickname, rating, peak_rating, wins, draws, losses FROM players";
    private static final String UPSERT = """
            INSERT INTO players (nickname, rating, peak_rating, wins, draws, losses)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (nickname) DO UPDATE SET rating = excluded.rating, peak_rating = excluded.peak_rating,
                wins = excluded.wins, draws = excluded.draws, losses = excluded.losses
            """;
    private static final String SELECT_RESULT = "SELECT 1 FROM results WHERE match_id = ?";
    private static final String INSERT_RESULT = "INSERT INTO results (match_id) VALUES (?)";

    private final DataSource database;

    public PostgresPlayerStore(DataSource database) throws SQLException {
        this.database = database;
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_COLLATION);
            statement.execute(CREATE_PLAYERS_TABLE);
            statement.execute(CREATE_RESULTS_TABLE);
        }
    }

    @Override
    public Optional<Player> load(String nickname) {
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(SELECT_BY_NICKNAME)) {
            statement.setString(1, nickname);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(playerFrom(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load player " + nickname, e);
        }
    }

    @Override
    public List<Player> loadAll() {
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(SELECT_ALL); ResultSet cursor = statement.executeQuery()) {
            List<Player> players = new ArrayList<>();
            while (cursor.next()) players.add(playerFrom(cursor));
            return players;
        } catch (SQLException e) {
            throw new RuntimeException("Could not load players", e);
        }
    }

    private Player playerFrom(ResultSet cursor) throws SQLException {
        return new Player(cursor.getString("nickname"), cursor.getInt("rating"), cursor.getInt("peak_rating"),
                cursor.getInt("wins"), cursor.getInt("draws"), cursor.getInt("losses"));
    }

    @Override
    public void save(Player player) {
        try (Connection connection = database.getConnection()) {
            write(connection, player);
        } catch (SQLException e) {
            throw new RuntimeException("Could not save player " + player.nickname(), e);
        }
    }

    private void write(Connection connection, Player player) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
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
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(SELECT_RESULT)) {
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
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            writeResult(connection, matchId, white, black);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Could not record match " + matchId, e);
        }
    }

    private void writeResult(Connection connection, String matchId, Player white, Player black) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_RESULT)) {
            statement.setString(1, matchId);
            statement.executeUpdate();
        }
        write(connection, white);
        write(connection, black);
    }
}
