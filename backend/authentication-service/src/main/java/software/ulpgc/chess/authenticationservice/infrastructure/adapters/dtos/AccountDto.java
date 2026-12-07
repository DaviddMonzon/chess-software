package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.authenticationservice.architecture.model.Password;

import java.util.Optional;

public record AccountDto(String nickname, String email, String password) {
    public String requiredNickname() {
        return required(nickname, "nickname");
    }

    public String requiredEmail() {
        return required(email, "email");
    }

    public Password toPassword() {
        return new Password(required(password, "password"));
    }

    private static String required(String value, String field) {
        return Optional.ofNullable(value).orElseThrow(() -> new IllegalArgumentException("Missing " + field));
    }
}
