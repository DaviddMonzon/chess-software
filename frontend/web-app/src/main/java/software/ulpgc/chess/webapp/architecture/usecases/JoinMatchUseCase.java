package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class JoinMatchUseCase {
    private final MatchGateway matches;

    public JoinMatchUseCase(MatchGateway matches) {
        this.matches = matches;
    }

    public void execute(String token, String id) {
        matches.join(token, id);
    }
}
