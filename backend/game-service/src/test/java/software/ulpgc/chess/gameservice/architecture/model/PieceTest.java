package software.ulpgc.chess.gameservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class PieceTest {
    @Test
    void whitePiecesAreWhite() {
        assertEquals(White, WhitePawn.color());
        assertEquals(White, WhiteKing.color());
    }

    @Test
    void blackPiecesAreBlack() {
        assertEquals(Black, BlackPawn.color());
        assertEquals(Black, BlackQueen.color());
    }

    @Test
    void recognizesPawns() {
        assertTrue(WhitePawn.isPawn());
        assertTrue(BlackPawn.isPawn());
        assertFalse(WhiteBishop.isPawn());
    }

    @Test
    void recognizesRooks() {
        assertTrue(WhiteRook.isRook());
        assertTrue(BlackRook.isRook());
        assertFalse(WhiteQueen.isRook());
    }

    @Test
    void recognizesKnights() {
        assertTrue(WhiteKnight.isKnight());
        assertTrue(BlackKnight.isKnight());
        assertFalse(WhiteBishop.isKnight());
    }

    @Test
    void recognizesBishops() {
        assertTrue(WhiteBishop.isBishop());
        assertTrue(BlackBishop.isBishop());
        assertFalse(BlackKnight.isBishop());
    }

    @Test
    void recognizesQueens() {
        assertTrue(WhiteQueen.isQueen());
        assertTrue(BlackQueen.isQueen());
        assertFalse(WhiteKing.isQueen());
    }

    @Test
    void recognizesKings() {
        assertTrue(WhiteKing.isKing());
        assertTrue(BlackKing.isKing());
        assertFalse(BlackQueen.isKing());
    }

    @Test
    void kingOfReturnsTheKingOfEachColor() {
        assertEquals(WhiteKing, Piece.kingOf(White));
        assertEquals(BlackKing, Piece.kingOf(Black));
    }
}
