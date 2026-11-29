package software.ulpgc.chess.gameservice.architecture.model;

import java.util.List;
import java.util.stream.Stream;

public record Game(List<Move> moves) {
    public Game {
        moves = List.copyOf(moves);
    }

    public static Game initial() {
        return new Game(List.of());
    }

    public Game with(Move move) {
        return new Game(Stream.concat(moves.stream(), Stream.of(move)).toList());
    }
}
