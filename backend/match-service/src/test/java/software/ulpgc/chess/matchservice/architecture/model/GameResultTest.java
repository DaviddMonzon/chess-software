package software.ulpgc.chess.matchservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameResultTest {
    @Test
    void checkmateIsWonByTheMover() {
        assertEquals(Optional.of(GameResult.WhiteWins), GameResult.afterMove("Checkmate", Color.White));
        assertEquals(Optional.of(GameResult.BlackWins), GameResult.afterMove("Checkmate", Color.Black));
    }

    @Test
    void stalemateIsADraw() {
        assertEquals(Optional.of(GameResult.Draw), GameResult.afterMove("Stalemate", Color.White));
    }

    @Test
    void ongoingOrCheckHasNoResult() {
        assertEquals(Optional.empty(), GameResult.afterMove("Ongoing", Color.White));
        assertEquals(Optional.empty(), GameResult.afterMove("Check", Color.Black));
    }

    @Test
    void resignationIsWonByTheOpponent() {
        assertEquals(GameResult.BlackWins, GameResult.resignationOf(Color.White));
        assertEquals(GameResult.WhiteWins, GameResult.resignationOf(Color.Black));
    }
}
