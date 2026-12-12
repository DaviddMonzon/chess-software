package software.ulpgc.chess.playerservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.domain.RatedGame;
import software.ulpgc.chess.playerservice.architecture.model.GameResult;
import software.ulpgc.chess.playerservice.architecture.model.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RatedGameDtoTest {
    @Test
    void ratedGameIsConvertedToDtoWithBothUpdatedPlayers() {
        RatedGame game = new RatedGame(new Player("Magnus", 1200, 1200, 0, 0, 0), new Player("Hikaru", 1000, 1000, 0, 0, 0), GameResult.WhiteWins);
        assertEquals(new RatedGameDto(new PlayerDto("Magnus", 1210, 1210, 1, 0, 0, 1), new PlayerDto("Hikaru", 990, 1000, 0, 0, 1, 1)), RatedGameDto.of(game));
    }
}
