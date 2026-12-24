package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Game;
import software.ulpgc.chess.webapp.architecture.model.GameStatus;
import software.ulpgc.chess.webapp.architecture.model.Move;

import java.util.List;
import java.util.Map;

public record GameJson(List<MoveJson> moves, Map<String, String> board, String turn, String status, List<MoveJson> legalMoves) {
    public Game toGame() {
        return new Game(movesOf(moves), board, Color.valueOf(turn), GameStatus.valueOf(status), movesOf(legalMoves));
    }

    private static List<Move> movesOf(List<MoveJson> moves) {
        return moves.stream().map(MoveJson::toMove).toList();
    }
}
