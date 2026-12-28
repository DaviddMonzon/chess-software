package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.authenticationservice.architecture.model.Password;

import static software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.RequiredField.required;

public record PasswordChangeDto(String currentPassword, String newPassword) {
    public String requiredCurrentPassword() {
        return required(currentPassword, "currentPassword");
    }

    public Password toNewPassword() {
        return new Password(required(newPassword, "newPassword"));
    }
}
