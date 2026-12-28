package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;

public class ChangeEmailUseCase {
    private final AuthenticationGateway authentication;

    public ChangeEmailUseCase(AuthenticationGateway authentication) {
        this.authentication = authentication;
    }

    public void execute(String token, String password, String email) {
        authentication.changeEmail(token, password, email);
    }
}
