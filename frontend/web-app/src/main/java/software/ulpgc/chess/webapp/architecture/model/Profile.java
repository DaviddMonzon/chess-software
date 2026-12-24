package software.ulpgc.chess.webapp.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record Profile(String nickname, String name, LocalDate birthDate, Gender gender, Optional<String> photoUrl) {
}
