package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Rank;

import static software.ulpgc.chess.gameservice.architecture.model.Color.White;

public class PromotionRule implements Rule {
    private final Position position;

    public PromotionRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean allows(Move move) {
        return position.board().pieceAt(move.from())
                .map(piece -> reachesLastRank(piece, move) ? isValidPromotion(piece, move) : move.promotion().isEmpty())
                .orElse(false);
    }

    private boolean reachesLastRank(Piece piece, Move move) {
        return piece.isPawn() && move.to().rank() == (piece.color() == White ? Rank.R8 : Rank.R1);
    }

    private boolean isValidPromotion(Piece pawn, Move move) {
        return move.promotion()
                .filter(piece -> piece.color() == pawn.color())
                .filter(piece -> piece.isQueen() || piece.isRook() || piece.isBishop() || piece.isKnight())
                .isPresent();
    }
}
