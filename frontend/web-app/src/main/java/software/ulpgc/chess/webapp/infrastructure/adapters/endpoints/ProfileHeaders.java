package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import software.ulpgc.chess.webapp.architecture.model.PublicProfile;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.HistoryRow;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PlayerPanel;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.ProfileHeader;

import java.util.Optional;

public class ProfileHeaders {
    private final UserGateway users;
    private final PlayerGateway players;
    private final MatchGateway matches;
    private final Site site;

    public ProfileHeaders(UserGateway users, PlayerGateway players, MatchGateway matches, Site site) {
        this.users = users;
        this.players = players;
        this.matches = matches;
        this.site = site;
    }

    public Optional<ProfileHeader> of(String nickname) {
        return players.byNickname(nickname).map(player -> headerOf(PlayerPanel.of(player), users.byNickname(player.nickname())));
    }

    private ProfileHeader headerOf(PlayerPanel stats, Optional<PublicProfile> profile) {
        return new ProfileHeader(stats.nickname(), profile.map(PublicProfile::name).orElse(""), profile.flatMap(PublicProfile::photoUrl).orElse(""), stats,
                matches.historyOf(stats.nickname()).stream().map(match -> HistoryRow.of(match, stats.nickname(), site.text())).toList());
    }
}
