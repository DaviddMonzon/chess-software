package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoveValidatorTest {
    private final MoveValidator validator = new MoveValidator(Position.initial());

    @Test
    void acceptsAMoveThatEveryRuleAllows() {
        assertTrue(validator.isLegal(Move.of("e2", "e4")));
    }

    @Test
    void rejectsAMoveThatBreaksTheTurnRule() {
        assertFalse(validator.isLegal(Move.of("e7", "e5")));
    }

    @Test
    void rejectsAMoveThatBreaksTheCaptureRule() {
        assertFalse(validator.isLegal(Move.of("d1", "d2")));
    }

    @Test
    void rejectsAMoveThatBreaksTheMovingPieceRule() {
        assertFalse(validator.isLegal(Move.of("g1", "g3")));
    }

    @Test
    void allowsAKnightToJumpOverPieces() {
        assertTrue(validator.isLegal(Move.of("g1", "f3")));
    }
}
