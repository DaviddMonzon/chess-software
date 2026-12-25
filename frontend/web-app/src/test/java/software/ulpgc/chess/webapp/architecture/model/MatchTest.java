package software.ulpgc.chess.webapp.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchTest {
    private static final Instant CREATED = Instant.parse("2026-12-22T18:30:00Z");
    private final Match waiting = new Match("a10c3e7f-1b2c", "g1", "david_ms", Optional.empty(), CREATED, Optional.empty());
    private final Match playing = new Match("7f3a2c00-9d8e", "g2", "david_ms", Optional.of("ana_tablero"), CREATED, Optional.empty());

    @Test
    void roomIsTheStartOfTheIdInCapitals() {
        assertEquals("A10C3E", waiting.room());
    }

    @Test
    void matchWithoutBlackIsWaiting() {
        assertTrue(waiting.isWaiting());
        assertFalse(playing.isWaiting());
    }

    @Test
    void abortedMatchWithoutBlackIsNotWaiting() {
        Match aborted = new Match("a10c3e", "g1", "david_ms", Optional.empty(), CREATED, Optional.of(MatchResult.Aborted));
        assertFalse(aborted.isWaiting());
        assertTrue(aborted.isFinished());
    }

    @Test
    void colorOfIgnoresCapitals() {
        assertEquals(Optional.of(Color.White), playing.colorOf("David_MS"));
        assertEquals(Optional.of(Color.Black), playing.colorOf("ana_tablero"));
        assertEquals(Optional.empty(), playing.colorOf("lucia_r"));
    }

    @Test
    void rivalIsTheOtherPlayer() {
        assertEquals(Optional.of("ana_tablero"), playing.rivalOf("david_ms"));
        assertEquals(Optional.of("david_ms"), playing.rivalOf("ana_tablero"));
        assertEquals(Optional.empty(), waiting.rivalOf("david_ms"));
    }
}
