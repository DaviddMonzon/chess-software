package software.ulpgc.chess.matchservice.architecture.model;

public record GameOverview(Color turn, String status, int moveCount) {
    public boolean hasMoves() {
        return moveCount > 0;
    }
}
