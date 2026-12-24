package software.ulpgc.chess.webapp.architecture.model;

import java.util.List;

public record MatchState(Match match, Game game, List<String> sanMoves) {
}
