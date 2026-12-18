package software.ulpgc.chess.userservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UserTest {
    private static final LocalDate BIRTH_DATE = LocalDate.of(2000, 5, 17);

    @Test
    void keepsTheNicknameAsWritten() {
        assertEquals("PatElCartero", userNamed("PatElCartero").nickname());
    }

    @Test
    void acceptsUnderscoresAndDashesInTheMiddle() {
        assertDoesNotThrow(() -> userNamed("David_92"));
        assertDoesNotThrow(() -> userNamed("monzo-chess"));
    }

    @Test
    void acceptsDigitsMixedWithLetters() {
        assertDoesNotThrow(() -> userNamed("123a"));
    }

    @Test
    void acceptsFromThreeToTwentyFiveCharacters() {
        assertDoesNotThrow(() -> userNamed("abc"));
        assertDoesNotThrow(() -> userNamed("a".repeat(25)));
    }

    @Test
    void rejectsFewerThanThreeCharacters() {
        assertThrows(IllegalArgumentException.class, () -> userNamed("ab"));
    }

    @Test
    void rejectsMoreThanTwentyFiveCharacters() {
        assertThrows(IllegalArgumentException.class, () -> userNamed("a".repeat(26)));
    }

    @Test
    void rejectsOnlyDigits() {
        assertThrows(IllegalArgumentException.class, () -> userNamed("12345"));
    }

    @Test
    void rejectsTheReservedNicknameCurrent() {
        assertThrows(IllegalArgumentException.class, () -> userNamed("current"));
    }

    @Test
    void rejectsSymbolAtTheStartOrTheEnd() {
        assertThrows(IllegalArgumentException.class, () -> userNamed("_David"));
        assertThrows(IllegalArgumentException.class, () -> userNamed("David-"));
    }

    @Test
    void rejectsSpacesAndAccents() {
        assertThrows(IllegalArgumentException.class, () -> userNamed("David 92"));
        assertThrows(IllegalArgumentException.class, () -> userNamed("Dávid"));
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> new User("David_92", "  ", BIRTH_DATE, Gender.Male, Optional.empty()));
    }

    @Test
    void rejectsBirthDateInTheFuture() {
        assertThrows(IllegalArgumentException.class,
                () -> new User("David_92", "David", LocalDate.now().plusDays(1), Gender.Male, Optional.empty()));
    }

    @Test
    void acceptsBirthDateToday() {
        assertDoesNotThrow(() -> new User("David_92", "David", LocalDate.now(), Gender.Male, Optional.empty()));
    }

    @Test
    void acceptsHttpAndHttpsPhotoUrls() {
        assertDoesNotThrow(() -> userWithPhoto("https://example.com/david.png"));
        assertDoesNotThrow(() -> userWithPhoto("http://example.com/david.png"));
    }

    @Test
    void rejectsPhotoUrlThatIsNotHttp() {
        assertThrows(IllegalArgumentException.class, () -> userWithPhoto("javascript:alert(1)"));
        assertThrows(IllegalArgumentException.class, () -> userWithPhoto("C:\\fotos\\david.png"));
    }

    private static User userWithPhoto(String photoUrl) {
        return new User("David_92", "David", BIRTH_DATE, Gender.Male, Optional.of(photoUrl));
    }

    private static User userNamed(String nickname) {
        return new User(nickname, "David", BIRTH_DATE, Gender.Male, Optional.empty());
    }
}
