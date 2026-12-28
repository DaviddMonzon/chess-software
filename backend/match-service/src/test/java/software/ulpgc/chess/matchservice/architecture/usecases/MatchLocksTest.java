package software.ulpgc.chess.matchservice.architecture.usecases;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

public class MatchLocksTest {
    private final MatchLocks locks = new MatchLocks();

    @Test
    void sameMatchAlwaysGetsTheSameLock() {
        assertSame(locks.of("m1"), locks.of("m1"));
    }

    @Test
    void differentMatchesGetDifferentLocks() {
        assertNotSame(locks.of("m1"), locks.of("m2"));
    }
}
