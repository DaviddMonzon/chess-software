package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.*;

public class GameStatusTest {
    @Test
    void gameGoesOnWhileThereIsNoResult() {
        assertFalse(Ongoing.isOver());
        assertFalse(Check.isOver());
    }

    @Test
    void everyOtherStatusEndsTheGame() {
        assertTrue(Arrays.stream(values()).filter(status -> status != Ongoing && status != Check).allMatch(GameStatus::isOver));
    }

    @Test
    void resignationDependsOnTheColorThatResigns() {
        assertEquals(WhiteResigned, GameStatus.resignationOf(Color.White));
        assertEquals(BlackResigned, GameStatus.resignationOf(Color.Black));
    }
}
