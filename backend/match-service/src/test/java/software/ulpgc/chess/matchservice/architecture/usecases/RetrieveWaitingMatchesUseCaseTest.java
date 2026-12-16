package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RetrieveWaitingMatchesUseCaseTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final RetrieveWaitingMatchesUseCase retrieveWaitingMatches = new RetrieveWaitingMatchesUseCase(store);

    @Test
    void noMatchesMeansAnEmptyList() {
        assertEquals(List.of(), retrieveWaitingMatches.execute());
    }

    @Test
    void returnsOnlyMatchesAwaitingOpponentOldestFirst() {
        Match newer = Match.of("m2", "g2", "carol", Instant.parse("2026-12-05T10:00:00Z"));
        Match older = Match.of("m1", "g1", "alice", Instant.parse("2026-12-03T10:00:00Z"));
        store.save(newer);
        store.save(older);
        store.save(Match.of("m3", "g3", "dave", Instant.parse("2026-12-04T10:00:00Z")).joinedBy("erin"));
        assertEquals(List.of(older, newer), retrieveWaitingMatches.execute());
    }

    @Test
    void cancelledMatchesAreNotWaiting() {
        store.save(Match.of("m1", "g1", "alice", Instant.parse("2026-12-03T10:00:00Z")).finishedWith(GameResult.Aborted));
        assertEquals(List.of(), retrieveWaitingMatches.execute());
    }
}
