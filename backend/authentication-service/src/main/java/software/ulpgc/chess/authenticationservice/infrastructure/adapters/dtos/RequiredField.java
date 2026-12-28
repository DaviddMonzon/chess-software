package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import java.util.Optional;

public class RequiredField {
    public static String required(String value, String field) {
        return Optional.ofNullable(value).orElseThrow(() -> new IllegalArgumentException("Missing " + field));
    }
}
