package software.ulpgc.chess.matchservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameOverviewTest {
    @Test
    void newGameHasNoMoves() {
        assertFalse(new GameOverview(Color.White, 0, Optional.empty()).hasMoves());
    }

    @Test
    void playedGameHasMoves() {
        assertTrue(new GameOverview(Color.Black, 1, Optional.empty()).hasMoves());
    }
}
