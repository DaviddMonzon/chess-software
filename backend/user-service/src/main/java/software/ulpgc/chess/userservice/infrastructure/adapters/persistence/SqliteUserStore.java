package software.ulpgc.chess.userservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Optional;

public class SqliteUserStore implements UserStore, AutoCloseable {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS users (
                nickname TEXT PRIMARY KEY COLLATE NOCASE,
                name TEXT NOT NULL,
                birth_date TEXT NOT NULL,
                gender TEXT NOT NULL,
                photo_url TEXT
            )
            """;
    private static final String SELECT_BY_NICKNAME = "SELECT nickname, name, birth_date, gender, photo_url FROM users WHERE nickname = ?";
    private static final String INSERT_OR_REPLACE = "INSERT OR REPLACE INTO users (nickname, name, birth_date, gender, photo_url) VALUES (?, ?, ?, ?, ?)";
    private static final String DELETE_BY_NICKNAME = "DELETE FROM users WHERE nickname = ?";

    private final Connection connection;

    public SqliteUserStore(File file) throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + file.getPath());
        createTable();
    }

    private void createTable() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        }
    }

    @Override
    public Optional<User> load(String nickname) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_NICKNAME)) {
            statement.setString(1, nickname);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(userFrom(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load user " + nickname, e);
        }
    }

    private User userFrom(ResultSet cursor) throws SQLException {
        return new User(cursor.getString("nickname"), cursor.getString("name"), LocalDate.parse(cursor.getString("birth_date")),
                Gender.valueOf(cursor.getString("gender")), Optional.ofNullable(cursor.getString("photo_url")));
    }

    @Override
    public void save(User user) {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_OR_REPLACE)) {
            statement.setString(1, user.nickname());
            statement.setString(2, user.name());
            statement.setString(3, user.birthDate().toString());
            statement.setString(4, user.gender().name());
            statement.setString(5, user.photoUrl().orElse(null));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save user " + user.nickname(), e);
        }
    }

    @Override
    public void delete(String nickname) {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_BY_NICKNAME)) {
            statement.setString(1, nickname);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete user " + nickname, e);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
