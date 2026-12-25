package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.model.Room;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;

import java.util.List;

public class RetrieveRoomsUseCase {
    private final MatchGateway matches;
    private final PlayerGateway players;

    public RetrieveRoomsUseCase(MatchGateway matches, PlayerGateway players) {
        this.matches = matches;
        this.players = players;
    }

    public List<Room> execute() {
        return matches.waiting().stream().map(match -> new Room(match, players.byNickname(match.white()).map(Player::rating).orElse(0))).toList();
    }
}
