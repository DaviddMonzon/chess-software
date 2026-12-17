package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

import java.util.Comparator;
import java.util.List;

public class RetrieveWaitingMatchesUseCase {
    private final MatchStore store;

    public RetrieveWaitingMatchesUseCase(MatchStore store) {
        this.store = store;
    }

    public List<Match> execute() {
        return store.loadAwaitingOpponent().stream().filter(match -> !match.isFinished()).sorted(Comparator.comparing(Match::createdAt)).toList();
    }
}
