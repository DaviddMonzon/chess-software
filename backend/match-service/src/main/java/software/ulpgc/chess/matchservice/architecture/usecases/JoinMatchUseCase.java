package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;
import software.ulpgc.chess.matchservice.architecture.ports.PlayerGateway;

public class JoinMatchUseCase {
    private final MatchStore store;
    private final PlayerGateway players;

    public JoinMatchUseCase(MatchStore store, PlayerGateway players) {
        this.store = store;
        this.players = players;
    }

    public void execute(String id, String black) {
        if (!players.exists(black)) throw new PlayerNotFoundException(black);
        synchronized (store) {
            Match match = store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
            if (match.isFinished()) throw new GameOverException();
            if (!match.isAwaitingOpponent()) throw new MatchFullException();
            if (match.white().equals(black)) throw new OwnMatchException();
            store.save(match.joinedBy(black));
        }
    }
}
