package software.ulpgc.chess.webapp.infrastructure;

import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.webapp.architecture.ports.GameGateway;
import software.ulpgc.chess.webapp.architecture.ports.LichessGateway;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;

public record Gateways(AuthenticationGateway authentication, UserGateway users, PlayerGateway players, MatchGateway matches, GameGateway games, LichessGateway lichess) {
}
