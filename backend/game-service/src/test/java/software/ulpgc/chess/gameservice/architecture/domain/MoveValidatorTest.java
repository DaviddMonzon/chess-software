package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoveValidatorTest {
    private final MoveValidator validator = new MoveValidator(Position.initial());

    @Test
    void acceptsAMoveThatEveryRuleAllows() {
        assertTrue(validator.isLegal(move("e2", "e4")));
    }

    @Test
    void rejectsAMoveThatBreaksTheTurnRule() {
        assertFalse(validator.isLegal(move("e7", "e5")));
    }

    @Test
    void rejectsAMoveThatBreaksTheCaptureRule() {
        assertFalse(validator.isLegal(move("d1", "d2")));
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }
}
