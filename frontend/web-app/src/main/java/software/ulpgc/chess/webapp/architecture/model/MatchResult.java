package software.ulpgc.chess.webapp.architecture.model;

import java.util.Optional;

public enum MatchResult {
    WhiteWins, BlackWins, Draw, Aborted;

    public Optional<Color> winner() {
        return switch (this) {
            case WhiteWins -> Optional.of(Color.White);
            case BlackWins -> Optional.of(Color.Black);
            default -> Optional.empty();
        };
    }
}
