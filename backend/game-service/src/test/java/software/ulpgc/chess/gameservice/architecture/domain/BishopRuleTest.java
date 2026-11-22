package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class BishopRuleTest {
    private final BishopRule rule = new BishopRule(new Position(new Board(Map.of(Square.at("d4"), WhiteBishop, Square.at("f6"), BlackPawn)), State.initial()));

    @Test
    void allowsMovingAlongADiagonal() {
        assertTrue(rule.allows(Move.of("d4", "a7")));
        assertTrue(rule.allows(Move.of("d4", "g1")));
        assertTrue(rule.allows(Move.of("d4", "a1")));
    }

    @Test
    void allowsReachingTheFirstPieceInItsWay() {
        assertTrue(rule.allows(Move.of("d4", "f6")));
    }

    @Test
    void rejectsJumpingOverAPiece() {
        assertFalse(rule.allows(Move.of("d4", "h8")));
    }

    @Test
    void rejectsMovingAlongAFile() {
        assertFalse(rule.allows(Move.of("d4", "d6")));
    }

    @Test
    void rejectsMovingLikeAKnight() {
        assertFalse(rule.allows(Move.of("d4", "e6")));
    }

    @Test
    void rejectsStayingOnTheSameSquare() {
        assertFalse(rule.allows(Move.of("d4", "d4")));
    }
}
