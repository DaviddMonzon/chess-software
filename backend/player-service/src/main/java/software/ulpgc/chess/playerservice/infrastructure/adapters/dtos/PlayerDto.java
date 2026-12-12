package software.ulpgc.chess.playerservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.playerservice.architecture.model.Player;

public record PlayerDto(String nickname, int rating, int peakRating, int wins, int draws, int losses, int gamesPlayed) {
    public static PlayerDto of(Player player) {
        return new PlayerDto(player.nickname(), player.rating(), player.peakRating(), player.wins(), player.draws(), player.losses(), player.gamesPlayed());
    }
}
