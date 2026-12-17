package software.ulpgc.chess.matchservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MatchTest {
    private final Match match = Match.of("m1", "g1", "alice", Instant.parse("2026-12-03T10:00:00Z"));

    @Test
    void newMatchIsAwaitingOpponent() {
        assertTrue(match.isAwaitingOpponent());
    }

    @Test
    void onlyAJoinedMatchWithoutResultIsInProgress() {
        assertFalse(match.isInProgress());
        assertTrue(match.joinedBy("bob").isInProgress());
        assertFalse(match.joinedBy("bob").finishedWith(GameResult.Draw).isInProgress());
    }

    @Test
    void joinedByFillsBlack() {
        assertEquals(Optional.of("bob"), match.joinedBy("bob").black());
    }

    @Test
    void joinedMatchIsNotAwaitingOpponent() {
        assertFalse(match.joinedBy("bob").isAwaitingOpponent());
    }

    @Test
    void joinedByDoesNotChangeTheOriginalMatch() {
        match.joinedBy("bob");
        assertTrue(match.isAwaitingOpponent());
    }

    @Test
    void cannotJoinAMatchThatAlreadyHasAnOpponent() {
        assertThrows(IllegalStateException.class, () -> match.joinedBy("bob").joinedBy("carol"));
    }

    @Test
    void cannotJoinYourOwnMatch() {
        assertThrows(IllegalArgumentException.class, () -> match.joinedBy("alice"));
    }

    @Test
    void newMatchIsNotFinished() {
        assertFalse(match.isFinished());
    }

    @Test
    void finishedWithStoresTheResult() {
        assertEquals(Optional.of(GameResult.Draw), match.joinedBy("bob").finishedWith(GameResult.Draw).result());
    }

    @Test
    void matchWithAResultIsFinished() {
        assertTrue(match.joinedBy("bob").finishedWith(GameResult.WhiteWins).isFinished());
    }

    @Test
    void whitePlaysWhite() {
        assertEquals(Optional.of(Color.White), match.colorOf("alice"));
    }

    @Test
    void blackPlaysBlack() {
        assertEquals(Optional.of(Color.Black), match.joinedBy("bob").colorOf("bob"));
    }

    @Test
    void outsiderHasNoColor() {
        assertEquals(Optional.empty(), match.joinedBy("bob").colorOf("carol"));
    }
}
