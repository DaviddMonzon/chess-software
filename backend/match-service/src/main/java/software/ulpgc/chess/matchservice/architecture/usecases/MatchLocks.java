package software.ulpgc.chess.matchservice.architecture.usecases;

import java.util.List;
import java.util.stream.Stream;

public class MatchLocks {
    private static final int SIZE = 64;
    private final List<Object> locks = Stream.generate(Object::new).limit(SIZE).toList();

    public Object of(String matchId) {
        return locks.get(Math.floorMod(matchId.hashCode(), SIZE));
    }
}
