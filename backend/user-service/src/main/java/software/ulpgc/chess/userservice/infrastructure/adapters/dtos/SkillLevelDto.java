package software.ulpgc.chess.userservice.infrastructure.adapters.dtos;

import java.util.Optional;

public record SkillLevelDto(String skillLevel) {
    public String toSkillLevel() {
        return Optional.ofNullable(skillLevel).orElseThrow(() -> new IllegalArgumentException("Missing skillLevel"));
    }
}
