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

public class MovingPieceRuleTest {
    private final MovingPieceRule rule = new MovingPieceRule(new Position(new Board(Map.of(
            Square.at("a1"), WhiteRook, Square.at("c1"), WhiteBishop, Square.at("d1"), WhiteQueen,
            Square.at("e1"), WhiteKing, Square.at("g1"), WhiteKnight, Square.at("e2"), WhitePawn,
            Square.at("b8"), BlackKnight)), State.initial()));

    @Test
    void appliesThePawnRuleToAPawn() {
        assertTrue(rule.allows(Move.of("e2", "e4")));
        assertFalse(rule.allows(Move.of("e2", "e5")));
    }

    @Test
    void appliesTheKnightRuleToAKnight() {
        assertTrue(rule.allows(Move.of("g1", "f3")));
        assertFalse(rule.allows(Move.of("g1", "g3")));
    }

    @Test
    void appliesTheBishopRuleToABishop() {
        assertTrue(rule.allows(Move.of("c1", "e3")));
        assertFalse(rule.allows(Move.of("c1", "c3")));
    }

    @Test
    void appliesTheRookRuleToARook() {
        assertTrue(rule.allows(Move.of("a1", "a5")));
        assertFalse(rule.allows(Move.of("a1", "c3")));
    }

    @Test
    void appliesTheQueenRuleToAQueen() {
        assertTrue(rule.allows(Move.of("d1", "d5")));
        assertFalse(rule.allows(Move.of("d1", "e3")));
    }

    @Test
    void appliesTheKingRuleToAKing() {
        assertTrue(rule.allows(Move.of("e1", "f2")));
        assertFalse(rule.allows(Move.of("e1", "e3")));
    }

    @Test
    void appliesTheRuleOfABlackPiece() {
        assertTrue(rule.allows(Move.of("b8", "c6")));
        assertFalse(rule.allows(Move.of("b8", "b6")));
    }

    @Test
    void rejectsMovingFromAnEmptySquare() {
        assertFalse(rule.allows(Move.of("e5", "e6")));
    }
}
