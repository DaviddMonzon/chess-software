package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Move;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class MakeMoveUseCase {
    private final MatchGateway matches;

    public MakeMoveUseCase(MatchGateway matches) {
        this.matches = matches;
    }

    public void execute(String token, String id, Move move) {
        matches.move(token, id, move);
    }
}
