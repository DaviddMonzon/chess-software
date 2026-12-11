package software.ulpgc.chess.playerservice.architecture.model;

public enum GameResult {
    WhiteWins(1.0),
    BlackWins(0.0),
    Draw(0.5);

    private final double whiteScore;

    GameResult(double whiteScore) {
        this.whiteScore = whiteScore;
    }

    public double whiteScore() {
        return whiteScore;
    }

    public double blackScore() {
        return 1.0 - whiteScore;
    }
}
