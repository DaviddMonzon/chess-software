package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.CastlingRight;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Optional;

import static java.util.stream.Collectors.toSet;

public record NextPosition(Position position) {
    public Position after(Move move) {
        return new Position(boardAfter(move), stateAfter(move));
    }

    private Board boardAfter(Move move) {
        return castlingOf(move)
                .map(right -> moved(moved(position.board(), move), right.rookMove()))
                .orElseGet(() -> moved(position.board(), move));
    }

    private Optional<CastlingRight> castlingOf(Move move) {
        return position.board().pieceAt(move.from()).filter(Piece::isKing).flatMap(king -> CastlingRight.of(move));
    }

    private static Board moved(Board board, Move move) {
        return board.pieceAt(move.from())
                .map(piece -> board.without(move.from()).with(move.to(), piece))
                .orElseThrow(() -> new IllegalArgumentException("No piece at " + move.from()));
    }

    private State stateAfter(Move move) {
        return new State(position.state().turn().opposite(), position.state().castlingRights().stream()
                .filter(right -> !right.involves(move.from()) && !right.involves(move.to()))
                .collect(toSet()));
    }
}
