package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class RetrieveMatchUseCase {
    private final MatchStore store;
    private final GameGateway games;
    private final MatchCompletion completion;
    private final MatchLocks locks;

    public RetrieveMatchUseCase(MatchStore store, GameGateway games, MatchCompletion completion, MatchLocks locks) {
        this.store = store;
        this.games = games;
        this.completion = completion;
        this.locks = locks;
    }

    public Match execute(String id) {
        synchronized (locks.of(id)) {
            Match match = store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
            return match.isInProgress() ? completion.completeIfOver(match, games.overview(match.gameId())) : match;
        }
    }
}
