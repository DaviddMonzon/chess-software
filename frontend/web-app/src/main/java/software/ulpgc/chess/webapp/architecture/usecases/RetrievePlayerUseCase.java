package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;

import java.util.Optional;

public class RetrievePlayerUseCase {
    private final PlayerGateway players;

    public RetrievePlayerUseCase(PlayerGateway players) {
        this.players = players;
    }

    public Optional<Player> execute(String nickname) {
        return players.byNickname(nickname);
    }
}
