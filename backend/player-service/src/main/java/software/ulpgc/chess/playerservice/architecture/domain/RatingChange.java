package software.ulpgc.chess.playerservice.architecture.domain;

import software.ulpgc.chess.playerservice.architecture.model.Player;

public class RatingChange {
    private final Player player;
    private final Player opponent;
    private final double score;

    public RatingChange(Player player, Player opponent, double score) {
        this.player = player;
        this.opponent = opponent;
        this.score = score;
    }

    public int value() {
        return (int) (Math.signum(unrounded()) * Math.round(Math.abs(unrounded())));
    }

    private double unrounded() {
        return new KFactor(player).value() * (score - new ExpectedScore(player, opponent).value());
    }
}
