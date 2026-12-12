package software.ulpgc.chess.playerservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.GameResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ResultDtoTest {
    @Test
    void dtoGivesPlayersAndResult() {
        ResultDto dto = new ResultDto("Magnus", "Hikaru", "Draw");
        assertEquals("Magnus", dto.toWhite());
        assertEquals("Hikaru", dto.toBlack());
        assertEquals(GameResult.Draw, dto.toGameResult());
    }

    @Test
    void missingWhiteIsRejected() {
        assertEquals("Missing white", assertThrows(IllegalArgumentException.class, () -> new ResultDto(null, "Hikaru", "Draw").toWhite()).getMessage());
    }

    @Test
    void missingBlackIsRejected() {
        assertEquals("Missing black", assertThrows(IllegalArgumentException.class, () -> new ResultDto("Magnus", null, "Draw").toBlack()).getMessage());
    }

    @Test
    void missingResultIsRejected() {
        assertEquals("Missing result", assertThrows(IllegalArgumentException.class, () -> new ResultDto("Magnus", "Hikaru", null).toGameResult()).getMessage());
    }

    @Test
    void invalidResultIsRejected() {
        assertEquals("Invalid result: 1-0", assertThrows(IllegalArgumentException.class, () -> new ResultDto("Magnus", "Hikaru", "1-0").toGameResult()).getMessage());
    }
}
