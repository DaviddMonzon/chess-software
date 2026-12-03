package software.ulpgc.chess.matchservice.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record Match(String id, String gameId, String white, Optional<String> black, LocalDate date) {
    public boolean isAwaitingOpponent() {
        return black.isEmpty();
    }

    public Match joinedBy(String player) {
        if (!isAwaitingOpponent()) throw new IllegalStateException("Match already has an opponent");
        if (player.equals(white)) throw new IllegalArgumentException("Cannot join your own match");
        return new Match(id, gameId, white, Optional.of(player), date);
    }

    public Optional<Color> colorOf(String player) {
        if (player.equals(white)) return Optional.of(Color.White);
        return black.filter(player::equals).map(blackPlayer -> Color.Black);
    }
}
