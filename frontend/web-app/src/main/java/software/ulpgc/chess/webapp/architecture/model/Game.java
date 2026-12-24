package software.ulpgc.chess.webapp.architecture.model;

import java.util.List;
import java.util.Map;

public record Game(List<Move> moves, Map<String, String> board, Color turn, GameStatus status, List<Move> legalMoves) {
}
