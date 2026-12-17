package software.ulpgc.chess.userservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Optional;

public class PostgresUserStore implements UserStore {
    private static final String CREATE_COLLATION = "CREATE COLLATION IF NOT EXISTS ignore_case (provider = icu, locale = 'und-u-ks-level2', deterministic = false)";
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS users (
                nickname TEXT COLLATE ignore_case PRIMARY KEY,
                name TEXT NOT NULL,
                birth_date DATE NOT NULL,
                gender TEXT NOT NULL,
                photo_url TEXT
            )
            """;
    private static final String SELECT_BY_NICKNAME = "SELECT nickname, name, birth_date, gender, photo_url FROM users WHERE nickname = ?";
    private static final String UPSERT = """
            INSERT INTO users (nickname, name, birth_date, gender, photo_url)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (nickname) DO UPDATE SET name = excluded.name, birth_date = excluded.birth_date,
                gender = excluded.gender, photo_url = excluded.photo_url
            """;
    private static final String DELETE_BY_NICKNAME = "DELETE FROM users WHERE nickname = ?";

    private final DataSource database;

    public PostgresUserStore(DataSource database) throws SQLException {
        this.database = database;
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_COLLATION);
            statement.execute(CREATE_TABLE);
        }
    }

    @Override
    public Optional<User> load(String nickname) {
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(SELECT_BY_NICKNAME)) {
            statement.setString(1, nickname);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(userFrom(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load user " + nickname, e);
        }
    }

    private User userFrom(ResultSet cursor) throws SQLException {
        return new User(cursor.getString("nickname"), cursor.getString("name"), cursor.getObject("birth_date", LocalDate.class),
                Gender.valueOf(cursor.getString("gender")), Optional.ofNullable(cursor.getString("photo_url")));
    }

    @Override
    public void save(User user) {
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setString(1, user.nickname());
            statement.setString(2, user.name());
            statement.setObject(3, user.birthDate());
            statement.setString(4, user.gender().name());
            statement.setString(5, user.photoUrl().orElse(null));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save user " + user.nickname(), e);
        }
    }

    @Override
    public void delete(String nickname) {
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(DELETE_BY_NICKNAME)) {
            statement.setString(1, nickname);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete user " + nickname, e);
        }
    }
}
