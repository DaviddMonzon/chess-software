package software.ulpgc.chess.matchservice.architecture.model;

public enum GameResult {
    WhiteWins, BlackWins, Draw, Aborted;

    public boolean isRated() {
        return this != Aborted;
    }
}
