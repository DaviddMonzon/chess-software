package software.ulpgc.chess.gameservice.architecture.model;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public record Game(List<Move> moves, Optional<Color> resignedBy) {
    public Game {
        moves = List.copyOf(moves);
    }

    public static Game initial() {
        return new Game(List.of(), Optional.empty());
    }

    public Game with(Move move) {
        return new Game(Stream.concat(moves.stream(), Stream.of(move)).toList(), resignedBy);
    }

    public Game resign(Color color) {
        return new Game(moves, Optional.of(color));
    }
}
