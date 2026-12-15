package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.matchservice.architecture.model.Move;

import java.util.Optional;

public record MoveDto(String from, String to, String promotion) {
    public Move toMove() {
        return new Move(from, to, Optional.ofNullable(promotion));
    }
}
