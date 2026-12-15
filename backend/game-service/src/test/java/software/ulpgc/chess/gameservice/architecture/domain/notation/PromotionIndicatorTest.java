package software.ulpgc.chess.gameservice.architecture.domain.notation;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.BlackKnight;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteQueen;

public class PromotionIndicatorTest {
    @Test
    void moveWithoutPromotionHasNoIndicator() {
        assertEquals("", new PromotionIndicator(Move.of("e2", "e4")).text());
    }

    @Test
    void promotionUsesTheEqualsSignAndThePiece() {
        assertEquals("=Q", new PromotionIndicator(Move.of("e7", "e8", WhiteQueen)).text());
    }

    @Test
    void underpromotionShowsTheChosenPiece() {
        assertEquals("=N", new PromotionIndicator(Move.of("a2", "a1", BlackKnight)).text());
    }
}
