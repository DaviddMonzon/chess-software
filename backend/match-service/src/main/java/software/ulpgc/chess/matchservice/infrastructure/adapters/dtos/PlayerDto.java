package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import java.util.Optional;

public record PlayerDto(String player) {
    public String toPlayer() {
        return Optional.ofNullable(player)
                .filter(name -> !name.isBlank())
                .orElseThrow(() -> new IllegalArgumentException("Missing player"));
    }
}
