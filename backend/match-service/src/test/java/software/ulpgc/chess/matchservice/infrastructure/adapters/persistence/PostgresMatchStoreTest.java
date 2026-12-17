package software.ulpgc.chess.matchservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
public class PostgresMatchStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final Match match = Match.of("id", "g1", "alice", Instant.parse("2026-12-03T10:15:30.123Z"));
    private final PGSimpleDataSource database = new PGSimpleDataSource();
    private PostgresMatchStore store;

    @BeforeEach
    void createEmptyStore() throws SQLException {
        database.setURL(POSTGRES.getJdbcUrl());
        database.setUser(POSTGRES.getUsername());
        database.setPassword(POSTGRES.getPassword());
        try (Connection connection = database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS matches");
        }
        store = new PostgresMatchStore(database);
    }

    @Test
    void unknownMatchIsNotFound() {
        assertEquals(Optional.empty(), store.load("unknown"));
    }

    @Test
    void savedMatchAwaitingOpponentIsLoadedWithItsMoment() {
        store.save(match);
        assertEquals(Optional.of(match), store.load("id"));
    }

    @Test
    void savingAgainStoresTheOpponent() {
        store.save(match);
        store.save(match.joinedBy("bob"));
        assertEquals(Optional.of(match.joinedBy("bob")), store.load("id"));
    }

    @Test
    void resultIsStored() {
        store.save(match.joinedBy("bob").finishedWith(GameResult.BlackWins));
        assertEquals(Optional.of(GameResult.BlackWins), store.load("id").orElseThrow().result());
    }

    @Test
    void loadsOnlyMatchesAwaitingOpponent() {
        store.save(match);
        store.save(Match.of("other", "g2", "carol", Instant.parse("2026-12-03T11:00:00Z")).joinedBy("dave"));
        assertEquals(List.of(match), store.loadAwaitingOpponent());
    }

    @Test
    void cancelledMatchIsNotAwaitingOpponent() {
        store.save(match.finishedWith(GameResult.Aborted));
        assertEquals(List.of(), store.loadAwaitingOpponent());
    }

    @Test
    void loadsTheMatchesOfAPlayerWithEitherColorIgnoringCase() {
        store.save(match.joinedBy("bob"));
        store.save(Match.of("other", "g2", "bob", Instant.parse("2026-12-04T10:00:00Z")));
        store.save(Match.of("third", "g3", "carol", Instant.parse("2026-12-05T10:00:00Z")));
        assertEquals(Set.of("id", "other"), store.loadByPlayer("BOB").stream().map(Match::id).collect(Collectors.toSet()));
    }

    @Test
    void savedMatchIsLoadedByAnotherStore() throws SQLException {
        store.save(match);
        assertEquals(Optional.of(match), new PostgresMatchStore(database).load("id"));
    }
}
