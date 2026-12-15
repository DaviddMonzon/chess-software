package software.ulpgc.chess.matchservice.architecture.model;

import java.util.Optional;

public enum GameResult {
    WhiteWins, BlackWins, Draw, Aborted;

    public static Optional<GameResult> of(GameOverview game) {
        return switch (game.status()) {
            case "Checkmate" -> Optional.of(game.turn() == Color.White ? BlackWins : WhiteWins);
            case "Stalemate" -> Optional.of(Draw);
            case "WhiteResigned" -> Optional.of(BlackWins);
            case "BlackResigned" -> Optional.of(WhiteWins);
            default -> Optional.empty();
        };
    }

    public boolean isRated() {
        return this != Aborted;
    }
}
