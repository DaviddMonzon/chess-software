package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.CastlingRight;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;

public class CastlingRule implements Rule {
    private final Position position;

    public CastlingRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean allows(Move move) {
        return position.board().pieceAt(move.from())
                .filter(Piece::isKing)
                .flatMap(king -> CastlingRight.of(move).filter(right -> isAvailable(right, king.color())))
                .isPresent();
    }

    private boolean isAvailable(CastlingRight right, Color color) {
        return position.state().castlingRights().contains(right)
                && isOwnRookOn(right.rookMove().from(), color)
                && position.board().isPathClear(right.kingMove().from(), right.rookMove().from())
                && isSafe(right.kingMove().from(), color)
                && isSafe(right.kingMove().from().towards(right.kingMove().to()), color);
    }

    private boolean isOwnRookOn(Square square, Color color) {
        return position.board().pieceAt(square).filter(Piece::isRook).filter(piece -> piece.color() == color).isPresent();
    }

    private boolean isSafe(Square square, Color color) {
        return !new AttackDetector(position, color.opposite()).isAttacked(square);
    }
}
