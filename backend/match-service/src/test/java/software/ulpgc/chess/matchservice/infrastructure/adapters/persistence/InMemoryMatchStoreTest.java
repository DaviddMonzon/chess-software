package software.ulpgc.chess.matchservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InMemoryMatchStoreTest {
    private final InMemoryMatchStore store = new InMemoryMatchStore();
    private final Match match = Match.of("m1", "g1", "alice", Instant.parse("2026-12-03T10:00:00Z"));

    @Test
    void loadsASavedMatch() {
        store.save(match);
        assertEquals(Optional.of(match), store.load("m1"));
    }

    @Test
    void loadsOnlyMatchesAwaitingOpponent() {
        store.save(match);
        store.save(Match.of("m2", "g2", "carol", Instant.parse("2026-12-03T10:00:00Z")).joinedBy("dave"));
        assertEquals(List.of(match), store.loadAwaitingOpponent());
    }

    @Test
    void cancelledMatchIsNotAwaitingOpponent() {
        store.save(match.finishedWith(GameResult.Aborted));
        assertEquals(List.of(), store.loadAwaitingOpponent());
    }

    @Test
    void loadsTheMatchesOfAPlayer() {
        store.save(match.joinedBy("bob"));
        store.save(Match.of("m2", "g2", "carol", Instant.parse("2026-12-03T10:00:00Z")));
        assertEquals(List.of(match.joinedBy("bob")), store.loadByPlayer("bob"));
    }
}
