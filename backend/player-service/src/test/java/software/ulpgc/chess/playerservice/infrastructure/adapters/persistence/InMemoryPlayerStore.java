package software.ulpgc.chess.playerservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPlayerStore implements PlayerStore {
    private final Map<String, Player> players = new ConcurrentHashMap<>();
    private final Set<String> recordedMatches = ConcurrentHashMap.newKeySet();

    @Override
    public Optional<Player> load(String nickname) {
        return Optional.ofNullable(players.get(keyOf(nickname)));
    }

    @Override
    public List<Player> loadAll() {
        return List.copyOf(players.values());
    }

    @Override
    public void save(Player player) {
        players.put(keyOf(player.nickname()), player);
    }

    @Override
    public boolean isRecorded(String matchId) {
        return recordedMatches.contains(matchId);
    }

    @Override
    public void record(String matchId, Player white, Player black) {
        if (!recordedMatches.add(matchId)) throw new IllegalStateException("Result already recorded for match: " + matchId);
        save(white);
        save(black);
    }

    private static String keyOf(String nickname) {
        return nickname.toLowerCase(Locale.ROOT);
    }
}
