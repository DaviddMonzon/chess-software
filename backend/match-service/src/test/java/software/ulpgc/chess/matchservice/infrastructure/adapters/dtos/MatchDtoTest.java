package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MatchDtoTest {
    private final Match match = Match.of("m1", "g1", "alice", LocalDate.of(2026, 12, 3));

    @Test
    void matchAwaitingOpponentHasNoBlack() {
        assertEquals(new MatchDto("m1", "g1", "alice", null, "2026-12-03", null), MatchDto.of(match));
    }

    @Test
    void joinedMatchHasBlack() {
        assertEquals(new MatchDto("m1", "g1", "alice", "bob", "2026-12-03", null), MatchDto.of(match.joinedBy("bob")));
    }

    @Test
    void finishedMatchHasItsResult() {
        assertEquals("BlackWins", MatchDto.of(match.joinedBy("bob").finishedWith(GameResult.BlackWins)).result());
    }
}
