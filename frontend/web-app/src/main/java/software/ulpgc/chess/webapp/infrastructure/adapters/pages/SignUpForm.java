package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Registration;
import software.ulpgc.chess.webapp.architecture.model.SkillLevel;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record SignUpForm(String nickname, String email, String newPassword, String repeatPassword, String skillLevel, ProfileForm profile) {
    private static final int MIN_PASSWORD = 15;
    private static final int MAX_PASSWORD = 64;

    public static SignUpForm empty() {
        return new SignUpForm("", "", "", "", "", new ProfileForm("", "", "", ""));
    }

    public static SignUpForm of(Form form) {
        return new SignUpForm(form.get("nickname"), form.get("email"), form.secret("newPassword"), form.secret("repeatPassword"), form.get("skillLevel"), ProfileForm.of(form));
    }

    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>(profile.validate());
        if (nickname.isBlank()) errors.put("nickname", "Elige un nickname.");
        if (email.isBlank()) errors.put("email", "Escribe tu correo.");
        if (!hasValidLength()) errors.put("newPassword", "Tiene que tener entre 15 y 64 caracteres.");
        if (!repeatPassword.equals(newPassword)) errors.put("repeatPassword", "No coincide con la contraseña.");
        if (levels().stream().noneMatch(level -> level.selected)) errors.put("skillLevel", "Elige tu nivel.");
        return Map.copyOf(errors);
    }

    private boolean hasValidLength() {
        long length = newPassword.codePoints().count();
        return length >= MIN_PASSWORD && length <= MAX_PASSWORD;
    }

    public Registration toRegistration() {
        return new Registration(nickname, email, newPassword, profile.toProfile(nickname), SkillLevel.valueOf(skillLevel));
    }

    public List<LevelChoice> levels() {
        return Arrays.stream(SkillLevel.values()).map(level -> new LevelChoice(level, level.name().equals(skillLevel))).toList();
    }

    public record LevelChoice(SkillLevel level, boolean selected) {
        private static final Map<SkillLevel, String> NAMES = Map.of(SkillLevel.NewToChess, "Nuevo", SkillLevel.Beginner, "Principiante", SkillLevel.Intermediate, "Intermedio", SkillLevel.Advanced, "Avanzado");

        public String value() {
            return level.name();
        }

        public String label() {
            return NAMES.get(level);
        }

        public int rating() {
            return level.rating();
        }
    }
}
