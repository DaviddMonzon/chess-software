package software.ulpgc.chess.gameservice.architecture.model;

import java.util.Arrays;
import java.util.Optional;

public enum CastlingRight {
    WhiteKingside(Move.of("e1", "g1"), Move.of("h1", "f1")),
    WhiteQueenside(Move.of("e1", "c1"), Move.of("a1", "d1")),
    BlackKingside(Move.of("e8", "g8"), Move.of("h8", "f8")),
    BlackQueenside(Move.of("e8", "c8"), Move.of("a8", "d8"));

    private final Move kingMove;
    private final Move rookMove;

    CastlingRight(Move kingMove, Move rookMove) {
        this.kingMove = kingMove;
        this.rookMove = rookMove;
    }

    public Move kingMove() {
        return kingMove;
    }

    public Move rookMove() {
        return rookMove;
    }

    public boolean involves(Square square) {
        return square.equals(kingMove.from()) || square.equals(rookMove.from());
    }

    public static Optional<CastlingRight> of(Move kingMove) {
        return Arrays.stream(values()).filter(right -> right.kingMove.equals(kingMove)).findFirst();
    }
}
