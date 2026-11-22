package software.ulpgc.chess.gameservice.architecture.model;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

public record State(Color turn, Set<CastlingRight> castlingRights, Optional<Square> enPassantTarget) {
    public State {
        castlingRights = Set.copyOf(castlingRights);
    }

    public State(Color turn, Set<CastlingRight> castlingRights) {
        this(turn, castlingRights, Optional.empty());
    }

    public static State initial() {
        return new State(Color.White, EnumSet.allOf(CastlingRight.class));
    }
}
