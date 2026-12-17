package software.ulpgc.chess.userservice.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record User(String nickname, String name, LocalDate birthDate, Gender gender, Optional<String> photoUrl) {
    private static final String NICKNAME_PATTERN = "(?!(?i:current)$)(?!\\d+$)[A-Za-z0-9][A-Za-z0-9_-]{1,23}[A-Za-z0-9]";
    private static final String PHOTO_URL_PATTERN = "https?://\\S+";

    public User {
        if (!nickname.matches(NICKNAME_PATTERN)) throw new IllegalArgumentException("Invalid nickname: " + nickname);
        if (name.isBlank()) throw new IllegalArgumentException("Missing name");
        if (birthDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Invalid birth date: " + birthDate);
        if (photoUrl.filter(url -> !url.matches(PHOTO_URL_PATTERN)).isPresent()) throw new IllegalArgumentException("Invalid photo URL: " + photoUrl.get());
    }
}
