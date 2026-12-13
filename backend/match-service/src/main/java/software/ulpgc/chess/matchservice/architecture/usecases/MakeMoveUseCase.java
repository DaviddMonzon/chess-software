package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.model.Move;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class MakeMoveUseCase {
    private final MatchStore store;
    private final GameGateway gateway;

    public MakeMoveUseCase(MatchStore store, GameGateway gateway) {
        this.store = store;
        this.gateway = gateway;
    }

    public synchronized String execute(String id, String player, Move move) {
        Match match = store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
        if (match.isAwaitingOpponent()) throw new AwaitingOpponentException(id);
        if (match.isFinished()) throw new GameOverException(id);
        Color color = match.colorOf(player).orElseThrow(() -> new NotAPlayerException(player));
        if (color != gateway.turn(match.gameId())) throw new NotYourTurnException(player);
        String status = gateway.move(match.gameId(), move);
        GameResult.afterMove(status, color).ifPresent(result -> store.save(match.finishedWith(result)));
        return status;
    }
}
