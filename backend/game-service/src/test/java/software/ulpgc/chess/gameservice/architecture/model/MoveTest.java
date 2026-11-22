package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoveTest {
    @Test
    void ofReadsOriginAndDestinationSquares() {
        assertEquals(new Move(Square.at("e2"), Square.at("e4")), Move.of("e2", "e4"));
    }

    @Test
    void ofRejectsAnInvalidSquare() {
        assertThrows(IllegalArgumentException.class, () -> Move.of("e2", "e9"));
    }

    @Test
    void fileOffsetIsPositiveTowardsTheHFile() {
        assertEquals(2, Move.of("c1", "e3").fileOffset());
    }

    @Test
    void fileOffsetIsNegativeTowardsTheAFile() {
        assertEquals(-2, Move.of("e3", "c1").fileOffset());
    }

    @Test
    void rankOffsetIsPositiveTowardsTheEighthRank() {
        assertEquals(2, Move.of("e2", "e4").rankOffset());
    }

    @Test
    void rankOffsetIsNegativeTowardsTheFirstRank() {
        assertEquals(-2, Move.of("e7", "e5").rankOffset());
    }

    @Test
    void isStraightAlongAFileOrRank() {
        assertTrue(Move.of("a1", "a8").isStraight());
        assertTrue(Move.of("a1", "h1").isStraight());
    }

    @Test
    void isNotStraightDiagonallyOrStandingStill() {
        assertFalse(Move.of("a1", "h8").isStraight());
        assertFalse(Move.of("a1", "a1").isStraight());
    }

    @Test
    void isDiagonalInEveryDirection() {
        assertTrue(Move.of("d4", "g7").isDiagonal());
        assertTrue(Move.of("d4", "a1").isDiagonal());
        assertTrue(Move.of("d4", "a7").isDiagonal());
        assertTrue(Move.of("d4", "g1").isDiagonal());
    }

    @Test
    void isNotDiagonalStraightKnightLikeOrStandingStill() {
        assertFalse(Move.of("d4", "d8").isDiagonal());
        assertFalse(Move.of("d4", "e6").isDiagonal());
        assertFalse(Move.of("d4", "d4").isDiagonal());
    }

    @Test
    void ofWithoutPromotionHasNoPromotionPiece() {
        assertEquals(Optional.empty(), Move.of("e2", "e4").promotion());
    }

    @Test
    void ofWithPromotionKeepsThePromotionPiece() {
        assertEquals(Optional.of(Piece.WhiteQueen), Move.of("e7", "e8", Piece.WhiteQueen).promotion());
    }

    @Test
    void aPromotionIsADifferentMoveFromThePlainMove() {
        assertNotEquals(Move.of("e7", "e8"), Move.of("e7", "e8", Piece.WhiteQueen));
    }
}
