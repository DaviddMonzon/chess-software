package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;

public class RetrieveProfileUseCase {
    private final UserGateway users;

    public RetrieveProfileUseCase(UserGateway users) {
        this.users = users;
    }

    public Profile execute(String token) {
        return users.current(token);
    }
}
