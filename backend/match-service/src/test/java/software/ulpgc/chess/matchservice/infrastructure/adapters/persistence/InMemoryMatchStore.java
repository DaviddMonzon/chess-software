package software.ulpgc.chess.matchservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryMatchStore implements MatchStore {
    private final Map<String, Match> matches = new ConcurrentHashMap<>();

    @Override
    public Optional<Match> load(String id) {
        return Optional.ofNullable(matches.get(id));
    }

    @Override
    public List<Match> loadAwaitingOpponent() {
        return matches.values().stream().filter(Match::isAwaitingOpponent).filter(match -> !match.isFinished()).toList();
    }

    @Override
    public List<Match> loadByPlayer(String player) {
        return matches.values().stream().filter(match -> match.colorOf(player).isPresent()).toList();
    }

    @Override
    public void save(Match match) {
        matches.put(match.id(), match);
    }
}
