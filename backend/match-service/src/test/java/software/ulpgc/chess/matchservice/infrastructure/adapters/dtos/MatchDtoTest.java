package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MatchDtoTest {
    private final Match match = Match.of("m1", "g1", "alice", Instant.parse("2026-12-03T10:00:00Z"));

    @Test
    void matchAwaitingOpponentHasNoBlack() {
        assertEquals(new MatchDto("m1", "g1", "alice", null, "2026-12-03T10:00:00Z", null), MatchDto.of(match));
    }

    @Test
    void joinedMatchHasBlack() {
        assertEquals(new MatchDto("m1", "g1", "alice", "bob", "2026-12-03T10:00:00Z", null), MatchDto.of(match.joinedBy("bob")));
    }

    @Test
    void finishedMatchHasItsResult() {
        assertEquals("BlackWins", MatchDto.of(match.joinedBy("bob").finishedWith(GameResult.BlackWins)).result());
    }
}
