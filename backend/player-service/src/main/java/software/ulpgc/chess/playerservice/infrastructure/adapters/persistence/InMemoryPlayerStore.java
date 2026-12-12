package software.ulpgc.chess.playerservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPlayerStore implements PlayerStore {
    private final Map<String, Player> players = new ConcurrentHashMap<>();

    @Override
    public Optional<Player> load(String nickname) {
        return Optional.ofNullable(players.get(keyOf(nickname)));
    }

    @Override
    public void save(Player player) {
        players.put(keyOf(player.nickname()), player);
    }

    private static String keyOf(String nickname) {
        return nickname.toLowerCase(Locale.ROOT);
    }
}
