package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class SqliteAccountStore implements AccountStore, AutoCloseable {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS accounts (
                nickname TEXT PRIMARY KEY COLLATE NOCASE,
                email TEXT NOT NULL UNIQUE COLLATE NOCASE,
                password_hash TEXT NOT NULL
            )
            """;
    private static final String SELECT_BY_NICKNAME = "SELECT nickname, email, password_hash FROM accounts WHERE nickname = ?";
    private static final String SELECT_BY_EMAIL = "SELECT nickname, email, password_hash FROM accounts WHERE email = ?";
    private static final String INSERT = "INSERT INTO accounts (nickname, email, password_hash) VALUES (?, ?, ?)";

    private final Connection connection;

    public SqliteAccountStore(File file) throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + file.getPath());
        createTable();
    }

    private void createTable() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        }
    }

    @Override
    public Optional<Account> loadByNickname(String nickname) {
        return loadBy(SELECT_BY_NICKNAME, nickname);
    }

    @Override
    public Optional<Account> loadByEmail(String email) {
        return loadBy(SELECT_BY_EMAIL, email);
    }

    private Optional<Account> loadBy(String query, String value) {
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, value);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(accountFrom(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load account " + value, e);
        }
    }

    private Account accountFrom(ResultSet cursor) throws SQLException {
        return new Account(cursor.getString("nickname"), cursor.getString("email"), cursor.getString("password_hash"));
    }

    @Override
    public void save(Account account) {
        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, account.nickname());
            statement.setString(2, account.email());
            statement.setString(3, account.passwordHash());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save account " + account.nickname(), e);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
