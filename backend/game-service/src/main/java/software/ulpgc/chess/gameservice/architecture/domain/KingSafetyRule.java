package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public record KingSafetyRule(Position position) implements Rule {
    @Override
    public boolean allows(Move move) {
        return position.board().pieceAt(move.from())
                .map(piece -> isKingSafeIn(new NextPosition(position).after(move), piece.color()))
                .orElse(false);
    }

    private boolean isKingSafeIn(Position next, Color color) {
        return next.board().find(Piece.kingOf(color))
                .map(king -> !new AttackDetector(next, color.opposite()).isAttacked(king))
                .orElse(true);
    }
}
