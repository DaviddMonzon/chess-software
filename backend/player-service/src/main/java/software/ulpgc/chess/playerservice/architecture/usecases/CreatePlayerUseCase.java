package software.ulpgc.chess.playerservice.architecture.usecases;

import software.ulpgc.chess.playerservice.architecture.model.Player;
import software.ulpgc.chess.playerservice.architecture.model.SkillLevel;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;

public class CreatePlayerUseCase {
    private final PlayerStore store;

    public CreatePlayerUseCase(PlayerStore store) {
        this.store = store;
    }

    public Player execute(String nickname, SkillLevel level) {
        synchronized (store) {
            Player player = Player.of(nickname, level);
            if (store.load(nickname).isPresent()) throw new PlayerAlreadyExistsException(nickname);
            store.save(player);
            return player;
        }
    }
}
