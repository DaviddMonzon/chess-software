package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

import java.util.Comparator;
import java.util.List;

public class RetrieveMatchHistoryUseCase {
    private final MatchStore store;

    public RetrieveMatchHistoryUseCase(MatchStore store) {
        this.store = store;
    }

    public List<Match> execute(String player) {
        return store.loadByPlayer(player).stream().sorted(Comparator.comparing(Match::createdAt).reversed()).toList();
    }
}
