package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;

public class ColorTest {
    @Test
    void oppositeOfWhiteIsBlack() {
        assertEquals(Black, White.opposite());
    }

    @Test
    void oppositeOfBlackIsWhite() {
        assertEquals(White, Black.opposite());
    }
}
