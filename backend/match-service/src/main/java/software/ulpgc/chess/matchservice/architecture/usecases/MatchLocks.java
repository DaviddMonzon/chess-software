package software.ulpgc.chess.matchservice.architecture.usecases;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MatchLocks {
    private final Map<String, Object> locks = new ConcurrentHashMap<>();

    public Object of(String matchId) {
        return locks.computeIfAbsent(matchId, _ -> new Object());
    }
}
