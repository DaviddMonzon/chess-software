package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Rank;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Optional;

public record PawnRule(Position position, Color color) implements Rule {
    @Override
    public boolean allows(Move move) {
        return isAdvance(move) || isDoubleAdvance(move) || isCapture(move);
    }

    private boolean isAdvance(Move move) {
        return move.fileOffset() == 0 && move.rankOffset() == direction() && isEmpty(move.to());
    }

    private boolean isDoubleAdvance(Move move) {
        return move.fileOffset() == 0 && move.rankOffset() == 2 * direction() && move.from().rank() == startingRank()
                && isEmpty(move.to()) && position.board().isPathClear(move.from(), move.to());
    }

    private boolean isCapture(Move move) {
        return Math.abs(move.fileOffset()) == 1 && move.rankOffset() == direction()
                && (!isEmpty(move.to()) || isEnPassantTarget(move.to()));
    }

    private boolean isEmpty(Square square) {
        return position.board().pieceAt(square).isEmpty();
    }

    private boolean isEnPassantTarget(Square square) {
        return position.state().enPassantTarget().equals(Optional.of(square));
    }

    private int direction() {
        return color == Color.White ? 1 : -1;
    }

    private Rank startingRank() {
        return color == Color.White ? Rank.R2 : Rank.R7;
    }
}
