package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.authenticationservice.architecture.model.Password;

import java.util.Optional;

public record EmailChangeDto(String password, String email) {
    public String requiredPassword() {
        return required(password, "password");
    }

    public String requiredEmail() {
        return required(email, "email");
    }

    private static String required(String value, String field) {
        return Optional.ofNullable(value).orElseThrow(() -> new IllegalArgumentException("Missing " + field));
    }
}
