package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import software.ulpgc.chess.webapp.architecture.model.Move;

import java.util.Optional;

public record MoveJson(String from, String to, String promotion) {
    public static MoveJson of(Move move) {
        return new MoveJson(move.from(), move.to(), move.promotion().orElse(null));
    }

    public Move toMove() {
        return new Move(from, to, Optional.ofNullable(promotion));
    }
}
