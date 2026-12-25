package software.ulpgc.chess.webapp.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OutcomeTest {
    private static Match matchWith(MatchResult result) {
        return new Match("m1", "g1", "david_ms", Optional.of("ana_tablero"), Instant.EPOCH, Optional.ofNullable(result));
    }

    @Test
    void winnerWonAndRivalLost() {
        assertEquals(Outcome.Won, Outcome.of(matchWith(MatchResult.BlackWins), "ana_tablero"));
        assertEquals(Outcome.Lost, Outcome.of(matchWith(MatchResult.BlackWins), "david_ms"));
    }

    @Test
    void drawAndAbortedAreTheSameForBoth() {
        assertEquals(Outcome.Drawn, Outcome.of(matchWith(MatchResult.Draw), "david_ms"));
        assertEquals(Outcome.Aborted, Outcome.of(matchWith(MatchResult.Aborted), "ana_tablero"));
    }

    @Test
    void unfinishedMatchIsOngoingOrWaiting() {
        assertEquals(Outcome.Ongoing, Outcome.of(matchWith(null), "david_ms"));
        assertEquals(Outcome.Waiting, Outcome.of(new Match("m1", "g1", "david_ms", Optional.empty(), Instant.EPOCH, Optional.empty()), "david_ms"));
    }
}
