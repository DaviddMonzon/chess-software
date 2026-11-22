package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.List;
import java.util.stream.Stream;

public record LegalMoves(Position position) {
    public List<Move> all() {
        return moves().toList();
    }

    public boolean isEmpty() {
        return moves().findAny().isEmpty();
    }

    private Stream<Move> moves() {
        return position.board().pieces().keySet().stream()
                .flatMap(from -> Square.all().map(to -> new Move(from, to)))
                .filter(new MoveValidator(position)::isLegal);
    }
}
