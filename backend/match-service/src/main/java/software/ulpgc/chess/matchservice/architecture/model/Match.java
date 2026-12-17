package software.ulpgc.chess.matchservice.architecture.model;

import java.time.Instant;
import java.util.Optional;

public record Match(String id, String gameId, String white, Optional<String> black, Instant createdAt, Optional<GameResult> result) {
    public static Match of(String id, String gameId, String white, Instant createdAt) {
        return new Match(id, gameId, white, Optional.empty(), createdAt, Optional.empty());
    }

    public boolean isAwaitingOpponent() {
        return black.isEmpty();
    }

    public boolean isFinished() {
        return result.isPresent();
    }

    public boolean isInProgress() {
        return !isAwaitingOpponent() && !isFinished();
    }

    public Match joinedBy(String player) {
        if (!isAwaitingOpponent()) throw new IllegalStateException("Match already has an opponent");
        if (player.equals(white)) throw new IllegalArgumentException("Cannot join your own match");
        return new Match(id, gameId, white, Optional.of(player), createdAt, result);
    }

    public Match finishedWith(GameResult result) {
        return new Match(id, gameId, white, black, createdAt, Optional.of(result));
    }

    public Optional<Color> colorOf(String player) {
        if (player.equals(white)) return Optional.of(Color.White);
        return black.filter(player::equals).map(blackPlayer -> Color.Black);
    }
}
