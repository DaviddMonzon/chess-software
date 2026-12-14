package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Move;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoveDtoTest {
    @Test
    void moveWithoutPromotionIsConverted() {
        assertEquals(new Move("e2", "e4", Optional.empty()), new MoveDto("e2", "e4", null).toMove());
    }

    @Test
    void moveWithPromotionIsConverted() {
        assertEquals(new Move("a7", "a8", Optional.of("WhiteQueen")), new MoveDto("a7", "a8", "WhiteQueen").toMove());
    }
}
