package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MatchLocksTest {
    private final MatchLocks locks = new MatchLocks();

    @Test
    void sameMatchAlwaysGetsTheSameLock() {
        assertSame(locks.of("m1"), locks.of("m1"));
    }

    @Test
    void manyMatchesShareAFixedNumberOfLocks() {
        assertTrue(IntStream.range(0, 10_000).mapToObj(i -> locks.of("m" + i)).distinct().count() <= 64);
    }
}
