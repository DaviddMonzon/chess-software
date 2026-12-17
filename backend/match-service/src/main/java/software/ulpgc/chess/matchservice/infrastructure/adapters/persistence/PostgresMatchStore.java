package software.ulpgc.chess.matchservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresMatchStore implements MatchStore {
    private static final String CREATE_COLLATION = "CREATE COLLATION IF NOT EXISTS ignore_case (provider = icu, locale = 'und-u-ks-level2', deterministic = false)";
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS matches (
                id TEXT PRIMARY KEY,
                game_id TEXT NOT NULL,
                white TEXT COLLATE ignore_case NOT NULL,
                black TEXT COLLATE ignore_case,
                created_at TIMESTAMPTZ NOT NULL,
                result TEXT
            )
            """;
    private static final String SELECT = "SELECT id, game_id, white, black, created_at, result FROM matches";
    private static final String SELECT_BY_ID = SELECT + " WHERE id = ?";
    private static final String SELECT_AWAITING_OPPONENT = SELECT + " WHERE black IS NULL AND result IS NULL";
    private static final String SELECT_BY_PLAYER = SELECT + " WHERE white = ? OR black = ?";
    private static final String UPSERT = """
            INSERT INTO matches (id, game_id, white, black, created_at, result)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET black = excluded.black, result = excluded.result
            """;

    private final DataSource database;

    public PostgresMatchStore(DataSource database) throws SQLException {
        this.database = database;
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_COLLATION);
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
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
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
                Optional.ofNullable(cursor.getString("black")), cursor.getObject("created_at", OffsetDateTime.class).toInstant(),
                Optional.ofNullable(cursor.getString("result")).map(GameResult::valueOf));
    }

    @Override
    public void save(Match match) {
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setString(1, match.id());
            statement.setString(2, match.gameId());
            statement.setString(3, match.white());
            statement.setString(4, match.black().orElse(null));
            statement.setObject(5, match.createdAt().atOffset(ZoneOffset.UTC));
            statement.setString(6, match.result().map(GameResult::name).orElse(null));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save match " + match.id(), e);
        }
    }
}
