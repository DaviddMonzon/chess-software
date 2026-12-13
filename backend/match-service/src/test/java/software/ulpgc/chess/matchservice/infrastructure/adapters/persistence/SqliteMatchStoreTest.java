package software.ulpgc.chess.matchservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SqliteMatchStoreTest {
    private final Match match = Match.of("id", "g1", "alice", LocalDate.of(2026, 12, 3));

    @TempDir
    File folder;

    @Test
    void unknownMatchIsNotFound() throws SQLException {
        try (SqliteMatchStore store = store()) {
            assertEquals(Optional.empty(), store.load("unknown"));
        }
    }

    @Test
    void savedMatchAwaitingOpponentIsLoaded() throws SQLException {
        try (SqliteMatchStore store = store()) {
            store.save(match);
            assertEquals(Optional.of(match), store.load("id"));
        }
    }

    @Test
    void savingAgainStoresTheOpponent() throws SQLException {
        try (SqliteMatchStore store = store()) {
            store.save(match);
            store.save(match.joinedBy("bob"));
            assertEquals(Optional.of(match.joinedBy("bob")), store.load("id"));
        }
    }

    @Test
    void resultIsStored() throws SQLException {
        try (SqliteMatchStore store = store()) {
            store.save(match.joinedBy("bob").finishedWith(GameResult.BlackWins));
            assertEquals(Optional.of(GameResult.BlackWins), store.load("id").orElseThrow().result());
        }
    }

    @Test
    void loadsOnlyMatchesAwaitingOpponent() throws SQLException {
        try (SqliteMatchStore store = store()) {
            store.save(match);
            store.save(Match.of("other", "g2", "carol", LocalDate.of(2026, 12, 3)).joinedBy("dave"));
            assertEquals(List.of(match), store.loadAwaitingOpponent());
        }
    }

    @Test
    void loadsTheMatchesOfAPlayerWithEitherColor() throws SQLException {
        try (SqliteMatchStore store = store()) {
            store.save(match.joinedBy("bob"));
            store.save(Match.of("other", "g2", "bob", LocalDate.of(2026, 12, 4)));
            store.save(Match.of("third", "g3", "carol", LocalDate.of(2026, 12, 5)));
            assertEquals(Set.of("id", "other"), store.loadByPlayer("bob").stream().map(Match::id).collect(Collectors.toSet()));
        }
    }

    @Test
    void savedMatchSurvivesReopeningTheDatabase() throws SQLException {
        try (SqliteMatchStore store = store()) {
            store.save(match);
        }
        try (SqliteMatchStore store = store()) {
            assertEquals(Optional.of(match), store.load("id"));
        }
    }

    private SqliteMatchStore store() throws SQLException {
        return new SqliteMatchStore(new File(folder, "matches.db"));
    }
}
