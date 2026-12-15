package software.ulpgc.chess.gameservice.architecture.domain.notation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class AbbreviatedPieceNameTest {
    @Test
    void pawnsHaveNoAbbreviation() {
        assertEquals("", new AbbreviatedPieceName(WhitePawn).text());
        assertEquals("", new AbbreviatedPieceName(BlackPawn).text());
    }

    @Test
    void knightIsN() {
        assertEquals("N", new AbbreviatedPieceName(WhiteKnight).text());
        assertEquals("N", new AbbreviatedPieceName(BlackKnight).text());
    }

    @Test
    void otherPiecesUseTheFirstLetterOfTheirEnglishName() {
        assertEquals("B", new AbbreviatedPieceName(WhiteBishop).text());
        assertEquals("R", new AbbreviatedPieceName(BlackRook).text());
        assertEquals("Q", new AbbreviatedPieceName(WhiteQueen).text());
        assertEquals("K", new AbbreviatedPieceName(BlackKing).text());
    }
}
