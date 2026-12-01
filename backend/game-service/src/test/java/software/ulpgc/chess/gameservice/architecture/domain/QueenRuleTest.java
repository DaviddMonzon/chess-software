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

public class QueenRuleTest {
    private final QueenRule rule = new QueenRule(new Position(new Board(Map.of(Square.at("d4"), WhiteQueen, Square.at("d6"), BlackPawn, Square.at("f6"), BlackPawn)), State.initial()));

    @Test
    void allowsMovingAlongAFileOrRank() {
        assertTrue(rule.allows(Move.of("d4", "d1")));
        assertTrue(rule.allows(Move.of("d4", "h4")));
    }

    @Test
    void allowsMovingAlongADiagonal() {
        assertTrue(rule.allows(Move.of("d4", "a7")));
    }

    @Test
    void allowsReachingTheFirstPieceInItsWay() {
        assertTrue(rule.allows(Move.of("d4", "d6")));
        assertTrue(rule.allows(Move.of("d4", "f6")));
    }

    @Test
    void rejectsJumpingOverAPieceInAStraightLine() {
        assertFalse(rule.allows(Move.of("d4", "d8")));
    }

    @Test
    void rejectsJumpingOverAPieceInADiagonal() {
        assertFalse(rule.allows(Move.of("d4", "h8")));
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
