package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MoveTest {
    @Test
    void ofReadsOriginAndDestinationSquares() {
        assertEquals(new Move(Square.at("e2"), Square.at("e4")), Move.of("e2", "e4"));
    }

    @Test
    void ofRejectsAnInvalidSquare() {
        assertThrows(IllegalArgumentException.class, () -> Move.of("e2", "e9"));
    }
}
