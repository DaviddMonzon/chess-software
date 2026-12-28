package software.ulpgc.chess.playerservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;

import java.util.Arrays;

import static software.ulpgc.chess.playerservice.infrastructure.adapters.dtos.RequiredField.required;

public record NewPlayerDto(String nickname, String skillLevel) {
    public String toNickname() {
        return required(nickname, "nickname");
    }

    public SkillLevel toSkillLevel() {
        String value = required(skillLevel, "skillLevel");
        return Arrays.stream(SkillLevel.values())
                .filter(candidate -> candidate.name().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid skillLevel: " + skillLevel));
    }
}
