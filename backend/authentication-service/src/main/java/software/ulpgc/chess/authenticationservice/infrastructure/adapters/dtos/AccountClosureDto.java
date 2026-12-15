package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import java.util.Optional;

public record AccountClosureDto(String password) {
    public String requiredPassword() {
        return required(password, "password");
    }

    private static String required(String value, String field) {
        return Optional.ofNullable(value).orElseThrow(() -> new IllegalArgumentException("Missing " + field));
    }
}
