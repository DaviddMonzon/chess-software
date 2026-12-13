package software.ulpgc.chess.matchservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteMatchStore implements MatchStore, AutoCloseable {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS matches (
                id TEXT PRIMARY KEY,
                game_id TEXT NOT NULL,
                white TEXT NOT NULL,
                black TEXT,
                date TEXT NOT NULL,
                result TEXT
            )
            """;
    private static final String SELECT = "SELECT id, game_id, white, black, date, result FROM matches";
    private static final String SELECT_BY_ID = SELECT + " WHERE id = ?";
    private static final String SELECT_AWAITING_OPPONENT = SELECT + " WHERE black IS NULL";
    private static final String SELECT_BY_PLAYER = SELECT + " WHERE white = ? OR black = ?";
    private static final String UPSERT = """
            INSERT INTO matches (id, game_id, white, black, date, result)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET black = excluded.black, result = excluded.result
            """;

    private final Connection connection;

    public SqliteMatchStore(File file) throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + file.getPath());
        createTable();
    }

    private void createTable() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        }
    }

    @Override
    public Optional<Match> load(String id) {
        return query(SELECT_BY_ID, id).stream().findFirst();
    }

    @Override
    public List<Match> loadAwaitingOpponent() {
        return query(SELECT_AWAITING_OPPONENT);
    }

    @Override
    public List<Match> loadByPlayer(String player) {
        return query(SELECT_BY_PLAYER, player, player);
    }

    private List<Match> query(String sql, String... values) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) statement.setString(i + 1, values[i]);
            return matchesFrom(statement.executeQuery());
        } catch (SQLException e) {
            throw new RuntimeException("Could not load matches", e);
        }
    }

    private List<Match> matchesFrom(ResultSet cursor) throws SQLException {
        try (cursor) {
            List<Match> matches = new ArrayList<>();
            while (cursor.next()) matches.add(matchFrom(cursor));
            return matches;
        }
    }

    private Match matchFrom(ResultSet cursor) throws SQLException {
        return new Match(cursor.getString("id"), cursor.getString("game_id"), cursor.getString("white"),
                Optional.ofNullable(cursor.getString("black")), LocalDate.parse(cursor.getString("date")),
                Optional.ofNullable(cursor.getString("result")).map(GameResult::valueOf));
    }

    @Override
    public void save(Match match) {
        try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setString(1, match.id());
            statement.setString(2, match.gameId());
            statement.setString(3, match.white());
            statement.setString(4, match.black().orElse(null));
            statement.setString(5, match.date().toString());
            statement.setString(6, match.result().map(GameResult::name).orElse(null));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save match " + match.id(), e);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
