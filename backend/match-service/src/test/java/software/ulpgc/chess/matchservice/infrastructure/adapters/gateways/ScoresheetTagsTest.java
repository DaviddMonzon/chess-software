package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ScoresheetTagsTest {
    private final Match waiting = Match.of("m1", "g1", "alice", Instant.parse("2026-12-03T23:30:00Z"));

    @Test
    void matchWithBothPlayersHasWhiteBlackAndDate() {
        assertEquals("white=alice&black=bob&date=2026-12-03", new ScoresheetTags(waiting.joinedBy("bob")).query());
    }

    @Test
    void matchAwaitingOpponentHasNoBlack() {
        assertEquals("white=alice&date=2026-12-03", new ScoresheetTags(waiting).query());
    }

    @Test
    void dateIsTakenInUtc() {
        assertEquals("white=alice&date=2026-12-04", new ScoresheetTags(Match.of("m1", "g1", "alice", Instant.parse("2026-12-04T00:30:00Z"))).query());
    }
}
