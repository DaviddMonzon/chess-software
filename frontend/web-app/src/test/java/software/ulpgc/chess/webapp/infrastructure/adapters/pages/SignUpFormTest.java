package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.SkillLevel;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SignUpFormTest {
    private static final String PASSWORD = "una-clave-bastante-larga";
    private static final ProfileForm PROFILE = new ProfileForm("David", "2003-03-14", "Male", "");

    @Test
    void completeFormHasNoErrors() {
        assertEquals(Map.of(), new SignUpForm("david_ms", "david@correo.es", PASSWORD, PASSWORD, "Beginner", PROFILE).validate());
    }

    @Test
    void shortPasswordDifferentRepetitionAndMissingLevelAreRejected() {
        SignUpForm form = new SignUpForm("david_ms", "david@correo.es", "corta", "otra", "", PROFILE);
        assertEquals(Set.of("newPassword", "repeatPassword", "skillLevel"), form.validate().keySet());
    }

    @Test
    void registrationCarriesTheChosenLevel() {
        SignUpForm form = new SignUpForm("david_ms", "david@correo.es", PASSWORD, PASSWORD, "Advanced", PROFILE);
        assertEquals(SkillLevel.Advanced, form.toRegistration().skillLevel());
        assertEquals("david_ms", form.toRegistration().profile().nickname());
    }

    @Test
    void levelsAreShownInOrderWithTheirRating() {
        List<SignUpForm.LevelChoice> levels = SignUpForm.empty().levels();
        assertEquals(List.of("Nuevo", "Principiante", "Intermedio", "Avanzado"), levels.stream().map(SignUpForm.LevelChoice::label).toList());
        assertEquals(List.of(400, 800, 1200, 1600), levels.stream().map(SignUpForm.LevelChoice::rating).toList());
    }
}
