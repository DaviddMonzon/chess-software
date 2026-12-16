package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.time.LocalDate;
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
        Match newer = Match.of("m2", "g2", "carol", LocalDate.of(2026, 12, 5));
        Match older = Match.of("m1", "g1", "alice", LocalDate.of(2026, 12, 3));
        store.save(newer);
        store.save(older);
        store.save(Match.of("m3", "g3", "dave", LocalDate.of(2026, 12, 4)).joinedBy("erin"));
        assertEquals(List.of(older, newer), retrieveWaitingMatches.execute());
    }

    @Test
    void cancelledMatchesAreNotWaiting() {
        store.save(Match.of("m1", "g1", "alice", LocalDate.of(2026, 12, 3)).finishedWith(GameResult.Aborted));
        assertEquals(List.of(), retrieveWaitingMatches.execute());
    }
}
