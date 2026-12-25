package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Player;

public record RankingRow(int position, String nickname, int gamesPlayed, int rating, boolean mine) {
    public static RankingRow of(Player player, int position, String nickname) {
        return new RankingRow(position, player.nickname(), player.gamesPlayed(), player.rating(), player.nickname().equalsIgnoreCase(nickname));
    }
}
