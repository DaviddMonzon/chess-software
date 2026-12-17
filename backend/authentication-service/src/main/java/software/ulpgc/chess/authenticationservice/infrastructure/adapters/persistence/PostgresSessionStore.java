package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

public class PostgresSessionStore implements SessionStore {
    private static final String TOKEN_HASH = "sha256(convert_to(?, 'UTF8'))";
    private static final String CREATE_COLLATION = "CREATE COLLATION IF NOT EXISTS ignore_case (provider = icu, locale = 'und-u-ks-level2', deterministic = false)";
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS sessions (
                token_hash BYTEA PRIMARY KEY,
                nickname TEXT COLLATE ignore_case NOT NULL,
                expires_at TIMESTAMPTZ NOT NULL
            )
            """;
    private static final String SELECT_BY_TOKEN = "SELECT nickname, expires_at FROM sessions WHERE token_hash = " + TOKEN_HASH;
    private static final String DELETE_EXPIRED = "DELETE FROM sessions WHERE expires_at <= now()";
    private static final String UPSERT = "INSERT INTO sessions (token_hash, nickname, expires_at) VALUES (" + TOKEN_HASH + ", ?, ?) "
            + "ON CONFLICT (token_hash) DO UPDATE SET nickname = excluded.nickname, expires_at = excluded.expires_at";
    private static final String DELETE_BY_TOKEN = "DELETE FROM sessions WHERE token_hash = " + TOKEN_HASH;
    private static final String DELETE_BY_NICKNAME = "DELETE FROM sessions WHERE nickname = ?";

    private final DataSource database;

    public PostgresSessionStore(DataSource database) throws SQLException {
        this.database = database;
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_COLLATION);
            statement.execute(CREATE_TABLE);
        }
    }

    @Override
    public Optional<Session> load(String token) {
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(SELECT_BY_TOKEN)) {
            statement.setString(1, token);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(sessionFrom(token, cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load session", e);
        }
    }

    private Session sessionFrom(String token, ResultSet cursor) throws SQLException {
        return new Session(token, cursor.getString("nickname"), cursor.getObject("expires_at", OffsetDateTime.class).toInstant());
    }

    @Override
    public void save(Session session) {
        try (Connection connection = database.getConnection(); Statement cleaning = connection.createStatement(); PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            cleaning.execute(DELETE_EXPIRED);
            statement.setString(1, session.token());
            statement.setString(2, session.nickname());
            statement.setObject(3, session.expiresAt().atOffset(ZoneOffset.UTC));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save session of " + session.nickname(), e);
        }
    }

    @Override
    public void delete(String token) {
        deleteBy(DELETE_BY_TOKEN, token);
    }

    @Override
    public void deleteByNickname(String nickname) {
        deleteBy(DELETE_BY_NICKNAME, nickname);
    }

    private void deleteBy(String query, String value) {
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, value);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete sessions", e);
        }
    }
}
