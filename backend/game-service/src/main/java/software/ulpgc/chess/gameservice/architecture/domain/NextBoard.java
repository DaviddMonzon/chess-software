package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.CastlingRight;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Optional;

public class NextBoard {
    private final Position position;

    public NextBoard(Position position) {
        this.position = position;
    }

    public Board after(Move move) {
        Board board = moved(position.board(), move);
        return castlingOf(move).map(right -> moved(board, right.rookMove()))
                .or(() -> enPassantCaptureOf(move).map(board::without))
                .orElse(board);
    }

    private Optional<CastlingRight> castlingOf(Move move) {
        return position.board().pieceAt(move.from()).filter(Piece::isKing).flatMap(king -> CastlingRight.of(move));
    }

    private Optional<Square> enPassantCaptureOf(Move move) {
        return position.state().enPassantTarget()
                .filter(target -> target.equals(move.to()) && isPawnOn(move.from()))
                .map(target -> new Square(target.file(), move.from().rank()));
    }

    private boolean isPawnOn(Square square) {
        return position.board().pieceAt(square).filter(Piece::isPawn).isPresent();
    }

    private static Board moved(Board board, Move move) {
        return board.pieceAt(move.from())
                .map(piece -> board.without(move.from()).with(move.to(), move.promotion().orElse(piece)))
                .orElseThrow(() -> new IllegalArgumentException("No piece at " + move.from()));
    }
}
