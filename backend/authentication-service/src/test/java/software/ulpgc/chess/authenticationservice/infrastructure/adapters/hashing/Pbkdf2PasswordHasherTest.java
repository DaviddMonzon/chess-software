package software.ulpgc.chess.authenticationservice.infrastructure.adapters.hashing;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.authenticationservice.architecture.model.Password;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Pbkdf2PasswordHasherTest {
    private static final Password PASSWORD = new Password("torre alfil caballo");
    private final Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();
    private final String hash = hasher.hash(PASSWORD);

    @Test
    void hashNamesTheAlgorithmAndTheIterations() {
        assertTrue(hash.startsWith("pbkdf2-sha256$600000$"));
    }

    @Test
    void hashDoesNotContainThePassword() {
        assertFalse(hash.contains("torre"));
    }

    @Test
    void theSamePasswordGetsADifferentHashEachTime() {
        assertNotEquals(hash, hasher.hash(PASSWORD));
    }

    @Test
    void matchesTheRightPassword() {
        assertTrue(hasher.matches("torre alfil caballo", hash));
    }

    @Test
    void doesNotMatchAWrongPassword() {
        assertFalse(hasher.matches("Torre alfil caballo", hash));
    }

    @Test
    void doesNotMatchAMalformedHash() {
        assertFalse(hasher.matches("torre alfil caballo", ""));
        assertFalse(hasher.matches("torre alfil caballo", "torre alfil caballo"));
    }

    @Test
    void emptyPasswordDoesNotMatch() {
        assertFalse(hasher.matches("", hash));
    }
}
