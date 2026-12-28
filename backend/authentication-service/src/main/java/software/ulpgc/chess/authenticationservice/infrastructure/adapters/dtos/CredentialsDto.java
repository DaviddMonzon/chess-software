package software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos;

import static software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.RequiredField.required;

public record CredentialsDto(String login, String password) {
    public String requiredLogin() {
        return required(login, "login");
    }

    public String requiredPassword() {
        return required(password, "password");
    }
}
