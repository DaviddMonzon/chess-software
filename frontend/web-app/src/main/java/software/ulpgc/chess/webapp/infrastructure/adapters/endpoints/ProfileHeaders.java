package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import software.ulpgc.chess.webapp.architecture.model.PlayerProfile;
import software.ulpgc.chess.webapp.architecture.model.PublicProfile;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePlayerProfileUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.HistoryRow;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PlayerPanel;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.ProfileHeader;

import java.util.Optional;

public class ProfileHeaders {
    private final RetrievePlayerProfileUseCase retrievePlayerProfile;
    private final Site site;

    public ProfileHeaders(RetrievePlayerProfileUseCase retrievePlayerProfile, Site site) {
        this.retrievePlayerProfile = retrievePlayerProfile;
        this.site = site;
    }

    public Optional<ProfileHeader> of(String nickname) {
        return retrievePlayerProfile.execute(nickname).map(this::headerOf);
    }

    private ProfileHeader headerOf(PlayerProfile profile) {
        PlayerPanel stats = PlayerPanel.of(profile.player());
        return new ProfileHeader(stats.nickname(), profile.profile().map(PublicProfile::name).orElse(""), profile.profile().flatMap(PublicProfile::photoUrl).orElse(""), stats,
                profile.history().stream().map(match -> HistoryRow.of(match, stats.nickname(), site.text())).toList());
    }
}
