package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.InMemoryMatchStore;

import java.util.Optional;

public class SlowMatchStore extends InMemoryMatchStore {
    @Override
    public Optional<Match> load(String id) {
        Optional<Match> match = super.load(id);
        pause();
        return match;
    }

    private void pause() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
