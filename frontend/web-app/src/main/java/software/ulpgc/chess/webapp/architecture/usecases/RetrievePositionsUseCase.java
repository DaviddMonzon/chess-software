package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.GameGateway;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RetrievePositionsUseCase {
    private final MatchGateway matches;
    private final GameGateway games;

    public RetrievePositionsUseCase(MatchGateway matches, GameGateway games) {
        this.matches = matches;
        this.games = games;
    }

    public Optional<List<Map<String, String>>> execute(String id) {
        return matches.byId(id).map(match -> games.positionsOf(match.gameId()));
    }
}
