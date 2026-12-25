package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Game;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.MatchState;
import software.ulpgc.chess.webapp.architecture.model.Scoresheet;
import software.ulpgc.chess.webapp.architecture.ports.GameGateway;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

import java.util.List;
import java.util.Optional;

public class RetrieveMatchStateUseCase {
    private final MatchGateway matches;
    private final GameGateway games;

    public RetrieveMatchStateUseCase(MatchGateway matches, GameGateway games) {
        this.matches = matches;
        this.games = games;
    }

    public Optional<MatchState> execute(String id) {
        return matches.byId(id).map(this::stateOf);
    }

    private MatchState stateOf(Match match) {
        Game game = games.byId(match.gameId());
        return new MatchState(match, game, game.moves().isEmpty() ? List.of() : new Scoresheet(matches.scoresheetOf(match.id())).sanMoves());
    }
}
