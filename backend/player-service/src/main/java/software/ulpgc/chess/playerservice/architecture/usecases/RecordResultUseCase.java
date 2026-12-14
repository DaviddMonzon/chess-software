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

    public RatedGame execute(String matchId, String white, String black, GameResult result) {
        synchronized (store) {
            if (white.equalsIgnoreCase(black)) throw new IllegalArgumentException("A player cannot play against themselves: " + white);
            if (store.isRecorded(matchId)) throw new ResultAlreadyRecordedException(matchId);
            RatedGame game = new RatedGame(playerNamed(white), playerNamed(black), result);
            store.record(matchId, game.updatedWhite(), game.updatedBlack());
            return game;
        }
    }

    private Player playerNamed(String nickname) {
        return store.load(nickname).orElseThrow(() -> new PlayerNotFoundException(nickname));
    }
}
