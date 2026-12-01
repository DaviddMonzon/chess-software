package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.List;

public class MoveValidator {
    private final Position position;

    public MoveValidator(Position position) {
        this.position = position;
    }

    public boolean isLegal(Move move) {
        return rules().stream().allMatch(rule -> rule.allows(move));
    }

    private List<Rule> rules() {
        return List.of(
                new TurnRule(position),
                new CaptureRule(position),
                move -> new MovingPieceRule(position).allows(move) || new CastlingRule(position).allows(move),
                new PromotionRule(position),
                new KingSafetyRule(position)
        );
    }
}
