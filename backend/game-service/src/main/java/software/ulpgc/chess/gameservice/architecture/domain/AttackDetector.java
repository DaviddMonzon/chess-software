package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Map;
import java.util.stream.Stream;

public class AttackDetector {
    private final Position position;
    private final Color attacker;

    public AttackDetector(Position position, Color attacker) {
        this.position = position;
        this.attacker = attacker;
    }

    public boolean isAttacked(Square square) {
        Rule rule = ruleWithTargetOn(square);
        return attackerSquares().anyMatch(from -> rule.allows(new Move(from, square)));
    }

    public boolean givesCheck() {
        return position.board().find(Piece.kingOf(attacker.opposite())).map(this::isAttacked).orElse(false);
    }

    private Stream<Square> attackerSquares() {
        return position.board().pieces().entrySet().stream()
                .filter(entry -> entry.getValue().color() == attacker)
                .map(Map.Entry::getKey);
    }

    private Rule ruleWithTargetOn(Square square) {
        return new MovingPieceRule(new Position(position.board().with(square, Piece.kingOf(attacker.opposite())), position.state()));
    }
}
