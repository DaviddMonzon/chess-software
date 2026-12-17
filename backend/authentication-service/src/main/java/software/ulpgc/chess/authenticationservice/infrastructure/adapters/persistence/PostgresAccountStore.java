package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class PostgresAccountStore implements AccountStore {
    private static final String CREATE_COLLATION = "CREATE COLLATION IF NOT EXISTS ignore_case (provider = icu, locale = 'und-u-ks-level2', deterministic = false)";
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS accounts (
                nickname TEXT COLLATE ignore_case PRIMARY KEY,
                email TEXT COLLATE ignore_case NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                closed BOOLEAN NOT NULL
            )
            """;
    private static final String SELECT_BY_NICKNAME = "SELECT nickname, email, password_hash, closed FROM accounts WHERE nickname = ?";
    private static final String SELECT_BY_EMAIL = "SELECT nickname, email, password_hash, closed FROM accounts WHERE email = ?";
    private static final String INSERT = "INSERT INTO accounts (email, password_hash, closed, nickname) VALUES (?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE accounts SET email = ?, password_hash = ?, closed = ? WHERE nickname = ?";

    private final DataSource database;

    public PostgresAccountStore(DataSource database) throws SQLException {
        this.database = database;
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_COLLATION);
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
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(query)) {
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
        try (Connection connection = database.getConnection(); PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, account.email());
            statement.setString(2, account.passwordHash());
            statement.setBoolean(3, account.closed());
            statement.setString(4, account.nickname());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save account " + account.nickname(), e);
        }
    }
}
