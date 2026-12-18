package software.ulpgc.chess.playerservice.architecture.usecases;

import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;

import java.util.Comparator;
import java.util.List;

public class RetrieveRankingUseCase {
    private static final int RANKING_SIZE = 100;
    private static final Comparator<Player> BY_RATING = Comparator.comparingInt(Player::rating).reversed()
            .thenComparing(Player::nickname, String.CASE_INSENSITIVE_ORDER);
    private final PlayerStore store;

    public RetrieveRankingUseCase(PlayerStore store) {
        this.store = store;
    }

    public List<Player> execute() {
        return store.loadAll().stream()
                .filter(player -> player.gamesPlayed() > 0)
                .sorted(BY_RATING)
                .limit(RANKING_SIZE)
                .toList();
    }
}
