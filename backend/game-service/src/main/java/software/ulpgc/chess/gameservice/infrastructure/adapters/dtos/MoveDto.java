package software.ulpgc.chess.gameservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Arrays;
import java.util.Optional;

public record MoveDto(String from, String to, String promotion) {
    public static MoveDto of(Move move) {
        return new MoveDto(move.from().name(), move.to().name(), move.promotion().map(Piece::name).orElse(null));
    }

    public Move toMove() {
        return new Move(squareOf(from), squareOf(to), Optional.ofNullable(promotion).map(MoveDto::pieceOf));
    }

    private static Square squareOf(String name) {
        return Square.at(Optional.ofNullable(name).orElseThrow(() -> new IllegalArgumentException("Missing square")));
    }

    private static Piece pieceOf(String name) {
        return Arrays.stream(Piece.values())
                .filter(piece -> piece.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid promotion: " + name));
    }
}
