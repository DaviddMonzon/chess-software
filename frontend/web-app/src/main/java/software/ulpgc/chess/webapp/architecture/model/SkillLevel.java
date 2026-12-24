package software.ulpgc.chess.webapp.architecture.model;

public enum SkillLevel {
    NewToChess(400), Beginner(800), Intermediate(1200), Advanced(1600);

    private final int rating;

    SkillLevel(int rating) {
        this.rating = rating;
    }

    public int rating() {
        return rating;
    }
}
