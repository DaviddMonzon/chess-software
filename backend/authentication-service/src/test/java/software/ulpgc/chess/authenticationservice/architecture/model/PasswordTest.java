package software.ulpgc.chess.authenticationservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PasswordTest {
    @Test
    void acceptsFromFifteenToSixtyFourCharacters() {
        assertDoesNotThrow(() -> new Password("a".repeat(15)));
        assertDoesNotThrow(() -> new Password("a".repeat(64)));
    }

    @Test
    void passwordEqualToTheNicknameIgnoringCaseIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Password("magnus-carlsen-1990").requireDifferentFrom("Magnus-Carlsen-1990"));
    }

    @Test
    void passwordDifferentFromTheNicknameIsAccepted() {
        assertDoesNotThrow(() -> new Password("correct-horse-battery").requireDifferentFrom("magnus"));
    }

    @Test
    void rejectsFewerThanFifteenCharacters() {
        assertThrows(IllegalArgumentException.class, () -> new Password("a".repeat(14)));
    }

    @Test
    void rejectsMoreThanSixtyFourCharacters() {
        assertThrows(IllegalArgumentException.class, () -> new Password("a".repeat(65)));
    }

    @Test
    void acceptsAPassphraseWithSpacesAndNoDigitsOrSymbols() {
        assertDoesNotThrow(() -> new Password("torre alfil caballo"));
    }

    @Test
    void countsEachEmojiAsOneCharacter() {
        assertDoesNotThrow(() -> new Password("♞😀".repeat(32)));
    }

    @Test
    void rejectsSixtyFiveEmojis() {
        assertThrows(IllegalArgumentException.class, () -> new Password("😀".repeat(65)));
    }

    @Test
    void hidesItsValueWhenPrinted() {
        assertFalse(new Password("torre alfil caballo").toString().contains("torre"));
    }
}
