package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.GameOverview;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;
import software.ulpgc.chess.matchservice.architecture.ports.PlayerGateway;

public class MatchCompletion {
    private final MatchStore store;
    private final PlayerGateway players;

    public MatchCompletion(MatchStore store, PlayerGateway players) {
        this.store = store;
        this.players = players;
    }

    public Match completeIfOver(Match match, GameOverview game) {
        if (match.isFinished()) return match;
        return GameResult.of(game).map(result -> complete(match, result)).orElse(match);
    }

    public Match complete(Match match, GameResult result) {
        if (result.isRated()) players.record(match.id(), match.white(), match.black().orElseThrow(), result);
        Match finished = match.finishedWith(result);
        store.save(finished);
        return finished;
    }
}
