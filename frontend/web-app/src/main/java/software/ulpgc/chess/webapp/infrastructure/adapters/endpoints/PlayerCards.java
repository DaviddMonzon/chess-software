package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.model.PublicProfile;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePlayerUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePublicProfileUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PlayerCard;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.SpanishText;

public class PlayerCards {
    private final RetrievePublicProfileUseCase retrievePublicProfile;
    private final RetrievePlayerUseCase retrievePlayer;

    public PlayerCards(RetrievePublicProfileUseCase retrievePublicProfile, RetrievePlayerUseCase retrievePlayer) {
        this.retrievePublicProfile = retrievePublicProfile;
        this.retrievePlayer = retrievePlayer;
    }

    public PlayerCard of(String nickname, Color color) {
        String photoUrl = retrievePublicProfile.execute(nickname).flatMap(PublicProfile::photoUrl).orElse("");
        return new PlayerCard(nickname, SpanishText.initialOf(nickname), photoUrl, retrievePlayer.execute(nickname).map(Player::rating).orElse(0), color.name());
    }
}
