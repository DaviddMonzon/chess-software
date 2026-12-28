package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;

public class LogInUseCase {
    private final AuthenticationGateway authentication;

    public LogInUseCase(AuthenticationGateway authentication) {
        this.authentication = authentication;
    }

    public String execute(String login, String password) {
        return authentication.logIn(login, password);
    }
}
