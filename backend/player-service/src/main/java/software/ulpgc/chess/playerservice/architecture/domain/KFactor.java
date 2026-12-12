package software.ulpgc.chess.playerservice.architecture.domain;

import software.ulpgc.chess.playerservice.architecture.model.Player;

public class KFactor {
    private static final int NEW_PLAYER_GAMES = 30;
    private static final int TOP_RATING = 2400;
    private final Player player;

    public KFactor(Player player) {
        this.player = player;
    }

    public int value() {
        if (player.gamesPlayed() < NEW_PLAYER_GAMES) return 40;
        return player.peakRating() >= TOP_RATING ? 10 : 20;
    }
}
