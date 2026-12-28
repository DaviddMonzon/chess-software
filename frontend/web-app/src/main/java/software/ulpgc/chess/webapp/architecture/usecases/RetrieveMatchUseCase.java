package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

import java.util.Optional;

public class RetrieveMatchUseCase {
    private final MatchGateway matches;

    public RetrieveMatchUseCase(MatchGateway matches) {
        this.matches = matches;
    }

    public Optional<Match> execute(String id) {
        return matches.byId(id);
    }
}
