package software.ulpgc.chess.gameservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Optional;

public record MoveDto(String from, String to, String promotion) {
    public static MoveDto of(Move move) {
        return new MoveDto(move.from().name(), move.to().name(), move.promotion().map(Piece::name).orElse(null));
    }

    public Move toMove() {
        return new Move(squareOf(from), squareOf(to), Optional.ofNullable(promotion).map(Piece::valueOf));
    }

    private static Square squareOf(String name) {
        return Square.at(Optional.ofNullable(name).orElseThrow(() -> new IllegalArgumentException("Missing square")));
    }
}
