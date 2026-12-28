package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class CreateRoomUseCase {
    private final MatchGateway matches;

    public CreateRoomUseCase(MatchGateway matches) {
        this.matches = matches;
    }

    public String execute(String token) {
        return matches.create(token);
    }
}
