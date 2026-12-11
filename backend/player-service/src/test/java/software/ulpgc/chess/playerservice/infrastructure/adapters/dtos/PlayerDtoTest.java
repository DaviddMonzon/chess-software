package software.ulpgc.chess.playerservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PlayerDtoTest {
    @Test
    void playerIsConvertedToDtoWithGamesPlayed() {
        assertEquals(new PlayerDto("Magnus", 1210, 1250, 3, 2, 1, 6), PlayerDto.of(new Player("Magnus", 1210, 1250, 3, 2, 1)));
    }
}
