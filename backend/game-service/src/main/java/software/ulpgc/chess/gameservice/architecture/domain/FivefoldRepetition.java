package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.List;

public class FivefoldRepetition {
    private static final int OCCURRENCES = 5;
    private final List<Position> positions;

    public FivefoldRepetition(List<Position> positions) {
        this.positions = List.copyOf(positions);
    }

    public boolean exists() {
        return occurrencesOf(withoutImpossibleEnPassant(positions.getLast())) >= OCCURRENCES;
    }

    private long occurrencesOf(Position position) {
        return positions.stream().map(FivefoldRepetition::withoutImpossibleEnPassant).filter(position::equals).count();
    }

    private static Position withoutImpossibleEnPassant(Position position) {
        return position.state().enPassantTarget().filter(target -> canCaptureEnPassant(position, target)).isPresent() ? position : withoutEnPassant(position);
    }

    private static boolean canCaptureEnPassant(Position position, Square target) {
        return new LegalMoves(position).all().stream()
                .anyMatch(move -> move.to().equals(target) && position.board().pieceAt(move.from()).filter(Piece::isPawn).isPresent());
    }

    private static Position withoutEnPassant(Position position) {
        return new Position(position.board(), new State(position.state().turn(), position.state().castlingRights()));
    }
}
