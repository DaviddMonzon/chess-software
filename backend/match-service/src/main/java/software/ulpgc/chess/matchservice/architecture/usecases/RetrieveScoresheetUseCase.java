package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class RetrieveScoresheetUseCase {
    private final MatchStore store;
    private final GameGateway games;

    public RetrieveScoresheetUseCase(MatchStore store, GameGateway games) {
        this.store = store;
        this.games = games;
    }

    public String execute(String id) {
        return games.scoresheet(store.load(id).orElseThrow(() -> new MatchNotFoundException(id)));
    }
}
