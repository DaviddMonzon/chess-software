package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Ranking;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;

public class RetrieveRankingUseCase {
    private final PlayerGateway players;

    public RetrieveRankingUseCase(PlayerGateway players) {
        this.players = players;
    }

    public Ranking execute() {
        return new Ranking(players.ranking());
    }
}
