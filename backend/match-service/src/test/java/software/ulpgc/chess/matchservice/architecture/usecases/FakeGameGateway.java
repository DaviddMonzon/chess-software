package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.Move;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;

public class FakeGameGateway implements GameGateway {
    private final Color turn;
    private final String moveStatus;
    private String movedGameId;
    private Move movedMove;
    private Color resignedColor;

    public FakeGameGateway(Color turn) {
        this(turn, "Ongoing");
    }

    public FakeGameGateway(Color turn, String moveStatus) {
        this.turn = turn;
        this.moveStatus = moveStatus;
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
        this.movedGameId = gameId;
        this.movedMove = move;
        return moveStatus;
    }

    @Override
    public String resign(String gameId, Color color) {
        this.resignedColor = color;
        return color + "Resigned";
    }

    public String movedGameId() {
        return movedGameId;
    }

    public Move movedMove() {
        return movedMove;
    }

    public Color resignedColor() {
        return resignedColor;
    }
}
