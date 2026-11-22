package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.Collections.nCopies;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;
import static software.ulpgc.chess.gameservice.architecture.model.Rank.*;

public class BoardTest {
    private final Board board = Board.initial();

    @Test
    void initialHasThirtyTwoPieces() {
        assertEquals(32, board.pieces().size());
    }

    @Test
    void initialPlacesWhitePiecesOnTheFirstRank() {
        assertEquals(List.of(WhiteRook, WhiteKnight, WhiteBishop, WhiteQueen, WhiteKing, WhiteBishop, WhiteKnight, WhiteRook), piecesOn(R1));
    }

    @Test
    void initialPlacesBlackPiecesOnTheEighthRank() {
        assertEquals(List.of(BlackRook, BlackKnight, BlackBishop, BlackQueen, BlackKing, BlackBishop, BlackKnight, BlackRook), piecesOn(R8));
    }

    @Test
    void initialFillsSecondAndSeventhRanksWithPawns() {
        assertEquals(nCopies(8, WhitePawn), piecesOn(R2));
        assertEquals(nCopies(8, BlackPawn), piecesOn(R7));
    }

    @Test
    void pieceAtEmptySquareIsEmpty() {
        assertTrue(board.pieceAt(Square.at("e4")).isEmpty());
    }

    @Test
    void pieceAtAcceptsSquareName() {
        assertEquals(board.pieceAt(Square.at("e1")), board.pieceAt("e1"));
    }

    @Test
    void doesNotChangeWhenOriginalPiecesChange() {
        Map<Square, Piece> pieces = new HashMap<>();
        Board emptyBoard = new Board(pieces);
        pieces.put(Square.at("e4"), WhitePawn);
        assertTrue(emptyBoard.pieceAt(Square.at("e4")).isEmpty());
    }

    @Test
    void pathIsClearWhenNoPieceStandsBetweenTwoSquares() {
        assertTrue(board.isPathClear(Square.at("a2"), Square.at("a7")));
    }

    @Test
    void pathIsNotClearWhenAPieceStandsBetweenTwoSquares() {
        assertFalse(board.isPathClear(Square.at("a1"), Square.at("a3")));
    }

    @Test
    void pathIgnoresThePiecesOnBothEnds() {
        assertTrue(board.isPathClear(Square.at("a1"), Square.at("a2")));
    }

    @Test
    void withoutRemovesThePieceOnASquare() {
        assertTrue(board.without(Square.at("e2")).pieceAt("e2").isEmpty());
        assertEquals(31, board.without(Square.at("e2")).pieces().size());
    }

    @Test
    void withPutsAPieceOnAnEmptySquare() {
        assertEquals(Optional.of(WhiteQueen), board.with(Square.at("e4"), WhiteQueen).pieceAt("e4"));
    }

    @Test
    void withReplacesThePieceOnAnOccupiedSquare() {
        assertEquals(Optional.of(WhiteQueen), board.with(Square.at("e7"), WhiteQueen).pieceAt("e7"));
        assertEquals(32, board.with(Square.at("e7"), WhiteQueen).pieces().size());
    }

    @Test
    void withAndWithoutDoNotChangeTheOriginalBoard() {
        board.with(Square.at("e4"), WhiteQueen).without(Square.at("e1"));
        assertEquals(Board.initial(), board);
    }

    @Test
    void findReturnsTheSquareOfAPiece() {
        assertEquals(Optional.of(Square.at("e1")), board.find(WhiteKing));
        assertEquals(Optional.of(Square.at("d8")), board.find(BlackQueen));
    }

    @Test
    void findReturnsEmptyWhenThePieceIsNotOnTheBoard() {
        assertEquals(Optional.empty(), board.without(Square.at("e1")).find(WhiteKing));
    }

    private List<Piece> piecesOn(Rank rank) {
        return Arrays.stream(File.values()).flatMap(file -> board.pieceAt(new Square(file, rank)).stream()).toList();
    }
}
