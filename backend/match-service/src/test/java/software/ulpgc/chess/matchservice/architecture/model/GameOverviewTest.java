package software.ulpgc.chess.matchservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameOverviewTest {
    @Test
    void newGameHasNoMoves() {
        assertFalse(new GameOverview(Color.White, "Ongoing", 0).hasMoves());
    }

    @Test
    void playedGameHasMoves() {
        assertTrue(new GameOverview(Color.Black, "Ongoing", 1).hasMoves());
    }
}
