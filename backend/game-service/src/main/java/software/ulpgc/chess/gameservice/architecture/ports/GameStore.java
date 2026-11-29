package software.ulpgc.chess.gameservice.architecture.ports;

import software.ulpgc.chess.gameservice.architecture.model.Game;

import java.util.Optional;

public interface GameStore {
    Optional<Game> load(String id);

    void save(String id, Game game);
}
