package software.ulpgc.chess.gameservice.architecture.domain.notation;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class CapturingPawnOriginFile {
    private final Position position;
    private final Move move;

    public CapturingPawnOriginFile(Position position, Move move) {
        this.position = position;
        this.move = move;
    }

    public String text() {
        return isPawnCapture() ? String.valueOf(move.from().file().symbol()) : "";
    }

    private boolean isPawnCapture() {
        return position.board().pieceAt(move.from()).filter(Piece::isPawn).isPresent() && move.fileOffset() != 0;
    }
}
