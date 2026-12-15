package software.ulpgc.chess.gameservice.architecture.domain.notation;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.Optional;

public class CaptureIndicator {
    private final Position position;
    private final Move move;

    public CaptureIndicator(Position position, Move move) {
        this.position = position;
        this.move = move;
    }

    public String text() {
        return isCapture() ? "x" : "";
    }

    private boolean isCapture() {
        return position.board().pieceAt(move.to()).isPresent() || isEnPassant();
    }

    private boolean isEnPassant() {
        return position.board().pieceAt(move.from()).filter(Piece::isPawn).isPresent()
                && position.state().enPassantTarget().equals(Optional.of(move.to()));
    }
}
