package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.*;

public record GameStatusDetector(Position position) {
    public GameStatus status() {
        return hasLegalMoves() ? statusWithMoves() : statusWithoutMoves();
    }

    private GameStatus statusWithMoves() {
        return isInCheck() ? Check : Ongoing;
    }

    private GameStatus statusWithoutMoves() {
        return isInCheck() ? Checkmate : Stalemate;
    }

    private boolean hasLegalMoves() {
        return !new LegalMoves(position).isEmpty();
    }

    private boolean isInCheck() {
        return new AttackDetector(position, position.state().turn().opposite()).givesCheck();
    }
}
