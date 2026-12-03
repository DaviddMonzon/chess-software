package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.matchservice.architecture.model.Move;

import java.util.Optional;

public record MoveDto(String player, String from, String to, String promotion) {
    public String toPlayer() {
        return new PlayerDto(player).toPlayer();
    }

    public Move toMove() {
        return new Move(from, to, Optional.ofNullable(promotion));
    }
}
