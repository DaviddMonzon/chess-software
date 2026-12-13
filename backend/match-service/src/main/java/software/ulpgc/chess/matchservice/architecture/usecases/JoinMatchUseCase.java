package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class JoinMatchUseCase {
    private final MatchStore store;

    public JoinMatchUseCase(MatchStore store) {
        this.store = store;
    }

    public synchronized void execute(String id, String black) {
        Match match = store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
        if (!match.isAwaitingOpponent()) throw new MatchFullException(id);
        store.save(match.joinedBy(black));
    }
}
