package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class NextPosition {
    private final Position position;

    public NextPosition(Position position) {
        this.position = position;
    }

    public Position after(Move move) {
        return new Position(new NextBoard(position).after(move), new NextState(position).after(move));
    }
}
