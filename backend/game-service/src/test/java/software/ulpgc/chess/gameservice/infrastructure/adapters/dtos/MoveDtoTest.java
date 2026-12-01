package software.ulpgc.chess.gameservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteQueen;

public class MoveDtoTest {
    @Test
    void moveWithoutPromotionIsConverted() {
        assertEquals(Move.of("e2", "e4"), new MoveDto("e2", "e4", null).toMove());
    }

    @Test
    void moveWithPromotionIsConverted() {
        assertEquals(Move.of("a7", "a8", WhiteQueen), new MoveDto("a7", "a8", "WhiteQueen").toMove());
    }

    @Test
    void unknownPromotionIsRejected() {
        assertEquals("Invalid promotion: Dragon", assertThrows(IllegalArgumentException.class, () -> new MoveDto("a7", "a8", "Dragon").toMove()).getMessage());
    }

    @Test
    void missingSquareIsRejected() {
        assertEquals("Missing square", assertThrows(IllegalArgumentException.class, () -> new MoveDto(null, "e4", null).toMove()).getMessage());
    }

    @Test
    void moveIsConvertedBackAndForth() {
        assertEquals(Move.of("a7", "a8", WhiteQueen), MoveDto.of(Move.of("a7", "a8", WhiteQueen)).toMove());
    }
}
