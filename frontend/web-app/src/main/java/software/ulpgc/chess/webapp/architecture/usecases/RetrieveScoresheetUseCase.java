package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class RetrieveScoresheetUseCase {
    private final MatchGateway matches;

    public RetrieveScoresheetUseCase(MatchGateway matches) {
        this.matches = matches;
    }

    public String execute(String id) {
        return matches.scoresheetOf(id);
    }
}
