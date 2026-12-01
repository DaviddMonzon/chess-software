package software.ulpgc.chess.gameservice.architecture.model;

import java.util.List;

public record GameOverview(List<Move> moves, Board board, Color turn, GameStatus status) {
    public GameOverview {
        moves = List.copyOf(moves);
    }
}
