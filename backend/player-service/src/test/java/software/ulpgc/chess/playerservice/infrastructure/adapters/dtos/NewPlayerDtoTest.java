package software.ulpgc.chess.playerservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class NewPlayerDtoTest {
    @Test
    void dtoGivesNicknameAndSkillLevel() {
        NewPlayerDto dto = new NewPlayerDto("Magnus", "Advanced");
        assertEquals("Magnus", dto.toNickname());
        assertEquals(SkillLevel.Advanced, dto.toSkillLevel());
    }

    @Test
    void missingNicknameIsRejected() {
        assertEquals("Missing nickname", assertThrows(IllegalArgumentException.class, () -> new NewPlayerDto(null, "Advanced").toNickname()).getMessage());
    }

    @Test
    void missingSkillLevelIsRejected() {
        assertEquals("Missing skillLevel", assertThrows(IllegalArgumentException.class, () -> new NewPlayerDto("Magnus", null).toSkillLevel()).getMessage());
    }

    @Test
    void invalidSkillLevelIsRejected() {
        assertEquals("Invalid skillLevel: Expert", assertThrows(IllegalArgumentException.class, () -> new NewPlayerDto("Magnus", "Expert").toSkillLevel()).getMessage());
    }
}
