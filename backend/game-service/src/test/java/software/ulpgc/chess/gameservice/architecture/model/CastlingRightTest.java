package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.CastlingRight.*;

public class CastlingRightTest {
    @Test
    void knowsTheKingAndRookMovesOfEachCastling() {
        assertEquals(Move.of("e1", "g1"), WhiteKingside.kingMove());
        assertEquals(Move.of("h1", "f1"), WhiteKingside.rookMove());
        assertEquals(Move.of("e8", "c8"), BlackQueenside.kingMove());
        assertEquals(Move.of("a8", "d8"), BlackQueenside.rookMove());
    }

    @Test
    void ofFindsTheCastlingOfAKingMove() {
        assertEquals(Optional.of(WhiteQueenside), CastlingRight.of(Move.of("e1", "c1")));
        assertEquals(Optional.of(BlackKingside), CastlingRight.of(Move.of("e8", "g8")));
    }

    @Test
    void ofIsEmptyForAMoveThatIsNotACastling() {
        assertEquals(Optional.empty(), CastlingRight.of(Move.of("e1", "f1")));
    }

    @Test
    void involvesTheStartingSquaresOfItsKingAndRook() {
        assertTrue(WhiteKingside.involves(Square.at("e1")));
        assertTrue(WhiteKingside.involves(Square.at("h1")));
        assertFalse(WhiteKingside.involves(Square.at("a1")));
        assertFalse(WhiteKingside.involves(Square.at("g1")));
    }
}
