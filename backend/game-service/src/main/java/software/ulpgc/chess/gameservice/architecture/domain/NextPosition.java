package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public record NextPosition(Position position) {
    public Position after(Move move) {
        return new Position(new NextBoard(position).after(move), new NextState(position).after(move));
    }
}
