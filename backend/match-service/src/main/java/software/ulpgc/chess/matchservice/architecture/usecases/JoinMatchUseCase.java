package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class JoinMatchUseCase {
    private final MatchStore store;

    public JoinMatchUseCase(MatchStore store) {
        this.store = store;
    }

    public void execute(String id, String black) {
        synchronized (store) {
            Match match = store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
            if (!match.isAwaitingOpponent()) throw new MatchFullException();
            store.save(match.joinedBy(black));
        }
    }
}
