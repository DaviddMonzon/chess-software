package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.BlackKnight;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteRook;

public class CaptureRuleTest {
    private static final Board RookFacingKnight = new Board(Map.of(Square.at("a1"), WhiteRook, Square.at("a8"), BlackKnight));

    @Test
    void allowsMovingToAnEmptySquare() {
        assertTrue(rule(Board.initial(), White).allows(move("e2", "e4")));
    }

    @Test
    void allowsWhiteToCaptureABlackPiece() {
        assertTrue(rule(RookFacingKnight, White).allows(move("a1", "a8")));
    }

    @Test
    void allowsBlackToCaptureAWhitePiece() {
        assertTrue(rule(RookFacingKnight, Black).allows(move("a8", "a1")));
    }

    @Test
    void rejectsWhiteCapturingAWhitePiece() {
        assertFalse(rule(Board.initial(), White).allows(move("a1", "a2")));
    }

    @Test
    void rejectsBlackCapturingABlackPiece() {
        assertFalse(rule(Board.initial(), Black).allows(move("a8", "a7")));
    }

    private static CaptureRule rule(Board board, Color turn) {
        return new CaptureRule(new Position(board, new State(turn, Set.of())));
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }
}
