package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.model.PublicProfile;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PlayerCard;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.SpanishText;

public class PlayerCards {
    private final UserGateway users;
    private final PlayerGateway players;

    public PlayerCards(UserGateway users, PlayerGateway players) {
        this.users = users;
        this.players = players;
    }

    public PlayerCard of(String nickname, Color color) {
        String photoUrl = users.byNickname(nickname).flatMap(PublicProfile::photoUrl).orElse("");
        return new PlayerCard(nickname, SpanishText.initialOf(nickname), photoUrl, players.byNickname(nickname).map(Player::rating).orElse(0), color.name());
    }
}
