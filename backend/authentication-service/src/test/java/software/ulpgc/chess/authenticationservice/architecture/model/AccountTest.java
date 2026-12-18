package software.ulpgc.chess.authenticationservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    @Test
    void acceptsUsualNicknames() {
        assertDoesNotThrow(() -> accountNamed("David_92"));
        assertDoesNotThrow(() -> accountNamed("Pat-El-Cartero"));
        assertDoesNotThrow(() -> accountNamed("abc"));
    }

    @Test
    void rejectsNicknameShorterThanThreeCharacters() {
        assertThrows(IllegalArgumentException.class, () -> accountNamed("ab"));
    }

    @Test
    void acceptsNicknameOfTwentyFiveCharacters() {
        assertDoesNotThrow(() -> accountNamed("a".repeat(25)));
    }

    @Test
    void rejectsNicknameLongerThanTwentyFiveCharacters() {
        assertThrows(IllegalArgumentException.class, () -> accountNamed("a".repeat(26)));
    }

    @Test
    void rejectsNicknameWithSpacesOrSymbols() {
        assertThrows(IllegalArgumentException.class, () -> accountNamed("Pat El"));
        assertThrows(IllegalArgumentException.class, () -> accountNamed("Pat.El"));
    }

    @Test
    void rejectsNicknameStartingOrEndingWithUnderscoreOrHyphen() {
        assertThrows(IllegalArgumentException.class, () -> accountNamed("_David"));
        assertThrows(IllegalArgumentException.class, () -> accountNamed("David-"));
    }

    @Test
    void rejectsNicknameMadeOnlyOfDigits() {
        assertThrows(IllegalArgumentException.class, () -> accountNamed("12345"));
    }

    @Test
    void rejectsTheReservedNicknameCurrent() {
        assertThrows(IllegalArgumentException.class, () -> accountNamed("Current"));
    }

    @Test
    void toStringHidesThePasswordHash() {
        assertEquals("Account[nickname=David_92, email=david@gmail.com, passwordHash=****, closed=false]", accountWith("david@gmail.com").toString());
    }

    @Test
    void newAccountIsOpen() {
        assertFalse(accountWith("david@gmail.com").closed());
    }

    @Test
    void closeKeepsTheOtherFields() {
        assertEquals(new Account("David_92", "david@gmail.com", "pbkdf2-sha256$600000$salt$hash", true), accountWith("david@gmail.com").close());
    }

    @Test
    void withPasswordHashChangesOnlyTheHash() {
        assertEquals(Account.of("David_92", "david@gmail.com", "new-hash"), accountWith("david@gmail.com").withPasswordHash("new-hash"));
    }

    @Test
    void withEmailChangesOnlyTheEmail() {
        assertEquals(accountWith("other@gmail.com"), accountWith("david@gmail.com").withEmail("other@gmail.com"));
    }

    @Test
    void withEmailRejectsAnInvalidEmail() {
        assertThrows(IllegalArgumentException.class, () -> accountWith("david@gmail.com").withEmail("david.gmail.com"));
    }

    private static Account accountNamed(String nickname) {
        return Account.of(nickname, "david@gmail.com", "pbkdf2-sha256$600000$salt$hash");
    }

    private static Account accountWith(String email) {
        return Account.of("David_92", email, "pbkdf2-sha256$600000$salt$hash");
    }
}
