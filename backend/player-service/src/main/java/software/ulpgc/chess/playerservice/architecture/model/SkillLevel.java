package software.ulpgc.chess.playerservice.architecture.model;

public enum SkillLevel {
    NewToChess(400),
    Beginner(800),
    Intermediate(1200),
    Advanced(1600);

    private final int initialRating;

    SkillLevel(int initialRating) {
        this.initialRating = initialRating;
    }

    public int initialRating() {
        return initialRating;
    }
}
