package software.ulpgc.chess.matchservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameResultTest {
    @Test
    void checkmatedSideIsTheOneWithTheTurn() {
        assertEquals(Optional.of(GameResult.WhiteWins), GameResult.of(new GameOverview(Color.Black, "Checkmate", 7)));
        assertEquals(Optional.of(GameResult.BlackWins), GameResult.of(new GameOverview(Color.White, "Checkmate", 4)));
    }

    @Test
    void stalemateIsADraw() {
        assertEquals(Optional.of(GameResult.Draw), GameResult.of(new GameOverview(Color.White, "Stalemate", 20)));
    }

    @Test
    void resignationIsWonByTheOpponent() {
        assertEquals(Optional.of(GameResult.BlackWins), GameResult.of(new GameOverview(Color.White, "WhiteResigned", 3)));
        assertEquals(Optional.of(GameResult.WhiteWins), GameResult.of(new GameOverview(Color.White, "BlackResigned", 3)));
    }

    @Test
    void ongoingOrCheckHasNoResult() {
        assertEquals(Optional.empty(), GameResult.of(new GameOverview(Color.White, "Ongoing", 0)));
        assertEquals(Optional.empty(), GameResult.of(new GameOverview(Color.Black, "Check", 5)));
    }

    @Test
    void onlyAbortedGamesAreNotRated() {
        assertTrue(GameResult.WhiteWins.isRated());
        assertTrue(GameResult.Draw.isRated());
        assertFalse(GameResult.Aborted.isRated());
    }
}
