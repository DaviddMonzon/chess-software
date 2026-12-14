package software.ulpgc.chess.userservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SkillLevelDtoTest {
    @Test
    void dtoGivesTheSkillLevel() {
        assertEquals("Beginner", new SkillLevelDto("Beginner").toSkillLevel());
    }

    @Test
    void missingSkillLevelIsRejected() {
        assertEquals("Missing skillLevel", assertThrows(IllegalArgumentException.class, () -> new SkillLevelDto(null).toSkillLevel()).getMessage());
    }
}
