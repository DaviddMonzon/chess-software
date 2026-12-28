package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameOverview;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.model.Move;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class MakeMoveUseCase {
    private final MatchStore store;
    private final GameGateway games;
    private final MatchCompletion completion;
    private final MatchLocks locks;

    public MakeMoveUseCase(MatchStore store, GameGateway games, MatchCompletion completion, MatchLocks locks) {
        this.store = store;
        this.games = games;
        this.completion = completion;
        this.locks = locks;
    }

    public String execute(String id, String player, Move move) {
        synchronized (locks.of(id)) {
            Match match = store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
            if (match.isAwaitingOpponent()) throw new AwaitingOpponentException();
            GameOverview game = games.overview(match.gameId());
            if (completion.completeIfOver(match, game).isFinished()) throw new GameOverException();
            Color color = match.colorOf(player).orElseThrow(NotAPlayerException::new);
            if (color != game.turn()) throw new NotYourTurnException();
            String status = games.move(match.gameId(), move);
            completion.completeIfOver(match, games.overview(match.gameId()));
            return status;
        }
    }
}
