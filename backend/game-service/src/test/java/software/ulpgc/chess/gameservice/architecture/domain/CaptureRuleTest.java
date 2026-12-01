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
import static software.ulpgc.chess.gameservice.architecture.model.Piece.BlackKnight;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteRook;

public class CaptureRuleTest {
    private final CaptureRule initial = new CaptureRule(Position.initial());
    private final CaptureRule rookFacingKnight = new CaptureRule(new Position(new Board(Map.of(Square.at("a1"), WhiteRook, Square.at("a8"), BlackKnight)), State.initial()));

    @Test
    void allowsMovingToAnEmptySquare() {
        assertTrue(initial.allows(Move.of("e2", "e4")));
    }

    @Test
    void allowsMovingBetweenTwoEmptySquares() {
        assertTrue(initial.allows(Move.of("e4", "e5")));
    }

    @Test
    void allowsAWhitePieceToCaptureABlackPiece() {
        assertTrue(rookFacingKnight.allows(Move.of("a1", "a8")));
    }

    @Test
    void allowsABlackPieceToCaptureAWhitePiece() {
        assertTrue(rookFacingKnight.allows(Move.of("a8", "a1")));
    }

    @Test
    void rejectsAWhitePieceCapturingAWhitePiece() {
        assertFalse(initial.allows(Move.of("a1", "a2")));
    }

    @Test
    void rejectsABlackPieceCapturingABlackPiece() {
        assertFalse(initial.allows(Move.of("a8", "a7")));
    }
}
