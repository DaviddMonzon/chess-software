package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import java.util.Optional;

public record CredentialsDto(String login, String password) {
    public String requiredLogin() {
        return required(login, "login");
    }

    public String requiredPassword() {
        return required(password, "password");
    }

    private static String required(String value, String field) {
        return Optional.ofNullable(value).orElseThrow(() -> new IllegalArgumentException("Missing " + field));
    }
}
