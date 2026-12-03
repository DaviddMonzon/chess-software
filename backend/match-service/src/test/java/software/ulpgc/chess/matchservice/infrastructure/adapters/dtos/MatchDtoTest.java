package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MatchDtoTest {
    private final Match match = new Match("m1", "g1", "alice", Optional.empty(), LocalDate.of(2026, 12, 3));

    @Test
    void matchAwaitingOpponentHasNoBlack() {
        assertEquals(new MatchDto("m1", "g1", "alice", null, "2026-12-03"), MatchDto.of(match));
    }

    @Test
    void joinedMatchHasBlack() {
        assertEquals(new MatchDto("m1", "g1", "alice", "bob", "2026-12-03"), MatchDto.of(match.joinedBy("bob")));
    }
}
