package software.ulpgc.chess.webapp.architecture.model;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

public record Match(String id, String gameId, String white, Optional<String> black, Instant createdAt, Optional<MatchResult> result) {
    private static final int ROOM_LENGTH = 6;

    public String room() {
        return id.substring(0, Math.min(ROOM_LENGTH, id.length())).toUpperCase(Locale.ROOT);
    }

    public boolean isWaiting() {
        return black.isEmpty() && result.isEmpty();
    }

    public boolean isFinished() {
        return result.isPresent();
    }

    public Optional<Color> colorOf(String nickname) {
        if (white.equalsIgnoreCase(nickname)) return Optional.of(Color.White);
        return black.filter(nickname::equalsIgnoreCase).map(_ -> Color.Black);
    }

    public Optional<String> playerOf(Color color) {
        return color == Color.White ? Optional.of(white) : black;
    }

    public Optional<String> rivalOf(String nickname) {
        return colorOf(nickname).flatMap(color -> playerOf(color == Color.White ? Color.Black : Color.White));
    }
}
