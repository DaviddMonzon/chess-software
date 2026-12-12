package software.ulpgc.chess.playerservice.architecture.domain;

import software.ulpgc.chess.playerservice.architecture.model.Player;

public class ExpectedScore {
    private static final int MAX_RATING_DIFFERENCE = 400;
    private static final int UNCAPPED_RATING = 2650;
    private final Player player;
    private final Player opponent;

    public ExpectedScore(Player player, Player opponent) {
        this.player = player;
        this.opponent = opponent;
    }

    public double value() {
        return 1.0 / (1.0 + Math.pow(10, -ratingDifference() / 400.0));
    }

    private int ratingDifference() {
        int difference = player.rating() - opponent.rating();
        return player.rating() >= UNCAPPED_RATING ? difference : Math.clamp(difference, -MAX_RATING_DIFFERENCE, MAX_RATING_DIFFERENCE);
    }
}
