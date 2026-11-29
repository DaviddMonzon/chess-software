package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.gameservice.architecture.model.CastlingRight.*;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class NextPositionTest {
    private final Position afterE4 = new NextPosition(Position.initial()).after(Move.of("e2", "e4"));

    @Test
    void movesThePieceToTheDestinationSquare() {
        assertEquals(Optional.of(WhitePawn), afterE4.board().pieceAt(Square.at("e4")));
    }

    @Test
    void leavesTheOriginSquareEmpty() {
        assertEquals(Optional.empty(), afterE4.board().pieceAt(Square.at("e2")));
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
    void movesTheRookWhenCastlingKingside() {
        Position castled = new NextPosition(kingsAndRooks()).after(Move.of("e1", "g1"));
        assertEquals(Optional.of(WhiteKing), castled.board().pieceAt(Square.at("g1")));
        assertEquals(Optional.of(WhiteRook), castled.board().pieceAt(Square.at("f1")));
        assertEquals(Optional.empty(), castled.board().pieceAt(Square.at("h1")));
    }

    @Test
    void movesTheRookWhenCastlingQueenside() {
        Position castled = new NextPosition(kingsAndRooks()).after(Move.of("e1", "c1"));
        assertEquals(Optional.of(WhiteKing), castled.board().pieceAt(Square.at("c1")));
        assertEquals(Optional.of(WhiteRook), castled.board().pieceAt(Square.at("d1")));
        assertEquals(Optional.empty(), castled.board().pieceAt(Square.at("a1")));
    }

    @Test
    void movingTheKingLosesBothCastlingRightsOfItsColor() {
        assertEquals(Set.of(BlackKingside, BlackQueenside),
                new NextPosition(kingsAndRooks()).after(Move.of("e1", "e2")).state().castlingRights());
    }

    @Test
    void movingARookLosesTheCastlingRightOfItsSide() {
        assertEquals(Set.of(WhiteQueenside, BlackKingside, BlackQueenside),
                new NextPosition(kingsAndRooks()).after(Move.of("h1", "h5")).state().castlingRights());
    }

    @Test
    void capturingARookOnItsStartingSquareRemovesItsCastlingRight() {
        assertEquals(Set.of(WhiteKingside, BlackKingside),
                new NextPosition(kingsAndRooks()).after(Move.of("a1", "a8")).state().castlingRights());
    }

    @Test
    void aPawnDoubleAdvanceSetsTheEnPassantTarget() {
        assertEquals(Optional.of(Square.at("e3")), afterE4.state().enPassantTarget());
    }

    @Test
    void anyOtherMoveClearsTheEnPassantTarget() {
        assertEquals(Optional.empty(), new NextPosition(afterE4).after(Move.of("e7", "e6")).state().enPassantTarget());
    }

    @Test
    void aKnightMovingTwoRanksDoesNotSetTheEnPassantTarget() {
        assertEquals(Optional.empty(), new NextPosition(Position.initial()).after(Move.of("g1", "f3")).state().enPassantTarget());
    }

    @Test
    void capturingEnPassantRemovesTheCapturedPawn() {
        Position beforeCapture = new Position(new Board(Map.of(Square.at("e5"), WhitePawn, Square.at("d5"), BlackPawn)),
                new State(White, Set.of(), Optional.of(Square.at("d6"))));
        assertEquals(new Board(Map.of(Square.at("d6"), WhitePawn)), new NextPosition(beforeCapture).after(Move.of("e5", "d6")).board());
    }

    @Test
    void promotionReplacesThePawnWithTheChosenPiece() {
        Position beforePromotion = new Position(new Board(Map.of(Square.at("e7"), WhitePawn)), State.initial());
        assertEquals(new Board(Map.of(Square.at("e8"), WhiteQueen)),
                new NextPosition(beforePromotion).after(Move.of("e7", "e8", WhiteQueen)).board());
    }

    @Test
    void promotionCanAlsoCapture() {
        Position beforePromotion = new Position(new Board(Map.of(Square.at("b2"), BlackPawn, Square.at("a1"), WhiteRook)),
                new State(Black, Set.of()));
        assertEquals(new Board(Map.of(Square.at("a1"), BlackKnight)),
                new NextPosition(beforePromotion).after(Move.of("b2", "a1", BlackKnight)).board());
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

    private static Position kingsAndRooks() {
        return new Position(new Board(Map.of(
                Square.at("e1"), WhiteKing, Square.at("a1"), WhiteRook, Square.at("h1"), WhiteRook,
                Square.at("e8"), BlackKing, Square.at("a8"), BlackRook, Square.at("h8"), BlackRook)), State.initial());
    }
}
