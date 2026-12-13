package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.authenticationservice.architecture.model.Password;

import java.util.Optional;

public record PasswordChangeDto(String currentPassword, String newPassword) {
    public String requiredCurrentPassword() {
        return required(currentPassword, "currentPassword");
    }

    public Password toNewPassword() {
        return new Password(required(newPassword, "newPassword"));
    }

    private static String required(String value, String field) {
        return Optional.ofNullable(value).orElseThrow(() -> new IllegalArgumentException("Missing " + field));
    }
}
