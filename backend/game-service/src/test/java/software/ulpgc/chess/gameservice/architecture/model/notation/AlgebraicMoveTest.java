package software.ulpgc.chess.gameservice.architecture.model.notation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AlgebraicMoveTest {
    @Test
    void keepsTheMoveInAlgebraicNotation() {
        assertEquals("Nf3", new AlgebraicMove("Nf3").value());
    }

    @Test
    void movesWithTheSameNotationAreEqual() {
        assertEquals(new AlgebraicMove("e4"), new AlgebraicMove("e4"));
    }

    @Test
    void emptyNotationIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new AlgebraicMove(" "));
    }
}
