package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.matchservice.architecture.model.Move;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MoveDtoTest {
    @Test
    void moveWithoutPromotionIsConverted() {
        assertEquals(new Move("e2", "e4", Optional.empty()), new MoveDto("alice", "e2", "e4", null).toMove());
    }

    @Test
    void moveWithPromotionIsConverted() {
        assertEquals(new Move("a7", "a8", Optional.of("WhiteQueen")), new MoveDto("alice", "a7", "a8", "WhiteQueen").toMove());
    }

    @Test
    void playerIsConverted() {
        assertEquals("alice", new MoveDto("alice", "e2", "e4", null).toPlayer());
    }

    @Test
    void missingPlayerIsRejected() {
        assertEquals("Missing player", assertThrows(IllegalArgumentException.class, () -> new MoveDto(null, "e2", "e4", null).toPlayer()).getMessage());
    }
}
