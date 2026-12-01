package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Optional;

public class CaptureRule implements Rule {
    private final Position position;

    public CaptureRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean allows(Move move) {
        return colorAt(move.to()).isEmpty() || !colorAt(move.to()).equals(colorAt(move.from()));
    }

    private Optional<Color> colorAt(Square square) {
        return position.board().pieceAt(square).map(Piece::color);
    }
}
