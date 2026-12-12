package software.ulpgc.chess.playerservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.GameResult;
import software.ulpgc.chess.playerservice.architecture.model.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RatedGameTest {
    private final Player magnus = new Player("Magnus", 1200, 1200, 0, 0, 0);
    private final Player hikaru = new Player("Hikaru", 1000, 1000, 0, 0, 0);

    @Test
    void whiteWinUpdatesBothPlayers() {
        RatedGame game = new RatedGame(magnus, hikaru, GameResult.WhiteWins);
        assertEquals(new Player("Magnus", 1210, 1210, 1, 0, 0), game.updatedWhite());
        assertEquals(new Player("Hikaru", 990, 1000, 0, 0, 1), game.updatedBlack());
    }

    @Test
    void blackWinUpdatesBothPlayers() {
        RatedGame game = new RatedGame(magnus, hikaru, GameResult.BlackWins);
        assertEquals(new Player("Magnus", 1170, 1200, 0, 0, 1), game.updatedWhite());
        assertEquals(new Player("Hikaru", 1030, 1030, 1, 0, 0), game.updatedBlack());
    }

    @Test
    void newPlayerGainsMoreThanAnExperiencedPlayerLoses() {
        Player newcomer = new Player("Alireza", 1200, 1200, 0, 0, 0);
        Player veteran = new Player("Levon", 1200, 1200, 10, 10, 10);
        RatedGame game = new RatedGame(newcomer, veteran, GameResult.WhiteWins);
        assertEquals(1220, game.updatedWhite().rating());
        assertEquals(1190, game.updatedBlack().rating());
    }

    @Test
    void drawFavoursTheLowerRatedPlayer() {
        RatedGame game = new RatedGame(magnus, hikaru, GameResult.Draw);
        assertEquals(new Player("Magnus", 1190, 1200, 0, 1, 0), game.updatedWhite());
        assertEquals(new Player("Hikaru", 1010, 1010, 0, 1, 0), game.updatedBlack());
    }
}
