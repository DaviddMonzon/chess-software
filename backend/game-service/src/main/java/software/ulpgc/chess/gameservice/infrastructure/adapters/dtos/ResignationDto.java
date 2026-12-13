package software.ulpgc.chess.gameservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.gameservice.architecture.model.Color;

import java.util.Arrays;
import java.util.Optional;

public record ResignationDto(String color) {
    public Color toColor() {
        return Arrays.stream(Color.values())
                .filter(value -> value.name().equals(requiredColor()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid color: " + color));
    }

    private String requiredColor() {
        return Optional.ofNullable(color).orElseThrow(() -> new IllegalArgumentException("Missing color"));
    }
}
