package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class InsufficientMaterialTest {
    @Test
    void kingAgainstKingIsInsufficient() {
        assertTrue(new InsufficientMaterial(new Board(Map.of(Square.at("e1"), WhiteKing, Square.at("e8"), BlackKing))).exists());
    }

    @Test
    void kingAndBishopAgainstKingIsInsufficient() {
        assertTrue(new InsufficientMaterial(new Board(Map.of(Square.at("e1"), WhiteKing, Square.at("c1"), WhiteBishop, Square.at("e8"), BlackKing))).exists());
    }

    @Test
    void kingAndKnightAgainstKingIsInsufficient() {
        assertTrue(new InsufficientMaterial(new Board(Map.of(Square.at("e1"), WhiteKing, Square.at("e8"), BlackKing, Square.at("g8"), BlackKnight))).exists());
    }

    @Test
    void kingAndRookAgainstKingIsSufficient() {
        assertFalse(new InsufficientMaterial(new Board(Map.of(Square.at("e1"), WhiteKing, Square.at("a1"), WhiteRook, Square.at("e8"), BlackKing))).exists());
    }

    @Test
    void kingAndPawnAgainstKingIsSufficient() {
        assertFalse(new InsufficientMaterial(new Board(Map.of(Square.at("e1"), WhiteKing, Square.at("e2"), WhitePawn, Square.at("e8"), BlackKing))).exists());
    }

    @Test
    void twoMinorPiecesAreSufficient() {
        assertFalse(new InsufficientMaterial(new Board(Map.of(Square.at("e1"), WhiteKing, Square.at("c1"), WhiteBishop, Square.at("b1"), WhiteKnight, Square.at("e8"), BlackKing))).exists());
    }

    @Test
    void bishopsOnSquaresOfTheSameColorAreInsufficient() {
        assertTrue(new InsufficientMaterial(new Board(Map.of(Square.at("e1"), WhiteKing, Square.at("c1"), WhiteBishop, Square.at("e8"), BlackKing, Square.at("f8"), BlackBishop))).exists());
    }

    @Test
    void bishopsOnSquaresOfDifferentColorsAreSufficient() {
        assertFalse(new InsufficientMaterial(new Board(Map.of(Square.at("e1"), WhiteKing, Square.at("c1"), WhiteBishop, Square.at("e8"), BlackKing, Square.at("c8"), BlackBishop))).exists());
    }

    @Test
    void initialBoardIsSufficient() {
        assertFalse(new InsufficientMaterial(Board.initial()).exists());
    }
}
