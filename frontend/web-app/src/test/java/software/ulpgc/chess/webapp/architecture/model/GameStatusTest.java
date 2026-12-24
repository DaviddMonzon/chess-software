package software.ulpgc.chess.webapp.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStatusTest {
    @Test
    void ongoingAndCheckAreNotOver() {
        assertFalse(GameStatus.Ongoing.isOver());
        assertFalse(GameStatus.Check.isOver());
    }

    @Test
    void mateDrawsAndResignationsAreOver() {
        assertTrue(GameStatus.Checkmate.isOver());
        assertTrue(GameStatus.Stalemate.isOver());
        assertTrue(GameStatus.SeventyFiveMoveRule.isOver());
        assertTrue(GameStatus.BlackResigned.isOver());
    }
}
