package software.ulpgc.chess.gameservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.Map;

import static java.util.stream.Collectors.toMap;

public record PositionDto(Map<String, Piece> board, Color turn) {
    public static PositionDto of(Position position) {
        return new PositionDto(boardOf(position.board()), position.state().turn());
    }

    public static Map<String, Piece> boardOf(Board board) {
        return board.pieces().entrySet().stream()
                .collect(toMap(entry -> entry.getKey().name(), Map.Entry::getValue));
    }
}
