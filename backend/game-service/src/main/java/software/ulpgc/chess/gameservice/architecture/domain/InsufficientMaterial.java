package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Map;
import java.util.stream.Stream;

public class InsufficientMaterial {
    private final Board board;

    public InsufficientMaterial(Board board) {
        this.board = board;
    }

    public boolean exists() {
        return hasAtMostOneMinorPiece() || hasOnlyBishopsOnSquaresOfTheSameColor();
    }

    private boolean hasAtMostOneMinorPiece() {
        return piecesBesidesKings().count() <= 1 && piecesBesidesKings().allMatch(InsufficientMaterial::isMinorPiece);
    }

    private boolean hasOnlyBishopsOnSquaresOfTheSameColor() {
        return piecesBesidesKings().allMatch(Piece::isBishop) && squaresBesidesKings().map(Square::isLight).distinct().count() == 1;
    }

    private Stream<Piece> piecesBesidesKings() {
        return besidesKings().map(Map.Entry::getValue);
    }

    private Stream<Square> squaresBesidesKings() {
        return besidesKings().map(Map.Entry::getKey);
    }

    private Stream<Map.Entry<Square, Piece>> besidesKings() {
        return board.pieces().entrySet().stream().filter(entry -> !entry.getValue().isKing());
    }

    private static boolean isMinorPiece(Piece piece) {
        return piece.isBishop() || piece.isKnight();
    }
}
