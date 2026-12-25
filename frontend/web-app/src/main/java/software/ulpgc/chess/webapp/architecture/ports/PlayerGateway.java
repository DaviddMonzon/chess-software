package software.ulpgc.chess.webapp.architecture.ports;

import software.ulpgc.chess.webapp.architecture.model.Player;

import java.util.List;
import java.util.Optional;

public interface PlayerGateway {
    List<Player> ranking();

    Optional<Player> byNickname(String nickname);
}
