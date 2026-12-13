package software.ulpgc.chess.matchservice.architecture.model;

import java.util.Optional;

public enum GameResult {
    WhiteWins, BlackWins, Draw;

    public static Optional<GameResult> afterMove(String status, Color mover) {
        if (status.equals("Checkmate")) return Optional.of(winOf(mover));
        return status.equals("Stalemate") ? Optional.of(Draw) : Optional.empty();
    }

    public static GameResult resignationOf(Color color) {
        return color == Color.White ? BlackWins : WhiteWins;
    }

    private static GameResult winOf(Color color) {
        return color == Color.White ? WhiteWins : BlackWins;
    }
}
