package software.ulpgc.chess.playerservice.architecture.usecases;

import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;

public class RetrievePlayerUseCase {
    private final PlayerStore store;

    public RetrievePlayerUseCase(PlayerStore store) {
        this.store = store;
    }

    public Player execute(String nickname) {
        return store.load(nickname).orElseThrow(() -> new PlayerNotFoundException(nickname));
    }
}
