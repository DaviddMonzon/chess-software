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
                password_hash TEXT NOT NULL,
                closed INTEGER NOT NULL
            )
            """;
    private static final String SELECT_BY_NICKNAME = "SELECT nickname, email, password_hash, closed FROM accounts WHERE nickname = ?";
    private static final String SELECT_BY_EMAIL = "SELECT nickname, email, password_hash, closed FROM accounts WHERE email = ?";
    private static final String INSERT = "INSERT INTO accounts (email, password_hash, closed, nickname) VALUES (?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE accounts SET email = ?, password_hash = ?, closed = ? WHERE nickname = ?";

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
        return new Account(cursor.getString("nickname"), cursor.getString("email"), cursor.getString("password_hash"), cursor.getBoolean("closed"));
    }

    @Override
    public void save(Account account) {
        write(INSERT, account);
    }

    @Override
    public void update(Account account) {
        write(UPDATE, account);
    }

    private void write(String query, Account account) {
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, account.email());
            statement.setString(2, account.passwordHash());
            statement.setBoolean(3, account.closed());
            statement.setString(4, account.nickname());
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
