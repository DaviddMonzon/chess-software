package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.CastlingRight;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Optional;
import java.util.Set;

import static java.util.stream.Collectors.toSet;

public class NextState {
    private final Position position;

    public NextState(Position position) {
        this.position = position;
    }

    public State after(Move move) {
        return new State(position.state().turn().opposite(), castlingRightsAfter(move), enPassantTargetAfter(move));
    }

    private Set<CastlingRight> castlingRightsAfter(Move move) {
        return position.state().castlingRights().stream()
                .filter(right -> !right.involves(move.from()) && !right.involves(move.to()))
                .collect(toSet());
    }

    private Optional<Square> enPassantTargetAfter(Move move) {
        return isPawnDoubleAdvance(move) ? Optional.of(move.from().towards(move.to())) : Optional.empty();
    }

    private boolean isPawnDoubleAdvance(Move move) {
        return Math.abs(move.rankOffset()) == 2 && position.board().pieceAt(move.from()).filter(Piece::isPawn).isPresent();
    }
}
