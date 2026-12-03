package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Color;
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
        if (match.isAwaitingOpponent()) throw new IllegalStateException("Match is awaiting opponent");
        Color color = match.colorOf(player).orElseThrow(() -> new IllegalArgumentException("Not a player of this match"));
        if (color != gateway.turn(match.gameId())) throw new IllegalArgumentException("Not your turn");
        return gateway.move(match.gameId(), move);
    }
}
