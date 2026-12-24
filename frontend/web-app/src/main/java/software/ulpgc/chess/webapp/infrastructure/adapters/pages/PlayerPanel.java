package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Player;

import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

public record PlayerPanel(String nickname, int rating, int peakRating, int gamesPlayed, int wins, int draws, int losses) {
    public static PlayerPanel of(Player player) {
        return new PlayerPanel(player.nickname(), player.rating(), player.peakRating(), player.gamesPlayed(), player.wins(), player.draws(), player.losses());
    }

    public String summary() {
        return Stream.of(count(gamesPlayed, "partida"), count(wins, "ganada"), count(draws, "tabla"), count(losses, "perdida")).collect(joining(" · "));
    }

    private static String count(int amount, String word) {
        return amount + " " + word + (amount == 1 ? "" : "s");
    }

    public static PlayerPanel unknown(String nickname) {
        return new PlayerPanel(nickname, 0, 0, 0, 0, 0, 0);
    }
}
