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

public class RookRuleTest {
    private final RookRule rule = new RookRule(new Position(new Board(Map.of(Square.at("d4"), WhiteRook, Square.at("d6"), BlackPawn, Square.at("f4"), BlackPawn)), State.initial()));

    @Test
    void allowsMovingAlongAFile() {
        assertTrue(rule.allows(Move.of("d4", "d1")));
    }

    @Test
    void allowsMovingAlongARank() {
        assertTrue(rule.allows(Move.of("d4", "a4")));
    }

    @Test
    void allowsReachingTheFirstPieceInItsWay() {
        assertTrue(rule.allows(Move.of("d4", "d6")));
        assertTrue(rule.allows(Move.of("d4", "f4")));
    }

    @Test
    void rejectsJumpingOverAPieceOnAFile() {
        assertFalse(rule.allows(Move.of("d4", "d8")));
    }

    @Test
    void rejectsJumpingOverAPieceOnARank() {
        assertFalse(rule.allows(Move.of("d4", "h4")));
    }

    @Test
    void rejectsMovingDiagonally() {
        assertFalse(rule.allows(Move.of("d4", "f6")));
    }

    @Test
    void rejectsStayingOnTheSameSquare() {
        assertFalse(rule.allows(Move.of("d4", "d4")));
    }
}
