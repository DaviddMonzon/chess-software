package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

public class ResignMatchUseCase {
    private final MatchStore store;
    private final GameGateway gateway;

    public ResignMatchUseCase(MatchStore store, GameGateway gateway) {
        this.store = store;
        this.gateway = gateway;
    }

    public synchronized String execute(String id, String player) {
        Match match = store.load(id).orElseThrow(() -> new MatchNotFoundException(id));
        if (match.isAwaitingOpponent()) throw new AwaitingOpponentException(id);
        if (match.isFinished()) throw new GameOverException(id);
        Color color = match.colorOf(player).orElseThrow(() -> new NotAPlayerException(player));
        String status = gateway.resign(match.gameId(), color);
        store.save(match.finishedWith(GameResult.resignationOf(color)));
        return status;
    }
}
