package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.GameResult;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.GameResult.*;

public class PgnGameTerminationMarkerTest {
    @Test
    void whiteWinIsOneZero() {
        assertEquals("1-0", marker(WhiteWins));
    }

    @Test
    void blackWinIsZeroOne() {
        assertEquals("0-1", marker(BlackWins));
    }

    @Test
    void drawIsHalfAPointEach() {
        assertEquals("1/2-1/2", marker(Draw));
    }

    @Test
    void unfinishedGameIsMarkedWithAsterisk() {
        assertEquals("*", marker(Unfinished));
    }

    private static String marker(GameResult result) {
        return new PgnGameTerminationMarker(Scoresheet.of(List.of(), result)).text();
    }
}
