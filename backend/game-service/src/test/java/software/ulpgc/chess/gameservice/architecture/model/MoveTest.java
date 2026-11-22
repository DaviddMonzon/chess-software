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

    @Test
    void fileOffsetIsPositiveTowardsTheHFile() {
        assertEquals(2, Move.of("c1", "e3").fileOffset());
    }

    @Test
    void fileOffsetIsNegativeTowardsTheAFile() {
        assertEquals(-2, Move.of("e3", "c1").fileOffset());
    }

    @Test
    void rankOffsetIsPositiveTowardsTheEighthRank() {
        assertEquals(2, Move.of("e2", "e4").rankOffset());
    }

    @Test
    void rankOffsetIsNegativeTowardsTheFirstRank() {
        assertEquals(-2, Move.of("e7", "e5").rankOffset());
    }
}
