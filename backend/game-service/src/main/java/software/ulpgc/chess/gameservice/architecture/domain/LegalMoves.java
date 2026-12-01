package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Rank;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class LegalMoves {
    private final Position position;

    public LegalMoves(Position position) {
        this.position = position;
    }

    public List<Move> all() {
        return moves().toList();
    }

    public boolean isEmpty() {
        return moves().findAny().isEmpty();
    }

    private Stream<Move> moves() {
        return position.board().pieces().keySet().stream()
                .flatMap(from -> Square.all().flatMap(to -> candidates(from, to)))
                .filter(new MoveValidator(position)::isLegal);
    }

    private Stream<Move> candidates(Square from, Square to) {
        return isPossiblePromotion(from, to)
                ? Arrays.stream(Piece.values()).map(piece -> new Move(from, to, Optional.of(piece)))
                : Stream.of(new Move(from, to));
    }

    private boolean isPossiblePromotion(Square from, Square to) {
        return (to.rank() == Rank.R1 || to.rank() == Rank.R8) && position.board().pieceAt(from).filter(Piece::isPawn).isPresent();
    }
}
