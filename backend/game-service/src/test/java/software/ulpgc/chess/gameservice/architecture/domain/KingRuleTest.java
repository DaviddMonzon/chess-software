package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class KingRuleTest {
    private final KingRule rule = new KingRule();

    @Test
    void allowsMovingOneSquareAlongAFileOrRank() {
        assertTrue(rule.allows(Move.of("e4", "e5")));
        assertTrue(rule.allows(Move.of("e4", "d4")));
    }

    @Test
    void allowsMovingOneSquareDiagonally() {
        assertTrue(rule.allows(Move.of("e4", "f5")));
        assertTrue(rule.allows(Move.of("e4", "d3")));
    }

    @Test
    void rejectsStayingOnTheSameSquare() {
        assertFalse(rule.allows(Move.of("e4", "e4")));
    }

    @Test
    void rejectsMovingTwoSquares() {
        assertFalse(rule.allows(Move.of("e4", "e6")));
    }

    @Test
    void rejectsAKnightJump() {
        assertFalse(rule.allows(Move.of("e4", "f6")));
    }
}
