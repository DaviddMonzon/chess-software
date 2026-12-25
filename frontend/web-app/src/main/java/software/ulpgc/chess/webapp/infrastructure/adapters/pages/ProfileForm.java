package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record ProfileForm(String name, String birthDate, String gender, String photoUrl) {
    private static final String PHOTO_URL_PATTERN = "https?://\\S+";

    public static ProfileForm of(Form form) {
        return new ProfileForm(form.get("name"), form.get("birthDate"), form.get("gender"), form.get("photoUrl"));
    }

    public static ProfileForm of(Profile profile) {
        return new ProfileForm(profile.name(), profile.birthDate().toString(), profile.gender().name(), profile.photoUrl().orElse(""));
    }

    public Map<String, String> validate() {
        Map<String, String> errors = new HashMap<>();
        if (name.isBlank()) errors.put("name", "Escribe tu nombre.");
        if (date().filter(date -> !date.isAfter(LocalDate.now())).isEmpty()) errors.put("birthDate", "Esa fecha no es válida.");
        if (!isMale() && !isFemale()) errors.put("gender", "Elige una opción.");
        if (!photoUrl.isBlank() && !photoUrl.matches(PHOTO_URL_PATTERN)) errors.put("photoUrl", "Tiene que ser un enlace que empiece por http:// o https://.");
        return Map.copyOf(errors);
    }

    public Profile toProfile(String nickname) {
        return new Profile(nickname, name, LocalDate.parse(birthDate), Gender.valueOf(gender), Optional.of(photoUrl).filter(url -> !url.isBlank()));
    }

    public boolean isMale() {
        return gender.equals(Gender.Male.name());
    }

    public boolean isFemale() {
        return gender.equals(Gender.Female.name());
    }

    private Optional<LocalDate> date() {
        try {
            return Optional.of(LocalDate.parse(birthDate));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
