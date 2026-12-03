package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PlayerDtoTest {
    @Test
    void playerIsConverted() {
        assertEquals("alice", new PlayerDto("alice").toPlayer());
    }

    @Test
    void missingPlayerIsRejected() {
        assertEquals("Missing player", assertThrows(IllegalArgumentException.class, () -> new PlayerDto(null).toPlayer()).getMessage());
    }

    @Test
    void blankPlayerIsRejected() {
        assertEquals("Missing player", assertThrows(IllegalArgumentException.class, () -> new PlayerDto(" ").toPlayer()).getMessage());
    }
}
