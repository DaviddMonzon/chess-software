package software.ulpgc.chess.playerservice.architecture.usecases;

import software.ulpgc.chess.playerservice.architecture.domain.RatedGame;
import software.ulpgc.chess.playerservice.architecture.model.GameResult;
import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;

public class RecordResultUseCase {
    private final PlayerStore store;

    public RecordResultUseCase(PlayerStore store) {
        this.store = store;
    }

    public RatedGame execute(String white, String black, GameResult result) {
        synchronized (store) {
            if (white.equalsIgnoreCase(black)) throw new IllegalArgumentException("A player cannot play against themselves: " + white);
            RatedGame game = new RatedGame(playerNamed(white), playerNamed(black), result);
            store.save(game.updatedWhite());
            store.save(game.updatedBlack());
            return game;
        }
    }

    private Player playerNamed(String nickname) {
        return store.load(nickname).orElseThrow(() -> new PlayerNotFoundException(nickname));
    }
}
