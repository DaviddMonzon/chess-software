package software.ulpgc.chess.webapp.architecture.model;

public record Player(String nickname, int rating, int peakRating, int wins, int draws, int losses, int gamesPlayed) {
}
