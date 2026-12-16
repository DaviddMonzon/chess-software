package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.*;

public class GameStatusDetector {
    private final Position position;

    public GameStatusDetector(Position position) {
        this.position = position;
    }

    public GameStatus status() {
        return new InsufficientMaterial(position.board()).exists() ? GameStatus.InsufficientMaterial : statusOfPlay();
    }

    private GameStatus statusOfPlay() {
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
