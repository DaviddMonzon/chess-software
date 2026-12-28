package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;

public class LogOutUseCase {
    private final AuthenticationGateway authentication;

    public LogOutUseCase(AuthenticationGateway authentication) {
        this.authentication = authentication;
    }

    public void execute(String token) {
        authentication.logOut(token);
    }
}
