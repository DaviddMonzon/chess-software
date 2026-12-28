package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameOverview;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class ResignMatchUseCase {
    private final MatchStore store;
    private final GameGateway games;
    private final MatchCompletion completion;
    private final MatchLocks locks;

    public ResignMatchUseCase(MatchStore store, GameGateway games, MatchCompletion completion, MatchLocks locks) {
        this.store = store;
        this.games = games;
        this.completion = completion;
        this.locks = locks;
    }

    public Match execute(String id, String player) {
        synchronized (locks.of(id)) {
            Match match = store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
            if (match.isFinished()) throw new GameOverException();
            Color color = match.colorOf(player).orElseThrow(NotAPlayerException::new);
            if (match.isAwaitingOpponent()) return abort(match);
            GameOverview game = games.overview(match.gameId());
            if (completion.completeIfOver(match, game).isFinished()) throw new GameOverException();
            return game.hasMoves() ? resign(match, color) : abort(match);
        }
    }

    private Match resign(Match match, Color color) {
        games.resign(match.gameId(), color);
        return completion.completeIfOver(match, games.overview(match.gameId()));
    }

    private Match abort(Match match) {
        return completion.complete(match, GameResult.Aborted);
    }
}
