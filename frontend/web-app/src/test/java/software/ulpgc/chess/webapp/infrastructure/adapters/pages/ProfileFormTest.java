package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProfileFormTest {
    @Test
    void completeFormHasNoErrors() {
        assertEquals(Map.of(), new ProfileForm("David", "2003-03-14", "Male", "").validate());
    }

    @Test
    void emptyFormComplainsAboutEveryRequiredField() {
        assertEquals(Set.of("name", "birthDate", "gender"), new ProfileForm("", "", "", "").validate().keySet());
    }

    @Test
    void futureBirthDateAndPhotoWithoutHttpAreRejected() {
        String tomorrow = LocalDate.now().plusDays(1).toString();
        assertEquals(Set.of("birthDate", "photoUrl"), new ProfileForm("David", tomorrow, "Female", "foto.png").validate().keySet());
    }

    @Test
    void blankPhotoBecomesNoPhoto() {
        Profile profile = new ProfileForm("David", "2003-03-14", "Male", "").toProfile("david_ms");
        assertEquals(new Profile("david_ms", "David", LocalDate.of(2003, 3, 14), Gender.Male, Optional.empty()), profile);
    }

    @Test
    void profileComesBackAsTheSameForm() {
        Profile profile = new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.of("https://foto.es/ana.png"));
        assertEquals(new ProfileForm("Ana", "2001-05-02", "Female", "https://foto.es/ana.png"), ProfileForm.of(profile));
    }
}
