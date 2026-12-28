package software.ulpgc.chess.webapp.architecture.model;

import java.util.List;
import java.util.Optional;

public record PlayerProfile(Player player, Optional<PublicProfile> profile, List<Match> history) {
    public PlayerProfile {
        history = List.copyOf(history);
    }
}
