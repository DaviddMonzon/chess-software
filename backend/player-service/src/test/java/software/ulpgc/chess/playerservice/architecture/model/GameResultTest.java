package software.ulpgc.chess.playerservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameResultTest {
    @Test
    void whiteWinScoresOneForWhiteAndZeroForBlack() {
        assertEquals(1.0, GameResult.WhiteWins.whiteScore());
        assertEquals(0.0, GameResult.WhiteWins.blackScore());
    }

    @Test
    void blackWinScoresZeroForWhiteAndOneForBlack() {
        assertEquals(0.0, GameResult.BlackWins.whiteScore());
        assertEquals(1.0, GameResult.BlackWins.blackScore());
    }

    @Test
    void drawScoresHalfForEach() {
        assertEquals(0.5, GameResult.Draw.whiteScore());
        assertEquals(0.5, GameResult.Draw.blackScore());
    }
}
