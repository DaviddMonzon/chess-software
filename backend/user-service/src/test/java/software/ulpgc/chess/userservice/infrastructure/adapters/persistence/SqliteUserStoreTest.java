package software.ulpgc.chess.userservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SqliteUserStoreTest {
    private final User pat = new User("PatElCartero", "Pat", LocalDate.of(1990, 3, 8), Gender.Male, Optional.empty());
    private final User judit = new User("Judit_P", "Judit", LocalDate.of(1976, 7, 23), Gender.Female, Optional.of("https://example.com/judit.png"));

    @TempDir
    File folder;

    @Test
    void unknownUserIsNotFound() throws SQLException {
        try (SqliteUserStore store = store()) {
            assertEquals(Optional.empty(), store.load("PatElCartero"));
        }
    }

    @Test
    void savedUserWithoutPhotoIsLoaded() throws SQLException {
        try (SqliteUserStore store = store()) {
            store.save(pat);
            assertEquals(Optional.of(pat), store.load("PatElCartero"));
        }
    }

    @Test
    void savedUserWithPhotoIsLoaded() throws SQLException {
        try (SqliteUserStore store = store()) {
            store.save(judit);
            assertEquals(Optional.of(judit), store.load("Judit_P"));
        }
    }

    @Test
    void loadIgnoresCase() throws SQLException {
        try (SqliteUserStore store = store()) {
            store.save(pat);
            assertEquals(Optional.of(pat), store.load("patelcartero"));
        }
    }

    @Test
    void deleteIgnoresCase() throws SQLException {
        try (SqliteUserStore store = store()) {
            store.save(pat);
            store.delete("PATELCARTERO");
            assertEquals(Optional.empty(), store.load("PatElCartero"));
        }
    }

    @Test
    void savedUserSurvivesReopeningTheDatabase() throws SQLException {
        try (SqliteUserStore store = store()) {
            store.save(pat);
        }
        try (SqliteUserStore store = store()) {
            assertEquals(Optional.of(pat), store.load("PatElCartero"));
        }
    }

    private SqliteUserStore store() throws SQLException {
        return new SqliteUserStore(new File(folder, "users.db"));
    }
}
