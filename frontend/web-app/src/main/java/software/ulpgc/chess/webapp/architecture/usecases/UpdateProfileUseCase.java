package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;

public class UpdateProfileUseCase {
    private final UserGateway users;

    public UpdateProfileUseCase(UserGateway users) {
        this.users = users;
    }

    public void execute(String token, Profile profile) {
        users.update(token, profile);
    }
}
