package software.ulpgc.chess.playerservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.chess.playerservice.architecture.model.Player;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
public class PostgresPlayerStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final Player magnus = new Player("Magnus", 1210, 1250, 3, 2, 1);
    private final Player hikaru = new Player("Hikaru", 1190, 1200, 2, 2, 2);
    private final PGSimpleDataSource database = new PGSimpleDataSource();
    private PostgresPlayerStore store;

    @BeforeEach
    void createEmptyStore() throws SQLException {
        database.setURL(POSTGRES.getJdbcUrl());
        database.setUser(POSTGRES.getUsername());
        database.setPassword(POSTGRES.getPassword());
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS players, results");
        }
        store = new PostgresPlayerStore(database);
    }

    @Test
    void unknownPlayerIsNotFound() {
        assertEquals(Optional.empty(), store.load("Magnus"));
    }

    @Test
    void allPlayersAreLoaded() {
        store.save(magnus);
        store.save(hikaru);
        assertEquals(Set.of(magnus, hikaru), Set.copyOf(store.loadAll()));
    }

    @Test
    void savedPlayerIsLoaded() {
        store.save(magnus);
        assertEquals(Optional.of(magnus), store.load("Magnus"));
    }

    @Test
    void loadIgnoresCase() {
        store.save(magnus);
        assertEquals(Optional.of(magnus), store.load("MAGNUS"));
    }

    @Test
    void savingAgainReplacesThePlayer() {
        store.save(magnus);
        Player updated = new Player("Magnus", 1220, 1250, 4, 2, 1);
        store.save(updated);
        assertEquals(Optional.of(updated), store.load("Magnus"));
    }

    @Test
    void savedPlayerIsLoadedByAnotherStore() throws SQLException {
        store.save(magnus);
        assertEquals(Optional.of(magnus), new PostgresPlayerStore(database).load("Magnus"));
    }

    @Test
    void unknownMatchIsNotRecorded() {
        assertFalse(store.isRecorded("match-1"));
    }

    @Test
    void recordedMatchSavesBothPlayers() {
        store.record("match-1", magnus, hikaru);
        assertTrue(store.isRecorded("match-1"));
        assertEquals(Optional.of(magnus), store.load("Magnus"));
        assertEquals(Optional.of(hikaru), store.load("Hikaru"));
    }

    @Test
    void repeatedMatchChangesNoPlayer() {
        store.record("match-1", magnus, hikaru);
        Player updated = new Player("Magnus", 1220, 1250, 4, 2, 1);
        assertThrows(RuntimeException.class, () -> store.record("match-1", updated, hikaru));
        assertEquals(Optional.of(magnus), store.load("Magnus"));
    }

    @Test
    void recordedMatchIsSeenByAnotherStore() throws SQLException {
        store.record("match-1", magnus, hikaru);
        assertTrue(new PostgresPlayerStore(database).isRecorded("match-1"));
    }
}
