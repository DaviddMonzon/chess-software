package software.ulpgc.chess.gameservice.architecture.domain.notation;

import software.ulpgc.chess.gameservice.architecture.domain.MoveValidator;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class Disambiguation {
    private final Position position;
    private final Move move;

    public Disambiguation(Position position, Move move) {
        this.position = position;
        this.move = move;
    }

    public String text() {
        List<Square> rivals = rivalOrigins();
        if (rivals.isEmpty()) return "";
        if (noneShares(rivals, Square::file)) return String.valueOf(move.from().file().symbol());
        if (noneShares(rivals, Square::rank)) return String.valueOf(move.from().rank().value());
        return move.from().name();
    }

    private boolean noneShares(List<Square> rivals, Function<Square, Object> coordinate) {
        return rivals.stream().noneMatch(square -> coordinate.apply(square).equals(coordinate.apply(move.from())));
    }

    private List<Square> rivalOrigins() {
        Piece piece = position.board().pieceAt(move.from()).orElseThrow();
        return piece.isPawn() ? List.of() : position.board().pieces().entrySet().stream()
                .filter(entry -> entry.getValue() == piece && !entry.getKey().equals(move.from()))
                .map(Map.Entry::getKey)
                .filter(square -> new MoveValidator(position).isLegal(new Move(square, move.to())))
                .toList();
    }
}
