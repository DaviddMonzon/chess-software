package software.ulpgc.chess.gameservice.architecture.model;

import java.util.List;

public record GameOverview(List<Move> moves, Board board, Color turn, GameStatus status, List<Move> legalMoves) {
    public GameOverview {
        moves = List.copyOf(moves);
        legalMoves = List.copyOf(legalMoves);
    }
}
