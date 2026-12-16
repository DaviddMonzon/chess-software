package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Piece;

import java.util.stream.Stream;

public class InsufficientMaterial {
    private final Board board;

    public InsufficientMaterial(Board board) {
        this.board = board;
    }

    public boolean exists() {
        return piecesBesidesKings().count() <= 1 && piecesBesidesKings().allMatch(InsufficientMaterial::isMinorPiece);
    }

    private Stream<Piece> piecesBesidesKings() {
        return board.pieces().values().stream().filter(piece -> !piece.isKing());
    }

    private static boolean isMinorPiece(Piece piece) {
        return piece.isBishop() || piece.isKnight();
    }
}
