package software.ulpgc.chess.playerservice.architecture.ports;

import software.ulpgc.chess.playerservice.architecture.model.Player;

import java.util.List;
import java.util.Optional;

public interface PlayerStore {
    Optional<Player> load(String nickname);

    List<Player> loadAll();

    void save(Player player);

    boolean isRecorded(String matchId);

    void record(String matchId, Player white, Player black);
}
