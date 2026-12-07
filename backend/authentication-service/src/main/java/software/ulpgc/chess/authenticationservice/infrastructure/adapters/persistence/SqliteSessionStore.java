package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.Optional;

public class SqliteSessionStore implements SessionStore, AutoCloseable {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS sessions (
                token TEXT PRIMARY KEY,
                nickname TEXT NOT NULL,
                expires_at TEXT NOT NULL
            )
            """;
    private static final String SELECT_BY_TOKEN = "SELECT token, nickname, expires_at FROM sessions WHERE token = ?";
    private static final String INSERT_OR_REPLACE = "INSERT OR REPLACE INTO sessions (token, nickname, expires_at) VALUES (?, ?, ?)";
    private static final String DELETE_BY_TOKEN = "DELETE FROM sessions WHERE token = ?";

    private final Connection connection;

    public SqliteSessionStore(File file) throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + file.getPath());
        createTable();
    }

    private void createTable() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        }
    }

    @Override
    public Optional<Session> load(String token) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_TOKEN)) {
            statement.setString(1, token);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(sessionFrom(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load session", e);
        }
    }

    private Session sessionFrom(ResultSet cursor) throws SQLException {
        return new Session(cursor.getString("token"), cursor.getString("nickname"), Instant.parse(cursor.getString("expires_at")));
    }

    @Override
    public void save(Session session) {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_OR_REPLACE)) {
            statement.setString(1, session.token());
            statement.setString(2, session.nickname());
            statement.setString(3, session.expiresAt().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save session of " + session.nickname(), e);
        }
    }

    @Override
    public void delete(String token) {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_BY_TOKEN)) {
            statement.setString(1, token);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete session", e);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
