package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class NextPositionTest {
    private final Position afterE4 = new NextPosition(Position.initial()).after(Move.of("e2", "e4"));

    @Test
    void movesThePieceToTheDestinationSquare() {
        assertEquals(Optional.of(WhitePawn), afterE4.board().pieceAt("e4"));
    }

    @Test
    void leavesTheOriginSquareEmpty() {
        assertEquals(Optional.empty(), afterE4.board().pieceAt("e2"));
    }

    @Test
    void keepsTheOtherPieces() {
        assertEquals(32, afterE4.board().pieces().size());
    }

    @Test
    void capturesTheOpponentPieceOnTheDestinationSquare() {
        Board rookFacingKnight = new Board(Map.of(Square.at("a1"), WhiteRook, Square.at("a8"), BlackKnight));
        Position afterCapture = new NextPosition(new Position(rookFacingKnight, State.initial())).after(Move.of("a1", "a8"));
        assertEquals(new Board(Map.of(Square.at("a8"), WhiteRook)), afterCapture.board());
    }

    @Test
    void passesTheTurnToBlackAfterWhiteMoves() {
        assertEquals(Black, afterE4.state().turn());
    }

    @Test
    void passesTheTurnToWhiteAfterBlackMoves() {
        assertEquals(White, new NextPosition(afterE4).after(Move.of("e7", "e5")).state().turn());
    }

    @Test
    void keepsTheCastlingRights() {
        assertEquals(State.initial().castlingRights(), afterE4.state().castlingRights());
    }

    @Test
    void doesNotChangeThePreviousPosition() {
        Position initial = Position.initial();
        new NextPosition(initial).after(Move.of("e2", "e4"));
        assertEquals(Position.initial(), initial);
    }

    @Test
    void rejectsAMoveFromAnEmptySquare() {
        assertThrows(IllegalArgumentException.class, () -> new NextPosition(Position.initial()).after(Move.of("e4", "e5")));
    }
}
