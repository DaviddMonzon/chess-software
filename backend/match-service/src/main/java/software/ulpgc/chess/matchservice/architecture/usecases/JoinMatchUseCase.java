package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;
import software.ulpgc.chess.matchservice.architecture.ports.PlayerGateway;

public class JoinMatchUseCase {
    private final MatchStore store;
    private final PlayerGateway players;
    private final MatchLocks locks;

    public JoinMatchUseCase(MatchStore store, PlayerGateway players, MatchLocks locks) {
        this.store = store;
        this.players = players;
        this.locks = locks;
    }

    public void execute(String id, String black) {
        if (!players.exists(black)) throw new PlayerNotFoundException(black);
        synchronized (locks.of(id)) {
            Match match = store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
            if (match.isFinished()) throw new GameOverException();
            if (!match.isAwaitingOpponent()) throw new MatchFullException();
            if (match.white().equals(black)) throw new OwnMatchException();
            store.save(match.joinedBy(black));
        }
    }
}
