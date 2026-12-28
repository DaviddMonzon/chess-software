package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.PublicProfile;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;

import java.util.Optional;

public class RetrievePublicProfileUseCase {
    private final UserGateway users;

    public RetrievePublicProfileUseCase(UserGateway users) {
        this.users = users;
    }

    public Optional<PublicProfile> execute(String nickname) {
        return users.byNickname(nickname);
    }
}
