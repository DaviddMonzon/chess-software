package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class KnightRuleTest {
    private final KnightRule rule = new KnightRule();

    @Test
    void allowsJumpingTwoRanksAndOneFile() {
        assertTrue(rule.allows(Move.of("d4", "e6")));
        assertTrue(rule.allows(Move.of("d4", "c2")));
    }

    @Test
    void allowsJumpingTwoFilesAndOneRank() {
        assertTrue(rule.allows(Move.of("d4", "f5")));
        assertTrue(rule.allows(Move.of("d4", "b3")));
    }

    @Test
    void rejectsStayingOnTheSameSquare() {
        assertFalse(rule.allows(Move.of("d4", "d4")));
    }

    @Test
    void rejectsMovingInAStraightLine() {
        assertFalse(rule.allows(Move.of("d4", "d6")));
    }

    @Test
    void rejectsMovingDiagonally() {
        assertFalse(rule.allows(Move.of("d4", "f6")));
    }

    @Test
    void rejectsJumpingThreeRanksAndOneFile() {
        assertFalse(rule.allows(Move.of("d4", "e7")));
    }
}
