package software.ulpgc.chess.playerservice.architecture.model;

public record Player(String nickname, int rating, int peakRating, int wins, int draws, int losses) {
    public static final int MIN_RATING = 100;
    private static final String NICKNAME_PATTERN = "(?!(?i:current)$)(?!\\d+$)[A-Za-z0-9][A-Za-z0-9_-]{1,23}[A-Za-z0-9]";

    public Player {
        if (!nickname.matches(NICKNAME_PATTERN)) throw new IllegalArgumentException("Invalid nickname: " + nickname);
        if (rating < MIN_RATING) throw new IllegalArgumentException("Invalid rating: " + rating);
        if (peakRating < rating) throw new IllegalArgumentException("Invalid peak rating: " + peakRating);
        if (wins < 0 || draws < 0 || losses < 0) throw new IllegalArgumentException("Invalid game count");
    }

    public static Player of(String nickname, SkillLevel level) {
        return new Player(nickname, level.initialRating(), level.initialRating(), 0, 0, 0);
    }

    public int gamesPlayed() {
        return wins + draws + losses;
    }

    public Player after(double score, int ratingChange) {
        if (score != 1.0 && score != 0.5 && score != 0.0) throw new IllegalArgumentException("Invalid score: " + score);
        int newRating = Math.max(MIN_RATING, rating + ratingChange);
        return new Player(nickname, newRating, Math.max(peakRating, newRating), wins + countIf(score == 1.0), draws + countIf(score == 0.5), losses + countIf(score == 0.0));
    }

    private static int countIf(boolean condition) {
        return condition ? 1 : 0;
    }
}
