package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class RetrieveMatchUseCase {
    private final MatchStore store;

    public RetrieveMatchUseCase(MatchStore store) {
        this.store = store;
    }

    public Match execute(String id) {
        return store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
    }
}
