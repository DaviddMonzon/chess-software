package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.State;

public record NextPosition(Position position) {
    public Position after(Move move) {
        return new Position(boardAfter(move), stateAfter());
    }

    private Board boardAfter(Move move) {
        return position.board().pieceAt(move.from())
                .map(piece -> position.board().without(move.from()).with(move.to(), piece))
                .orElseThrow(() -> new IllegalArgumentException("No piece at " + move.from()));
    }

    private State stateAfter() {
        return new State(position.state().turn().opposite(), position.state().castlingRights());
    }
}
