package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RetrieveMatchHistoryUseCaseTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final RetrieveMatchHistoryUseCase retrieveMatchHistory = new RetrieveMatchHistoryUseCase(store);

    @Test
    void playerWithoutMatchesHasAnEmptyHistory() {
        assertEquals(List.of(), retrieveMatchHistory.execute("alice"));
    }

    @Test
    void historyHasTheMatchesOfThePlayerWithEitherColorNewestFirst() {
        Match asWhite = Match.of("m1", "g1", "alice", Instant.parse("2026-12-03T10:00:00Z")).joinedBy("bob").finishedWith(GameResult.WhiteWins);
        Match asBlack = Match.of("m2", "g2", "carol", Instant.parse("2026-12-05T10:00:00Z")).joinedBy("alice");
        store.save(asWhite);
        store.save(asBlack);
        store.save(Match.of("m3", "g3", "dave", Instant.parse("2026-12-04T10:00:00Z")).joinedBy("erin"));
        assertEquals(List.of(asBlack, asWhite), retrieveMatchHistory.execute("alice"));
    }

    @Test
    void matchesOfTheSameDayAreNewestFirst() {
        Match morning = Match.of("m1", "g1", "alice", Instant.parse("2026-12-03T09:00:00Z"));
        Match evening = Match.of("m2", "g2", "alice", Instant.parse("2026-12-03T20:00:00Z"));
        store.save(evening);
        store.save(morning);
        assertEquals(List.of(evening, morning), retrieveMatchHistory.execute("alice"));
    }
}
