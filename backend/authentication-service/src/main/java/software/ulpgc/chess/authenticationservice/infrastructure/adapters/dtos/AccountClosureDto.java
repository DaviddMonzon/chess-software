package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import static software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.RequiredField.required;

public record AccountClosureDto(String password) {
    public String requiredPassword() {
        return required(password, "password");
    }
}
