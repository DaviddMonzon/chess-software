package software.ulpgc.chess.matchservice.architecture.ports;

import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.util.List;
import java.util.Optional;

public interface MatchStore {
    Optional<Match> load(String id);

    List<Match> loadAwaitingOpponent();

    List<Match> loadByPlayer(String player);

    void save(Match match);
}
