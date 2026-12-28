package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class ResignMatchUseCase {
    private final MatchGateway matches;

    public ResignMatchUseCase(MatchGateway matches) {
        this.matches = matches;
    }

    public void execute(String token, String id) {
        matches.resign(token, id);
    }
}
