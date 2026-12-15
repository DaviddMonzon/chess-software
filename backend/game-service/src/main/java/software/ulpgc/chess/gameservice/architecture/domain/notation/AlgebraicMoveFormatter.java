package software.ulpgc.chess.gameservice.architecture.domain.notation;

import software.ulpgc.chess.gameservice.architecture.domain.NextPosition;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.notation.AlgebraicMove;

public class AlgebraicMoveFormatter {
    private final Position position;
    private final Move move;

    public AlgebraicMoveFormatter(Position position, Move move) {
        this.position = position;
        this.move = move;
    }

    public AlgebraicMove format() {
        return new AlgebraicMove(movePart() + new CheckOrCheckmateIndicator(new NextPosition(position).after(move)).text());
    }

    private String movePart() {
        CastlingNotation castling = new CastlingNotation(position, move);
        return castling.isCastling() ? castling.text() : pieceMove();
    }

    private String pieceMove() {
        return new AbbreviatedPieceName(position.board().pieceAt(move.from()).orElseThrow()).text()
                + new Disambiguation(position, move).text()
                + new CapturingPawnOriginFile(position, move).text()
                + new CaptureIndicator(position, move).text()
                + move.to().name()
                + new PromotionIndicator(move).text();
    }
}
