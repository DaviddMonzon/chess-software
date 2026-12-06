package software.ulpgc.chess.authenticationservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountTest {
    @Test
    void keepsTheEmailAsWritten() {
        assertEquals("David@Gmail.com", accountWith("David@Gmail.com").email());
    }

    @Test
    void acceptsUsualEmails() {
        assertDoesNotThrow(() -> accountWith("david@gmail.com"));
        assertDoesNotThrow(() -> accountWith("david.monzon+chess@ulpgc.es"));
    }

    @Test
    void rejectsEmailWithoutAt() {
        assertThrows(IllegalArgumentException.class, () -> accountWith("david.gmail.com"));
    }

    @Test
    void rejectsEmailWithoutDotInTheDomain() {
        assertThrows(IllegalArgumentException.class, () -> accountWith("david@gmail"));
    }

    @Test
    void rejectsEmailWithTwoAts() {
        assertThrows(IllegalArgumentException.class, () -> accountWith("david@@gmail.com"));
    }

    @Test
    void rejectsEmailWithSpaces() {
        assertThrows(IllegalArgumentException.class, () -> accountWith("da vid@gmail.com"));
    }

    @Test
    void acceptsEmailOfTwoHundredFiftyFourCharacters() {
        assertDoesNotThrow(() -> accountWith("a".repeat(244) + "@gmail.com"));
    }

    @Test
    void rejectsEmailLongerThanTwoHundredFiftyFourCharacters() {
        assertThrows(IllegalArgumentException.class, () -> accountWith("a".repeat(245) + "@gmail.com"));
    }

    private static Account accountWith(String email) {
        return new Account("David_92", email, "pbkdf2-sha256$600000$salt$hash");
    }
}
