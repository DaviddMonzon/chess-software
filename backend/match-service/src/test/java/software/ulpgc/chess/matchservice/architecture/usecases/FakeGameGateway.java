package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.Move;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;

public class FakeGameGateway implements GameGateway {
    private final Color turn;

    public FakeGameGateway(Color turn) {
        this.turn = turn;
    }

    @Override
    public String create() {
        return "g1";
    }

    @Override
    public Color turn(String gameId) {
        return turn;
    }

    @Override
    public String move(String gameId, Move move) {
        return "InProgress";
    }
}
