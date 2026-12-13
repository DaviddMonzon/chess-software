package software.ulpgc.chess.userservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Optional;

public record UserDto(String nickname, String name, String birthDate, String gender, String photoUrl) {
    public static UserDto of(User user) {
        return new UserDto(user.nickname(), user.name(), user.birthDate().toString(), user.gender().name(), user.photoUrl().orElse(null));
    }

    public UserDto withNickname(String nickname) {
        return new UserDto(nickname, name, birthDate, gender, photoUrl);
    }

    public User toUser() {
        return new User(required(nickname, "nickname"), required(name, "name"), toBirthDate(), toGender(), toPhotoUrl());
    }

    private LocalDate toBirthDate() {
        try {
            return LocalDate.parse(required(birthDate, "birthDate"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid birthDate: " + birthDate);
        }
    }

    private Gender toGender() {
        String value = required(gender, "gender");
        return Arrays.stream(Gender.values())
                .filter(candidate -> candidate.name().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid gender: " + gender));
    }

    private Optional<String> toPhotoUrl() {
        return Optional.ofNullable(photoUrl).filter(url -> !url.isBlank());
    }

    private static String required(String value, String field) {
        return Optional.ofNullable(value).orElseThrow(() -> new IllegalArgumentException("Missing " + field));
    }
}
