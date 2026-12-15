package software.ulpgc.chess.gameservice.architecture.domain.notation;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public class CastlingNotation {
    private final Position position;
    private final Move move;

    public CastlingNotation(Position position, Move move) {
        this.position = position;
        this.move = move;
    }

    public boolean isCastling() {
        return position.board().pieceAt(move.from()).filter(Piece::isKing).isPresent() && Math.abs(move.fileOffset()) == 2;
    }

    public String text() {
        return move.fileOffset() > 0 ? "O-O" : "O-O-O";
    }
}
