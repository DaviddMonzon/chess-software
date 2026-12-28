package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import static software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.RequiredField.required;

public record EmailChangeDto(String password, String email) {
    public String requiredPassword() {
        return required(password, "password");
    }

    public String requiredEmail() {
        return required(email, "email");
    }
}
