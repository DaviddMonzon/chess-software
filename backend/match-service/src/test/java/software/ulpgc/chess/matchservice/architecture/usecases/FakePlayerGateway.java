package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.ports.PlayerGateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FakePlayerGateway implements PlayerGateway {
    private final Set<String> registered = Set.of("alice", "bob", "carol");
    private final List<String> recorded = new ArrayList<>();
    private boolean available = true;

    @Override
    public boolean exists(String nickname) {
        return registered.contains(nickname);
    }

    @Override
    public void record(String matchId, String white, String black, GameResult result) {
        if (!available) throw new UncheckedIOException("Player service unavailable", new IOException());
        recorded.add(matchId + " " + white + " " + black + " " + result);
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public List<String> recorded() {
        return recorded;
    }
}
