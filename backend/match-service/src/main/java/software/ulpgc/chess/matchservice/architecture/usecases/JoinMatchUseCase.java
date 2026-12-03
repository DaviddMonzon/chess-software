package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class JoinMatchUseCase {
    private final MatchStore store;

    public JoinMatchUseCase(MatchStore store) {
        this.store = store;
    }

    public synchronized void execute(String id, String black) {
        store.save(store.load(id).orElseThrow(() -> new MatchNotFoundException(id)).joinedBy(black));
    }
}
