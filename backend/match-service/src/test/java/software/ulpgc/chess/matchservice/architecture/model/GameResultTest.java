package software.ulpgc.chess.matchservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameResultTest {
    @Test
    void onlyAbortedGamesAreNotRated() {
        assertTrue(GameResult.WhiteWins.isRated());
        assertTrue(GameResult.Draw.isRated());
        assertFalse(GameResult.Aborted.isRated());
    }
}
