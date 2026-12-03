package software.ulpgc.chess.matchservice.architecture.ports;

import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.util.Optional;

public interface MatchStore {
    Optional<Match> load(String id);

    void save(Match match);
}
