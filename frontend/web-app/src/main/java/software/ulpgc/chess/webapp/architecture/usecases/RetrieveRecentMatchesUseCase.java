package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

import java.util.List;

public class RetrieveRecentMatchesUseCase {
    private static final int RECENT = 5;
    private final MatchGateway matches;

    public RetrieveRecentMatchesUseCase(MatchGateway matches) {
        this.matches = matches;
    }

    public List<Match> execute(String nickname) {
        return matches.historyOf(nickname).stream().filter(Match::isFinished).limit(RECENT).toList();
    }
}
