package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.PlayerProfile;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;

import java.util.Optional;

public class RetrievePlayerProfileUseCase {
    private final UserGateway users;
    private final PlayerGateway players;
    private final MatchGateway matches;

    public RetrievePlayerProfileUseCase(UserGateway users, PlayerGateway players, MatchGateway matches) {
        this.users = users;
        this.players = players;
        this.matches = matches;
    }

    public Optional<PlayerProfile> execute(String nickname) {
        return players.byNickname(nickname).map(player -> new PlayerProfile(player, users.byNickname(player.nickname()), matches.historyOf(player.nickname())));
    }
}
