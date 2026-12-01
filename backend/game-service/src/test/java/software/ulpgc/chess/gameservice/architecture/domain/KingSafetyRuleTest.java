package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class KingSafetyRuleTest {
    @Test
    void rejectsMovingAPinnedPieceOutOfTheLine() {
        assertFalse(rule(Map.of(Square.at("e1"), WhiteKing, Square.at("e2"), WhiteRook, Square.at("e8"), BlackRook), White)
                .allows(Move.of("e2", "d2")));
    }

    @Test
    void allowsMovingAPinnedPieceAlongTheLine() {
        assertTrue(rule(Map.of(Square.at("e1"), WhiteKing, Square.at("e2"), WhiteRook, Square.at("e8"), BlackRook), White)
                .allows(Move.of("e2", "e5")));
    }

    @Test
    void rejectsMovingTheKingOntoAnAttackedSquare() {
        assertFalse(rule(Map.of(Square.at("e1"), WhiteKing, Square.at("a2"), BlackRook), White).allows(Move.of("e1", "e2")));
    }

    @Test
    void allowsMovingTheKingOntoASafeSquare() {
        assertTrue(rule(Map.of(Square.at("e1"), WhiteKing, Square.at("a2"), BlackRook), White).allows(Move.of("e1", "f1")));
    }

    @Test
    void rejectsTheKingCapturingADefendedPiece() {
        assertFalse(rule(Map.of(Square.at("e1"), WhiteKing, Square.at("e2"), BlackRook, Square.at("e8"), BlackRook), White)
                .allows(Move.of("e1", "e2")));
    }

    @Test
    void allowsTheKingCapturingAnUndefendedPiece() {
        assertTrue(rule(Map.of(Square.at("e1"), WhiteKing, Square.at("e2"), BlackRook), White).allows(Move.of("e1", "e2")));
    }

    @Test
    void protectsTheKingOfTheMovingPieceWhateverTheTurn() {
        assertFalse(rule(Map.of(Square.at("e8"), BlackKing, Square.at("e7"), BlackBishop, Square.at("e1"), WhiteRook), White)
                .allows(Move.of("e7", "d6")));
    }

    @Test
    void rejectsMovingFromAnEmptySquare() {
        assertFalse(rule(Map.of(Square.at("e1"), WhiteKing), White).allows(Move.of("e4", "e5")));
    }

    @Test
    void rejectsAMoveThatIgnoresACheck() {
        assertFalse(rule(Map.of(Square.at("e1"), WhiteKing, Square.at("e8"), BlackRook, Square.at("a2"), WhitePawn), White)
                .allows(Move.of("a2", "a3")));
    }

    @Test
    void allowsBlockingACheck() {
        assertTrue(rule(Map.of(Square.at("e1"), WhiteKing, Square.at("e8"), BlackRook, Square.at("a5"), WhiteRook), White)
                .allows(Move.of("a5", "e5")));
    }

    @Test
    void allowsCapturingTheCheckingPiece() {
        assertTrue(rule(Map.of(Square.at("e1"), WhiteKing, Square.at("e8"), BlackRook, Square.at("a8"), WhiteRook), White)
                .allows(Move.of("a8", "e8")));
    }

    @Test
    void protectsTheBlackKingOnBlacksTurn() {
        assertFalse(rule(Map.of(Square.at("e8"), BlackKing, Square.at("e7"), BlackBishop, Square.at("e1"), WhiteRook), Black)
                .allows(Move.of("e7", "d6")));
    }

    @Test
    void allowsAnyMoveWhenThereIsNoKing() {
        assertTrue(rule(Map.of(Square.at("a2"), WhitePawn, Square.at("e8"), BlackRook), White).allows(Move.of("a2", "a3")));
    }

    private static KingSafetyRule rule(Map<Square, Piece> pieces, Color turn) {
        return new KingSafetyRule(new Position(new Board(pieces), new State(turn, Set.of())));
    }
}
