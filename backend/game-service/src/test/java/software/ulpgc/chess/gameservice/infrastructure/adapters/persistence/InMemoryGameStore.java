package software.ulpgc.chess.gameservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryGameStore implements GameStore {
    private final Map<String, Game> games = new ConcurrentHashMap<>();

    @Override
    public Optional<Game> load(String id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public void save(String id, Game game) {
        games.put(id, game);
    }
}
