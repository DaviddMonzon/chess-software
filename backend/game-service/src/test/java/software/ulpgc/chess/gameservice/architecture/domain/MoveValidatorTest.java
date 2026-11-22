package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.Arrays;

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

    @Test
    void rejectsAMoveThatBreaksTheKingSafetyRule() {
        MoveValidator inCheck = new MoveValidator(play("e2e4", "f7f6", "d1h5"));
        assertFalse(inCheck.isLegal(Move.of("a7", "a6")));
        assertTrue(inCheck.isLegal(Move.of("g7", "g6")));
    }

    private static Position play(String... moves) {
        return Arrays.stream(moves)
                .map(move -> Move.of(move.substring(0, 2), move.substring(2)))
                .reduce(Position.initial(), (position, move) -> new NextPosition(position).after(move), (first, second) -> second);
    }
}
